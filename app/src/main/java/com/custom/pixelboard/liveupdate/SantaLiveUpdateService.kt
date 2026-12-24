package com.custom.pixelboard.liveupdate

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.drawable.Icon
import android.os.Build
import android.os.Bundle
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.app.ServiceCompat
import com.custom.pixelboard.MainActivity
import com.custom.pixelboard.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Compliant Android Live Updates Foreground Service (API 36 / 37+ & API 29–35 fallback).
 *
 * Compliance checklist:
 * - Declares android.permission.POST_PROMOTED_NOTIFICATIONS in AndroidManifest.xml.
 * - Uses native Notification.ProgressStyle on API 36+ with custom Santa tracker icon
 *   and clear end-of-journey dot at MAX_PROGRESS (1000).
 * - Never uses custom RemoteViews, setGroupSummary(true), setColorized(true), or IMPORTANCE_MIN.
 * - Sets FLAG_ONGOING_EVENT, concise contentTitle, active non-empty placeholder text,
 *   and EXTRA_REQUEST_PROMOTED_ONGOING only when imminent/active or explicitly pinned by user.
 * - Keeps status bar chip text strictly under 7 characters (fits within 96dp) or uses a
 *   countdown chronometer when arriving soon.
 * - Respects user dismissals via setDeleteIntent() and never aggressively reposts.
 */
class SantaLiveUpdateService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var tickerJob: Job? = null
    private var santaAvatarBitmap: Bitmap? = null

    @Volatile
    private var lastExternalPushMs: Long = 0L

    @Volatile
    private var latestState: LiveTrackSnapshot = computeDeterministicSnapshot(System.currentTimeMillis())

    override fun onCreate() {
        super.onCreate()
        ensureNotificationChannel(this)
        santaAvatarBitmap = loadSantaAvatarBitmap()
        isServiceRunning = true
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val action = intent?.action
        if (action == ACTION_STOP || action == ACTION_DISMISSED) {
            isServiceRunning = false
            saveUserEnabledPreference(this, false)
            if (action == ACTION_DISMISSED) {
                setUserDismissed(this, true)
            }
            stopSelf()
            return START_NOT_STICKY
        }

        val explicitlyPinned = action == ACTION_START
        if (explicitlyPinned) {
            setUserDismissed(this, false)
            saveUserEnabledPreference(this, true)
        } else if (isUserDismissed(this)) {
            // Strictly respect user dismissal — never aggressively repost.
            isServiceRunning = false
            stopSelf()
            return START_NOT_STICKY
        }

        if (action == ACTION_UPDATE && intent != null) {
            val phase = intent.getStringExtra(EXTRA_PHASE) ?: "preflight"
            val destination = intent.getStringExtra(EXTRA_DESTINATION).orEmpty().ifBlank { "North Pole" }
            val subtitle = intent.getStringExtra(EXTRA_SUBTITLE).orEmpty().ifBlank { "Calculating ETA..." }
            val rawChip = intent.getStringExtra(EXTRA_CHIP_TEXT).orEmpty().ifBlank { "LIVE" }
            val progress = intent.getIntExtra(EXTRA_PROGRESS, 0).coerceIn(0, MAX_PROGRESS)
            val etaEpochMs = intent.getLongExtra(EXTRA_ETA_EPOCH_MS, 0L)
            latestState = LiveTrackSnapshot(
                phase = phase,
                destination = destination,
                subtitle = subtitle,
                chipText = sanitizeChipText(rawChip),
                progress = progress,
                etaEpochMs = etaEpochMs
            )
            lastExternalPushMs = System.currentTimeMillis()
        } else {
            latestState = computeDeterministicSnapshot(System.currentTimeMillis())
        }

        isServiceRunning = true
        val notification = buildLiveUpdateNotification(latestState)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ServiceCompat.startForeground(
                this,
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }

        startBackgroundTickerIfNeeded()
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        isServiceRunning = false
        tickerJob?.cancel()
        serviceScope.cancel()
        santaAvatarBitmap?.recycle()
        santaAvatarBitmap = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun startBackgroundTickerIfNeeded() {
        if (tickerJob?.isActive == true) return
        tickerJob = serviceScope.launch {
            val nm = getSystemService(NotificationManager::class.java)
            while (isActive) {
                delay(15_000L)
                if (isUserDismissed(this@SantaLiveUpdateService) || !isUserEnabled(this@SantaLiveUpdateService)) {
                    stopSelf()
                    break
                }
                if (System.currentTimeMillis() - lastExternalPushMs > 12_000L) {
                    latestState = computeDeterministicSnapshot(System.currentTimeMillis())
                }
                runCatching {
                    nm?.notify(NOTIFICATION_ID, buildLiveUpdateNotification(latestState))
                }
            }
        }
    }

    private fun buildLiveUpdateNotification(snapshot: LiveTrackSnapshot): Notification {
        val openAppIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_FROM_LIVE_UPDATE, true)
        }
        val contentPendingIntent = PendingIntent.getActivity(
            this,
            1001,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = Intent(this, SantaLiveUpdateService::class.java).apply {
            action = ACTION_STOP
        }
        val stopPendingIntent = PendingIntent.getService(
            this,
            1002,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val dismissIntent = Intent(this, SantaLiveUpdateService::class.java).apply {
            action = ACTION_DISMISSED
        }
        val dismissPendingIntent = PendingIntent.getService(
            this,
            1003,
            dismissIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Concise contentTitle & guaranteed non-empty active placeholder text
        val title = when (snapshot.phase) {
            "preflight" -> "Santa at North Pole"
            "complete" -> "Back at North Pole"
            "dwelling" -> "In ${snapshot.destination.substringBefore(",")}"
            else -> "Next: ${snapshot.destination.substringBefore(",")}"
        }
        val contentText = snapshot.subtitle.ifBlank { "Calculating ETA..." }
        val shortChip = sanitizeChipText(snapshot.chipText)

        // Only request promotion when journey is imminent/active OR explicitly pinned by user
        val nowMs = System.currentTimeMillis()
        val isJourneyImminentOrActive = isJourneyImminentOrActive(nowMs) ||
            snapshot.phase == "enroute" || snapshot.phase == "dwelling"
        val shouldPromote = (isUserEnabled(this) || isJourneyImminentOrActive) &&
            canPostPromotedUpdates(this)

        // Use countdown chronometer if a short future ETA (< 60 min) is active; else concise chip (< 7 chars)
        val hasCountdownEta = snapshot.etaEpochMs > nowMs + 5_000L &&
            (snapshot.etaEpochMs - nowMs) <= 59L * 60L * 1000L

        // Android 16+ (API 36 / 37+): Native Promoted Live Updates using ProgressStyle
        if (Build.VERSION.SDK_INT >= 36) {
            val progressStyle = Notification.ProgressStyle()
                .setStyledByProgress(true)
                .setProgress(snapshot.progress)
                .setProgressTrackerIcon(Icon.createWithResource(this, R.drawable.ic_santa_live_tracker))
                .setProgressSegments(
                    listOf(
                        Notification.ProgressStyle.Segment(250).setColor(Color.parseColor("#38BDF8")), // Pacific
                        Notification.ProgressStyle.Segment(250).setColor(Color.parseColor("#34D399")), // Asia & Oceania
                        Notification.ProgressStyle.Segment(250).setColor(Color.parseColor("#FBBF24")), // Europe & Africa
                        Notification.ProgressStyle.Segment(250).setColor(Color.parseColor("#F87171"))  // Americas & Home
                    )
                )
                .setProgressPoints(
                    listOf(
                        Notification.ProgressStyle.Point(250).setColor(Color.parseColor("#E0F2FE")),
                        Notification.ProgressStyle.Point(500).setColor(Color.parseColor("#DCFCE7")),
                        Notification.ProgressStyle.Point(750).setColor(Color.parseColor("#FEF3C7")),
                        Notification.ProgressStyle.Point(MAX_PROGRESS).setColor(Color.parseColor("#8BE4B5")) // End-of-journey dot
                    )
                )

            val unpinAction = Notification.Action.Builder(
                Icon.createWithResource(this, R.drawable.ic_santa_live_small),
                "Unpin",
                stopPendingIntent
            ).build()

            val builder = Notification.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_santa_live_small)
                .setContentTitle(title)
                .setContentText(contentText)
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .setCategory(Notification.CATEGORY_PROGRESS)
                .setVisibility(Notification.VISIBILITY_PUBLIC)
                .setContentIntent(contentPendingIntent)
                .setDeleteIntent(dismissPendingIntent)
                .setStyle(progressStyle)
                .addAction(unpinAction)

            if (hasCountdownEta) {
                builder
                    .setWhen(snapshot.etaEpochMs)
                    .setShowWhen(true)
                    .setUsesChronometer(true)
                    .setChronometerCountDown(true)
            } else {
                builder
                    .setShowWhen(false)
                    .setShortCriticalText(shortChip)
            }

            if (shouldPromote) {
                builder.addExtras(
                    Bundle().apply {
                        putBoolean(EXTRA_REQUEST_PROMOTED_ONGOING, true)
                    }
                )
            }

            santaAvatarBitmap?.let { bmp ->
                builder.setLargeIcon(Icon.createWithBitmap(bmp))
            }

            return builder.build().apply {
                flags = flags or Notification.FLAG_ONGOING_EVENT
            }
        }

        // Android 10–15 (API 29–35): Ongoing Progress Card (No custom RemoteViews, no colorized, no groupSummary)
        val compatBuilder = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_santa_live_small)
            .setContentTitle(title)
            .setContentText(contentText)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setCategory(NotificationCompat.CATEGORY_PROGRESS)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setProgress(MAX_PROGRESS, snapshot.progress, false)
            .setContentIntent(contentPendingIntent)
            .setDeleteIntent(dismissPendingIntent)
            .addAction(0, "Unpin", stopPendingIntent)

        if (hasCountdownEta) {
            compatBuilder
                .setWhen(snapshot.etaEpochMs)
                .setShowWhen(true)
                .setUsesChronometer(true)
                .setChronometerCountDown(true)
        } else {
            compatBuilder.setShowWhen(false)
        }

        santaAvatarBitmap?.let { bmp ->
            compatBuilder.setLargeIcon(bmp)
        }

        return compatBuilder.build().apply {
            flags = flags or Notification.FLAG_ONGOING_EVENT
        }
    }

    private fun loadSantaAvatarBitmap(): Bitmap? {
        return runCatching {
            assets.open("santa-tracker/assets/santa-head.png").use { stream ->
                BitmapFactory.decodeStream(stream)
            }
        }.getOrNull()
    }

    data class LiveTrackSnapshot(
        val phase: String,
        val destination: String,
        val subtitle: String,
        val chipText: String,
        val progress: Int,
        val etaEpochMs: Long = 0L
    )

    companion object {
        const val CHANNEL_ID = "santa_live_updates_v1"
        const val NOTIFICATION_ID = 2412
        const val MAX_PROGRESS = 1000
        const val EXTRA_REQUEST_PROMOTED_ONGOING = "android.requestPromotedOngoing"

        const val ACTION_START = "com.custom.pixelboard.liveupdate.START"
        const val ACTION_UPDATE = "com.custom.pixelboard.liveupdate.UPDATE"
        const val ACTION_STOP = "com.custom.pixelboard.liveupdate.STOP"
        const val ACTION_DISMISSED = "com.custom.pixelboard.liveupdate.DISMISSED"

        const val EXTRA_PHASE = "extra_phase"
        const val EXTRA_DESTINATION = "extra_destination"
        const val EXTRA_SUBTITLE = "extra_subtitle"
        const val EXTRA_CHIP_TEXT = "extra_chip_text"
        const val EXTRA_PROGRESS = "extra_progress"
        const val EXTRA_ETA_EPOCH_MS = "extra_eta_epoch_ms"
        const val EXTRA_FROM_LIVE_UPDATE = "extra_from_live_update"

        private const val PREFS_NAME = "northmesh_live_updates_prefs"
        private const val KEY_ENABLED = "live_updates_enabled"
        private const val KEY_DISMISSED = "live_updates_dismissed"

        @Volatile
        var isServiceRunning: Boolean = false
            private set

        /** Keep status bar chip text strictly under 7 characters so it fits within 96dp. */
        fun sanitizeChipText(raw: String): String {
            val trimmed = raw.trim()
            if (trimmed.isEmpty()) return "LIVE"
            return if (trimmed.length <= 6) trimmed else trimmed.take(6).trim()
        }

        fun isUserEnabled(context: Context): Boolean {
            return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getBoolean(KEY_ENABLED, false)
        }

        fun saveUserEnabledPreference(context: Context, enabled: Boolean) {
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putBoolean(KEY_ENABLED, enabled)
                .apply()
        }

        fun isUserDismissed(context: Context): Boolean {
            return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getBoolean(KEY_DISMISSED, false)
        }

        fun setUserDismissed(context: Context, dismissed: Boolean) {
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putBoolean(KEY_DISMISSED, dismissed)
                .apply()
        }

        fun canPostPromotedUpdates(context: Context): Boolean {
            if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) {
                return false
            }
            if (Build.VERSION.SDK_INT < 36) return true
            val nm = context.getSystemService(NotificationManager::class.java) ?: return false
            return runCatching { nm.canPostPromotedNotifications() }.getOrDefault(false)
        }

        fun isJourneyImminentOrActive(nowMs: Long): Boolean {
            val liftoffMs = getLiftoffUtcMs()
            val touchdownMs = liftoffMs + 25L * 3600L * 1000L
            val imminentWindowStart = liftoffMs - 24L * 3600L * 1000L
            return nowMs in imminentWindowStart..touchdownMs
        }

        fun ensureNotificationChannel(context: Context) {
            val nm = context.getSystemService(NotificationManager::class.java) ?: return
            // Strictly IMPORTANCE_DEFAULT (never IMPORTANCE_MIN)
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Santa Live Updates",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Live status pill and progress card showing Santa's next stop and gifts delivered."
                setShowBadge(false)
                setSound(null, null)
                enableVibration(false)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            }
            nm.createNotificationChannel(channel)
        }

        private fun getLiftoffUtcMs(): Long {
            val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
                set(2026, Calendar.DECEMBER, 24, 10, 0, 0)
                set(Calendar.MILLISECOND, 0)
            }
            return cal.timeInMillis
        }

        private data class Milestone(val progress: Double, val name: String)

        private val MILESTONES = listOf(
            Milestone(0.00, "Santa's Village"),
            Milestone(0.006, "Provideniya"),
            Milestone(0.032, "Auckland"),
            Milestone(0.125, "Sydney"),
            Milestone(0.160, "Tokyo"),
            Milestone(0.246, "Bangkok"),
            Milestone(0.301, "New Delhi"),
            Milestone(0.389, "Moscow"),
            Milestone(0.442, "Cairo"),
            Milestone(0.541, "Paris"),
            Milestone(0.617, "London"),
            Milestone(0.671, "Rio de Janeiro"),
            Milestone(0.747, "New York"),
            Milestone(0.829, "Chicago"),
            Milestone(0.944, "Los Angeles"),
            Milestone(0.994, "Hilo"),
            Milestone(1.00, "Santa's Village")
        )

        fun computeDeterministicSnapshot(nowMs: Long): LiveTrackSnapshot {
            val liftoffMs = getLiftoffUtcMs()
            val durationMs = 25L * 3600L * 1000L

            if (nowMs < liftoffMs) {
                val remSec = max(0L, (liftoffMs - nowMs) / 1000L)
                val days = remSec / 86400L
                val hrs = (remSec % 86400L) / 3600L
                val mins = (remSec % 3600L) / 60L
                val chip = when {
                    days > 0L -> "${days}d"
                    hrs > 0L -> "${hrs}h"
                    mins > 0L -> "${mins}m"
                    else -> "SOON"
                }
                val countdown = if (days > 0L) "${days}d ${hrs}h" else "${hrs}h ${mins}m"
                return LiveTrackSnapshot(
                    phase = "preflight",
                    destination = "Provideniya",
                    subtitle = "Liftoff in $countdown · First stop: Provideniya",
                    chipText = sanitizeChipText(chip),
                    progress = 0,
                    etaEpochMs = if (remSec < 3600L) liftoffMs else 0L
                )
            }

            val rawProgress = (nowMs - liftoffMs).toDouble() / durationMs.toDouble()
            if (rawProgress >= 1.0) {
                return LiveTrackSnapshot(
                    phase = "complete",
                    destination = "Santa's Village",
                    subtitle = "7.06B gifts delivered · Sleigh back at Santa's Village",
                    chipText = "100%",
                    progress = MAX_PROGRESS,
                    etaEpochMs = 0L
                )
            }

            val clamped = min(1.0, max(0.0, rawProgress))
            val next = MILESTONES.firstOrNull { it.progress > clamped } ?: MILESTONES.last()
            val remLegMs = ((next.progress - clamped) * durationMs).toLong().coerceAtLeast(0L)
            val etaMins = max(1L, remLegMs / 60_000L)
            val pct = (clamped * 100.0).roundToInt()
            val giftsBillions = NumberFormat.getNumberInstance(Locale.US).apply {
                maximumFractionDigits = 2
                minimumFractionDigits = 2
            }.format(clamped * 7.056)

            val chip = if (etaMins < 60L) "${etaMins}m" else "LIVE"
            return LiveTrackSnapshot(
                phase = "enroute",
                destination = next.name,
                subtitle = "$pct% complete · ${giftsBillions}B gifts delivered",
                chipText = sanitizeChipText(chip),
                progress = (clamped * MAX_PROGRESS).roundToInt().coerceIn(0, MAX_PROGRESS),
                etaEpochMs = if (remLegMs < 59L * 60_000L) nowMs + remLegMs else 0L
            )
        }
    }
}
