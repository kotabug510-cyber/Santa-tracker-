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
 * Google Maps–style Android Live Updates Foreground Service for NorthMesh Santa.
 *
 * - On Android 16+ (API 36+, Pixel Live Updates): posts a promoted ongoing
 *   [Notification.ProgressStyle] card with compact status bar chip text
 *   ([Notification.Builder.setShortCriticalText]), colorized journey segments,
 *   a custom Santa tracker icon, and an explicit "Unpin" action.
 * - On Android 10–15 (API 29–35): posts a clean, ongoing high-visibility
 *   progress notification in the shade and lock screen.
 * - Runs strictly on-device using deterministic UTC mission math (zero GPS
 *   or background location collection).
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
            stopSelf()
            return START_NOT_STICKY
        }

        if (action == ACTION_UPDATE && intent != null) {
            val phase = intent.getStringExtra(EXTRA_PHASE) ?: "preflight"
            val destination = intent.getStringExtra(EXTRA_DESTINATION) ?: "North Pole Base"
            val subtitle = intent.getStringExtra(EXTRA_SUBTITLE) ?: "Awaiting Christmas Eve liftoff"
            val chipText = intent.getStringExtra(EXTRA_CHIP_TEXT) ?: "90°N"
            val progress = intent.getIntExtra(EXTRA_PROGRESS, 0).coerceIn(0, MAX_PROGRESS)
            latestState = LiveTrackSnapshot(
                phase = phase,
                destination = destination,
                subtitle = subtitle,
                chipText = chipText.take(10),
                progress = progress
            )
            lastExternalPushMs = System.currentTimeMillis()
        } else {
            latestState = computeDeterministicSnapshot(System.currentTimeMillis())
        }

        isServiceRunning = true
        saveUserEnabledPreference(this, true)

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
        return START_STICKY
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
                // If the WebView hasn't pushed a custom state (e.g. app is in background or closed),
                // compute Santa's live status deterministically on-device.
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

        val title = when (snapshot.phase) {
            "preflight" -> "Santa at North Pole Base"
            "complete" -> "Mission Complete • Back at North Pole"
            "dwelling" -> "Delivering in ${snapshot.destination}"
            else -> "En route to ${snapshot.destination}"
        }

        val subText = when (snapshot.phase) {
            "preflight" -> "NorthMesh Santa • Pre-Flight"
            "complete" -> "NorthMesh Santa • Complete"
            else -> "NorthMesh Santa • Live Flight"
        }

        // Android 16+ (API 36+): Native Promoted Live Updates with ProgressStyle & Status Bar Pill
        if (Build.VERSION.SDK_INT >= 36) {
            val progressStyle = Notification.ProgressStyle()
                .setStyledByProgress(true)
                .setProgress(snapshot.progress)
                .setProgressTrackerIcon(Icon.createWithResource(this, R.drawable.ic_santa_live_tracker))
                .setProgressSegments(
                    listOf(
                        Notification.ProgressStyle.Segment(250).setColor(Color.parseColor("#38BDF8")), // Arctic & Pacific
                        Notification.ProgressStyle.Segment(250).setColor(Color.parseColor("#34D399")), // Asia & Oceania
                        Notification.ProgressStyle.Segment(250).setColor(Color.parseColor("#FBBF24")), // Europe & Africa
                        Notification.ProgressStyle.Segment(250).setColor(Color.parseColor("#F87171"))  // Americas & Return
                    )
                )
                .setProgressPoints(
                    listOf(
                        Notification.ProgressStyle.Point(250).setColor(Color.parseColor("#E0F2FE")),
                        Notification.ProgressStyle.Point(500).setColor(Color.parseColor("#DCFCE7")),
                        Notification.ProgressStyle.Point(750).setColor(Color.parseColor("#FEF3C7"))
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
                .setContentText(snapshot.subtitle)
                .setSubText(subText)
                .setShortCriticalText(snapshot.chipText)
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .setShowWhen(false)
                .setColor(Color.parseColor("#146C43"))
                .setCategory(Notification.CATEGORY_PROGRESS)
                .setVisibility(Notification.VISIBILITY_PUBLIC)
                .setContentIntent(contentPendingIntent)
                .setDeleteIntent(dismissPendingIntent)
                .setStyle(progressStyle)
                .addAction(unpinAction)
                .addExtras(Bundle().apply {
                    putBoolean("android.requestPromotedOngoing", true)
                })

            santaAvatarBitmap?.let { bmp ->
                builder.setLargeIcon(Icon.createWithBitmap(bmp))
            }

            return builder.build()
        }

        // Android 10–15 (API 29–35): Rich Ongoing Progress Notification (Lock Screen + Shade)
        val compatBuilder = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_santa_live_small)
            .setContentTitle(title)
            .setContentText(snapshot.subtitle)
            .setSubText(subText)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setShowWhen(false)
            .setColor(Color.parseColor("#146C43"))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setCategory(NotificationCompat.CATEGORY_PROGRESS)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setProgress(MAX_PROGRESS, snapshot.progress, false)
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .setBigContentTitle(title)
                    .bigText("${snapshot.subtitle}\nTap to jump back to Santa's live 3D globe.")
            )
            .setContentIntent(contentPendingIntent)
            .setDeleteIntent(dismissPendingIntent)
            .addAction(0, "Open Tracker", contentPendingIntent)
            .addAction(0, "Unpin", stopPendingIntent)

        santaAvatarBitmap?.let { bmp ->
            compatBuilder.setLargeIcon(bmp)
        }

        return compatBuilder.build()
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
        val progress: Int
    )

    companion object {
        const val CHANNEL_ID = "santa_live_updates_v1"
        const val NOTIFICATION_ID = 2412
        const val MAX_PROGRESS = 1000

        const val ACTION_START = "com.custom.pixelboard.liveupdate.START"
        const val ACTION_UPDATE = "com.custom.pixelboard.liveupdate.UPDATE"
        const val ACTION_STOP = "com.custom.pixelboard.liveupdate.STOP"
        const val ACTION_DISMISSED = "com.custom.pixelboard.liveupdate.DISMISSED"

        const val EXTRA_PHASE = "extra_phase"
        const val EXTRA_DESTINATION = "extra_destination"
        const val EXTRA_SUBTITLE = "extra_subtitle"
        const val EXTRA_CHIP_TEXT = "extra_chip_text"
        const val EXTRA_PROGRESS = "extra_progress"
        const val EXTRA_FROM_LIVE_UPDATE = "extra_from_live_update"

        private const val PREFS_NAME = "northmesh_live_updates_prefs"
        private const val KEY_ENABLED = "live_updates_enabled"

        @Volatile
        var isServiceRunning: Boolean = false
            private set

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

        fun canPostPromotedUpdates(context: Context): Boolean {
            if (Build.VERSION.SDK_INT < 36) return true
            val nm = context.getSystemService(NotificationManager::class.java) ?: return false
            return runCatching { nm.canPostPromotedNotifications() }.getOrDefault(false)
        }

        fun ensureNotificationChannel(context: Context) {
            val nm = context.getSystemService(NotificationManager::class.java) ?: return
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Santa Live Updates",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Ongoing Google Maps–style live status card tracking Santa's progress and destination."
                setShowBadge(false)
                setSound(null, null)
                enableVibration(false)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            }
            nm.createNotificationChannel(channel)
        }

        private data class Milestone(val progress: Double, val name: String, val code: String)

        private val MILESTONES = listOf(
            Milestone(0.00, "North Pole Base", "90°N"),
            Milestone(0.04, "Kiritimati, Kiribati", "CXI"),
            Milestone(0.11, "Auckland, New Zealand", "AKL"),
            Milestone(0.18, "Sydney, Australia", "SYD"),
            Milestone(0.26, "Tokyo, Japan", "TYO"),
            Milestone(0.35, "Singapore", "SIN"),
            Milestone(0.45, "New Delhi, India", "DEL"),
            Milestone(0.55, "Cairo, Egypt", "CAI"),
            Milestone(0.63, "Paris, France", "PAR"),
            Milestone(0.69, "London, UK", "LON"),
            Milestone(0.77, "Rio de Janeiro, Brazil", "RIO"),
            Milestone(0.84, "New York, USA", "NYC"),
            Milestone(0.91, "Los Angeles, USA", "LAX"),
            Milestone(0.96, "Honolulu, Hawaii", "HNL"),
            Milestone(1.00, "North Pole Base", "90°N")
        )

        fun computeDeterministicSnapshot(nowMs: Long): LiveTrackSnapshot {
            val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
                set(2026, Calendar.DECEMBER, 24, 10, 0, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val liftoffMs = cal.timeInMillis
            val durationMs = 24L * 3600L * 1000L

            if (nowMs < liftoffMs) {
                val remSec = max(0L, (liftoffMs - nowMs) / 1000L)
                val days = remSec / 86400L
                val hrs = (remSec % 86400L) / 3600L
                val mins = (remSec % 3600L) / 60L
                val chip = when {
                    days > 0L -> "${days}d ${hrs}h"
                    hrs > 0L -> "${hrs}h ${mins}m"
                    else -> "${mins}m"
                }
                val countdown = if (days > 0L) "${days}d ${hrs}h ${mins}m" else "${hrs}h ${mins}m"
                return LiveTrackSnapshot(
                    phase = "preflight",
                    destination = "Kiritimati, Kiribati",
                    subtitle = "Liftoff in $countdown • First stop: Kiritimati",
                    chipText = chip,
                    progress = 0
                )
            }

            val rawProgress = (nowMs - liftoffMs).toDouble() / durationMs.toDouble()
            if (rawProgress >= 1.0) {
                return LiveTrackSnapshot(
                    phase = "complete",
                    destination = "North Pole Base",
                    subtitle = "8.1B gifts delivered • Sleigh parked on Arctic sea ice",
                    chipText = "100%",
                    progress = MAX_PROGRESS
                )
            }

            val clamped = min(1.0, max(0.0, rawProgress))
            val next = MILESTONES.firstOrNull { it.progress > clamped } ?: MILESTONES.last()
            val pct = (clamped * 100.0).roundToInt()
            val giftsBillions = NumberFormat.getNumberInstance(Locale.US).apply {
                maximumFractionDigits = 2
                minimumFractionDigits = 2
            }.format(clamped * 8.1)

            return LiveTrackSnapshot(
                phase = "enroute",
                destination = next.name,
                subtitle = "$pct% complete • ${giftsBillions}B gifts delivered",
                chipText = "$pct% ${next.code}",
                progress = (clamped * MAX_PROGRESS).roundToInt().coerceIn(0, MAX_PROGRESS)
            )
        }
    }
}
