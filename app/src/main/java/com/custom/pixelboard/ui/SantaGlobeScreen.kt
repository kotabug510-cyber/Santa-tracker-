package com.custom.pixelboard.ui

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color as AndroidColor
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.webkit.ConsoleMessage
import android.webkit.GeolocationPermissions
import android.webkit.JavascriptInterface
import android.webkit.RenderProcessGoneDetail
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.webkit.WebViewAssetLoader
import com.custom.pixelboard.R
import com.custom.pixelboard.liveupdate.SantaLiveUpdateService
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.sin

private const val LOCAL_GLOBE_BASE_URL =
    "https://appassets.androidplatform.net/assets/santa-tracker/index.html"
private const val ACTION_APP_NOTIFICATION_PROMOTION_SETTINGS =
    "android.settings.APP_NOTIFICATION_PROMOTION_SETTINGS"

private val M3EDarkSurface = Color(0xFF0E241D)
private val M3EDarkContainer = Color(0xFF1B4D3E)
private val M3EDarkPrimary = Color(0xFFD42426)
private val M3EDarkGold = Color(0xFFFFD700)
private val M3EDarkOnPrimary = Color(0xFFFAFAFA)
private val M3EDarkOnSurface = Color(0xFFFAFAFA)
private val M3EDarkOnSurfaceVariant = Color(0xFFC4DDD2)

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun SantaGlobeScreen(
    modifier: Modifier = Modifier,
    focusTrackerSignal: Int = 0
) {
    val context = LocalContext.current
    val layoutDir = LocalLayoutDirection.current

    // Combine statusBars, navigationBars, and safeDrawing (cutouts) so no UI ever clips under system bars
    val safeDrawingPadding = WindowInsets.safeDrawing.asPaddingValues()
    val statusBarPadding = WindowInsets.statusBars.asPaddingValues()
    val navBarPadding = WindowInsets.navigationBars.asPaddingValues()

    val safeTopDp = ceil(
        maxOf(
            safeDrawingPadding.calculateTopPadding().value,
            statusBarPadding.calculateTopPadding().value
        )
    ).toInt()
    val safeBottomDp = ceil(
        maxOf(
            safeDrawingPadding.calculateBottomPadding().value,
            navBarPadding.calculateBottomPadding().value
        )
    ).toInt()
    val safeLeftDp = ceil(safeDrawingPadding.calculateStartPadding(layoutDir).value).toInt()
    val safeRightDp = ceil(safeDrawingPadding.calculateEndPadding(layoutDir).value).toInt()

    var isPageLoaded by remember { mutableStateOf(false) }
    var hasMainFrameError by remember { mutableStateOf(false) }
    var webViewGeneration by remember { mutableIntStateOf(0) }
    var useSafeMapMode by remember { mutableStateOf(false) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var pendingGeoOrigin by remember { mutableStateOf<String?>(null) }
    var pendingGeoCallback by remember { mutableStateOf<GeolocationPermissions.Callback?>(null) }
    var pendingSetupWantsLive by remember { mutableStateOf(false) }
    var pendingSetupWantsLocation by remember { mutableStateOf(false) }

    val injectSafeInsets: (WebView?) -> Unit = { wv ->
        wv?.post {
            wv.evaluateJavascript(
                """
                (function() {
                  var r = document.documentElement.style;
                  r.setProperty('--safe-top', '${safeTopDp}px');
                  r.setProperty('--safe-bottom', '${safeBottomDp}px');
                  r.setProperty('--safe-left', '${safeLeftDp}px');
                  r.setProperty('--safe-right', '${safeRightDp}px');
                })();
                """.trimIndent(),
                null
            )
        }
    }

    val notifyJsLiveUpdateState: (Boolean) -> Unit = { enabled ->
        val promoted = SantaLiveUpdateService.canPostPromotedUpdates(context)
        webViewRef?.post {
            webViewRef?.evaluateJavascript(
                "if (typeof window.onAndroidLiveUpdatesStateChanged === 'function') { window.onAndroidLiveUpdatesStateChanged($enabled, $promoted); }",
                null
            )
        }
    }

    val startLiveUpdatesServiceNow: () -> Unit = {
        runCatching {
            val intent = Intent(context, SantaLiveUpdateService::class.java).apply {
                action = SantaLiveUpdateService.ACTION_START
            }
            ContextCompat.startForegroundService(context, intent)
            notifyJsLiveUpdateState(true)
        }.onFailure { err ->
            Log.w("SantaGlobeWebView", "Failed to start SantaLiveUpdateService", err)
            notifyJsLiveUpdateState(false)
        }
    }

    val stopLiveUpdatesServiceNow: () -> Unit = {
        runCatching {
            val intent = Intent(context, SantaLiveUpdateService::class.java).apply {
                action = SantaLiveUpdateService.ACTION_STOP
            }
            context.startService(intent)
            SantaLiveUpdateService.saveUserEnabledPreference(context, false)
            notifyJsLiveUpdateState(false)
        }
    }

    val openPromotedSettingsSafely: () -> Unit = {
        val opened = if (Build.VERSION.SDK_INT >= 36) {
            try {
                val promoIntent = Intent(ACTION_APP_NOTIFICATION_PROMOTION_SETTINGS).apply {
                    putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(promoIntent)
                true
            } catch (_: ActivityNotFoundException) {
                false
            } catch (_: Exception) {
                false
            }
        } else {
            false
        }
        if (!opened) {
            try {
                val fallbackIntent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                    putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(fallbackIntent)
            } catch (_: ActivityNotFoundException) {
                // Gracefully ignore on minimal Android builds without Settings app
            } catch (_: Exception) {
                // Gracefully ignore
            }
        }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startLiveUpdatesServiceNow()
        } else {
            SantaLiveUpdateService.saveUserEnabledPreference(context, false)
            notifyJsLiveUpdateState(false)
        }
    }

    val coarseLocationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        pendingGeoCallback?.invoke(pendingGeoOrigin, granted, false)
        pendingGeoOrigin = null
        pendingGeoCallback = null
    }

    var pendingFilePathCallback by remember { mutableStateOf<ValueCallback<Array<Uri>>?>(null) }
    val csvFilePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        pendingFilePathCallback?.onReceiveValue(if (uri != null) arrayOf(uri) else null)
        pendingFilePathCallback = null
    }

    val initialSetupPermissionsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        val wantsLive = pendingSetupWantsLive
        val wantsLoc = pendingSetupWantsLocation
        pendingSetupWantsLive = false
        pendingSetupWantsLocation = false

        val liveGranted = wantsLive && (
            Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                results[Manifest.permission.POST_NOTIFICATIONS] == true ||
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
            )
        val locGranted = wantsLoc && (
            results[Manifest.permission.ACCESS_COARSE_LOCATION] == true ||
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED
            )

        if (wantsLive) {
            if (liveGranted) {
                startLiveUpdatesServiceNow()
            } else {
                SantaLiveUpdateService.saveUserEnabledPreference(context, false)
                notifyJsLiveUpdateState(false)
            }
        }

        webViewRef?.post {
            webViewRef?.evaluateJavascript(
                "if (typeof window.onAndroidSetupPermissionsResult === 'function') { window.onAndroidSetupPermissionsResult($liveGranted, $locGranted); }",
                null
            )
        }
    }

    val activeGlobeUrl = buildString {
        append(LOCAL_GLOBE_BASE_URL)
        append("?v=26&st=").append(safeTopDp)
        append("&sb=").append(safeBottomDp)
        append("&sl=").append(safeLeftDp)
        append("&sr=").append(safeRightDp)
        if (useSafeMapMode) append("&safe_gl=1")
    }

    val assetLoader = remember(context) {
        WebViewAssetLoader.Builder()
            .addPathHandler("/assets/", WebViewAssetLoader.AssetsPathHandler(context))
            .build()
    }

    // Refresh promotion status & insets whenever returning from Android Settings
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        if (isPageLoaded) {
            injectSafeInsets(webViewRef)
            val enabled = SantaLiveUpdateService.isServiceRunning ||
                (SantaLiveUpdateService.isUserEnabled(context) && !SantaLiveUpdateService.isUserDismissed(context))
            notifyJsLiveUpdateState(enabled)
        }
    }

    // Close open modal or navigation drawer on Android back press before finishing
    BackHandler(enabled = true) {
        val wv = webViewRef ?: return@BackHandler
        wv.evaluateJavascript(
            """
            (function() {
              var openModal = document.querySelector('.modal-backdrop.open');
              if (openModal) {
                if (typeof window.closeModal === 'function') {
                  window.closeModal(openModal.id);
                } else {
                  openModal.classList.remove('open');
                  document.documentElement.classList.remove('page-scroll-active', 'modal-page-open');
                  document.body.classList.remove('page-scroll-active', 'modal-page-open');
                  window.scrollTo(0, 0);
                }
                return 'closed';
              }
              var drawer = document.getElementById('sideDrawer');
              if (drawer && drawer.classList.contains('open')) {
                if (typeof window.closeDrawer === 'function') {
                  window.closeDrawer();
                } else {
                  drawer.classList.remove('open');
                  var bd = document.getElementById('drawerBackdrop');
                  if (bd) bd.classList.remove('open');
                  document.documentElement.classList.remove('page-scroll-active', 'drawer-page-open');
                  document.body.classList.remove('page-scroll-active', 'drawer-page-open');
                  window.scrollTo(0, 0);
                }
                return 'closed';
              }
              return 'none';
            })();
            """.trimIndent()
        ) { result ->
            if (result == "\"none\"") {
                (context as? Activity)?.finish()
            }
        }
    }

    // Safety timeout so the loading splash can NEVER remain stuck blocking touches
    LaunchedEffect(webViewGeneration) {
        delay(2200)
        isPageLoaded = true
    }

    // Re-inject edge-to-edge WindowInsets whenever system bar measurements update
    LaunchedEffect(isPageLoaded, safeTopDp, safeBottomDp, safeLeftDp, safeRightDp, webViewGeneration) {
        if (isPageLoaded) {
            injectSafeInsets(webViewRef)
            val enabled = SantaLiveUpdateService.isServiceRunning ||
                (SantaLiveUpdateService.isUserEnabled(context) && !SantaLiveUpdateService.isUserDismissed(context))
            notifyJsLiveUpdateState(enabled)
        }
    }

    // Jump straight to Santa when user taps the Android Live Updates pill or card
    LaunchedEffect(focusTrackerSignal, isPageLoaded) {
        if (focusTrackerSignal > 0 && isPageLoaded) {
            webViewRef?.evaluateJavascript(
                "if (typeof window.focusSantaFromLiveUpdate === 'function') { window.focusSantaFromLiveUpdate(); }",
                null
            )
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            runCatching {
                (webViewRef?.parent as? ViewGroup)?.removeView(webViewRef)
                webViewRef?.destroy()
            }
            webViewRef = null
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(M3EDarkSurface)
    ) {
        key(webViewGeneration) {
            AndroidView(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("santa_globe_webview"),
                factory = { ctx ->
                    WebView(ctx).apply {
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                        setBackgroundColor(AndroidColor.parseColor("#0E241D"))
                        isVerticalScrollBarEnabled = true
                        isHorizontalScrollBarEnabled = false
                        overScrollMode = WebView.OVER_SCROLL_IF_CONTENT_SCROLLS
                        setLayerType(View.LAYER_TYPE_NONE, null)

                        settings.apply {
                            javaScriptEnabled = true
                            domStorageEnabled = true
                            databaseEnabled = true
                            mediaPlaybackRequiresUserGesture = false
                            cacheMode = WebSettings.LOAD_DEFAULT
                            mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                            useWideViewPort = true
                            loadWithOverviewMode = true
                            setSupportZoom(false)
                            builtInZoomControls = false
                            displayZoomControls = false
                            setGeolocationEnabled(true)
                        }

                        addJavascriptInterface(
                            object {
                                @JavascriptInterface
                                fun isSupported(): Boolean = true

                                @JavascriptInterface
                                fun isEnabled(): Boolean =
                                    SantaLiveUpdateService.isServiceRunning ||
                                        (SantaLiveUpdateService.isUserEnabled(ctx) && !SantaLiveUpdateService.isUserDismissed(ctx))

                                @JavascriptInterface
                                fun canPostPromoted(): Boolean =
                                    SantaLiveUpdateService.canPostPromotedUpdates(ctx)

                                @JavascriptInterface
                                fun setEnabled(enabled: Boolean) {
                                    post {
                                        if (!enabled) {
                                            stopLiveUpdatesServiceNow()
                                            return@post
                                        }
                                        val needsRuntimePerm = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                            ContextCompat.checkSelfPermission(
                                                ctx,
                                                Manifest.permission.POST_NOTIFICATIONS
                                            ) != PackageManager.PERMISSION_GRANTED
                                        if (needsRuntimePerm) {
                                            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                        } else {
                                            startLiveUpdatesServiceNow()
                                        }
                                    }
                                }

                                @JavascriptInterface
                                fun syncLiveSnapshot(
                                    phase: String,
                                    destination: String,
                                    subtitle: String,
                                    chipText: String,
                                    progressPermille: Int,
                                    etaEpochMs: Long
                                ) {
                                    if (!SantaLiveUpdateService.isServiceRunning || SantaLiveUpdateService.isUserDismissed(ctx)) {
                                        return
                                    }
                                    runCatching {
                                        val intent = Intent(ctx, SantaLiveUpdateService::class.java).apply {
                                            action = SantaLiveUpdateService.ACTION_UPDATE
                                            putExtra(SantaLiveUpdateService.EXTRA_PHASE, phase)
                                            putExtra(SantaLiveUpdateService.EXTRA_DESTINATION, destination)
                                            putExtra(SantaLiveUpdateService.EXTRA_SUBTITLE, subtitle)
                                            putExtra(SantaLiveUpdateService.EXTRA_CHIP_TEXT, chipText)
                                            putExtra(SantaLiveUpdateService.EXTRA_PROGRESS, progressPermille)
                                            putExtra(SantaLiveUpdateService.EXTRA_ETA_EPOCH_MS, etaEpochMs)
                                        }
                                        ctx.startService(intent)
                                    }
                                }

                                @JavascriptInterface
                                fun openPromotionSettings() {
                                    post { openPromotedSettingsSafely() }
                                }

                                @JavascriptInterface
                                fun openNotificationSettings() {
                                    post { openPromotedSettingsSafely() }
                                }

                                @JavascriptInterface
                                fun requestInitialSetupPermissions(
                                    enableLiveUpdates: Boolean,
                                    enableWeatherLocation: Boolean
                                ) {
                                    post {
                                        val needed = mutableListOf<String>()
                                        if (enableLiveUpdates && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                            val hasNotif = ContextCompat.checkSelfPermission(
                                                ctx,
                                                Manifest.permission.POST_NOTIFICATIONS
                                            ) == PackageManager.PERMISSION_GRANTED
                                            if (!hasNotif) {
                                                needed.add(Manifest.permission.POST_NOTIFICATIONS)
                                            }
                                        }
                                        if (enableWeatherLocation) {
                                            val hasCoarse = ContextCompat.checkSelfPermission(
                                                ctx,
                                                Manifest.permission.ACCESS_COARSE_LOCATION
                                            ) == PackageManager.PERMISSION_GRANTED
                                            if (!hasCoarse) {
                                                needed.add(Manifest.permission.ACCESS_COARSE_LOCATION)
                                            }
                                        }

                                        if (needed.isEmpty()) {
                                            if (enableLiveUpdates) {
                                                startLiveUpdatesServiceNow()
                                            }
                                            evaluateJavascript(
                                                "if (typeof window.onAndroidSetupPermissionsResult === 'function') { window.onAndroidSetupPermissionsResult($enableLiveUpdates, $enableWeatherLocation); }",
                                                null
                                            )
                                        } else {
                                            pendingSetupWantsLive = enableLiveUpdates
                                            pendingSetupWantsLocation = enableWeatherLocation
                                            initialSetupPermissionsLauncher.launch(needed.toTypedArray())
                                        }
                                    }
                                }
                            },
                            "AndroidLiveUpdates"
                        )

                        webChromeClient = object : WebChromeClient() {
                            override fun onGeolocationPermissionsShowPrompt(
                                origin: String?,
                                callback: GeolocationPermissions.Callback?
                            ) {
                                val hasCoarse = ContextCompat.checkSelfPermission(
                                    ctx,
                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                ) == PackageManager.PERMISSION_GRANTED
                                if (hasCoarse) {
                                    callback?.invoke(origin, true, false)
                                } else {
                                    pendingGeoOrigin = origin
                                    pendingGeoCallback = callback
                                    coarseLocationLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                                }
                            }

                            override fun onShowFileChooser(
                                webView: WebView?,
                                filePathCallback: ValueCallback<Array<Uri>>?,
                                fileChooserParams: FileChooserParams?
                            ): Boolean {
                                pendingFilePathCallback?.onReceiveValue(null)
                                pendingFilePathCallback = filePathCallback
                                return try {
                                    csvFilePickerLauncher.launch(arrayOf("text/csv", "text/comma-separated-values", "text/plain", "*/*"))
                                    true
                                } catch (e: Exception) {
                                    Log.w("SantaGlobeWebView", "Unable to open CSV file picker", e)
                                    pendingFilePathCallback?.onReceiveValue(null)
                                    pendingFilePathCallback = null
                                    false
                                }
                            }

                            override fun onConsoleMessage(consoleMessage: ConsoleMessage?): Boolean {
                                if (consoleMessage != null) {
                                    Log.d(
                                        "SantaGlobeWebView",
                                        "${consoleMessage.messageLevel()}: ${consoleMessage.message()} (line ${consoleMessage.lineNumber()})"
                                    )
                                }
                                return super.onConsoleMessage(consoleMessage)
                            }
                        }

                        webViewClient = object : WebViewClient() {
                            override fun shouldInterceptRequest(
                                view: WebView?,
                                request: WebResourceRequest
                            ): WebResourceResponse? {
                                val cleanUri = if (request.url.host == "appassets.androidplatform.net") {
                                    request.url.buildUpon().clearQuery().fragment(null).build()
                                } else {
                                    request.url
                                }
                                return assetLoader.shouldInterceptRequest(cleanUri)?.apply {
                                    val headers = responseHeaders?.toMutableMap() ?: mutableMapOf()
                                    headers["Cache-Control"] = "no-store, no-cache, must-revalidate"
                                    responseHeaders = headers
                                }
                            }

                            override fun onPageFinished(view: WebView?, url: String?) {
                                super.onPageFinished(view, url)
                                isPageLoaded = true
                                injectSafeInsets(view)
                            }

                            override fun onReceivedError(
                                view: WebView?,
                                request: WebResourceRequest?,
                                error: WebResourceError?
                            ) {
                                super.onReceivedError(view, request, error)
                                if (request?.isForMainFrame == true) {
                                    hasMainFrameError = true
                                }
                            }

                            override fun onRenderProcessGone(
                                view: WebView?,
                                detail: RenderProcessGoneDetail?
                            ): Boolean {
                                Log.w(
                                    "SantaGlobeWebView",
                                    "WebView renderer process gone (didCrash=${detail?.didCrash()}); recovering in safe map mode"
                                )
                                runCatching {
                                    (view?.parent as? ViewGroup)?.removeView(view)
                                    view?.destroy()
                                }
                                if (webViewRef == view) {
                                    webViewRef = null
                                }
                                useSafeMapMode = true
                                hasMainFrameError = false
                                isPageLoaded = false
                                webViewGeneration += 1
                                return true
                            }
                        }

                        runCatching { clearCache(true) }
                        loadUrl(activeGlobeUrl)
                        webViewRef = this
                    }
                }
            )
        }

        AnimatedVisibility(
            visible = !isPageLoaded && !hasMainFrameError,
            exit = fadeOut()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(M3EDarkSurface)
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(96.dp)
                        .clip(
                            RoundedCornerShape(
                                topStart = 32.dp,
                                topEnd = 14.dp,
                                bottomEnd = 32.dp,
                                bottomStart = 32.dp
                            )
                        )
                        .background(M3EDarkContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_santa_launcher),
                        contentDescription = stringResource(id = R.string.app_name),
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .size(76.dp)
                            .padding(4.dp)
                    )
                }
                Spacer(modifier = Modifier.height(22.dp))
                M3EPolygonLoader(
                    size = 46.dp,
                    containerColor = M3EDarkContainer,
                    polygonColor = M3EDarkPrimary
                )
                Spacer(modifier = Modifier.height(18.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = stringResource(id = R.string.globe_loading_title),
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.6.sp
                        ),
                        color = M3EDarkOnSurface,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "\u2726",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = M3EDarkGold
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(id = R.string.globe_loading_privacy),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.2.sp
                    ),
                    color = M3EDarkOnSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = stringResource(id = R.string.globe_loading_footer),
                    style = MaterialTheme.typography.bodySmall,
                    color = M3EDarkOnSurfaceVariant.copy(alpha = 0.82f),
                    textAlign = TextAlign.Center
                )
            }
        }

        if (hasMainFrameError) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(M3EDarkSurface)
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = stringResource(id = R.string.globe_error_title),
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.4).sp
                    ),
                    color = M3EDarkOnSurface,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = stringResource(id = R.string.globe_error_desc),
                    style = MaterialTheme.typography.bodyMedium,
                    color = M3EDarkOnSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(22.dp))
                Button(
                    onClick = {
                        hasMainFrameError = false
                        isPageLoaded = false
                        webViewRef?.loadUrl(activeGlobeUrl)
                    },
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = M3EDarkPrimary,
                        contentColor = M3EDarkOnPrimary
                    ),
                    modifier = Modifier
                        .height(50.dp)
                        .testTag("retry_globe_button")
                ) {
                    Text(
                        text = stringResource(id = R.string.globe_retry_action),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun M3EPolygonLoader(
    size: Dp,
    containerColor: Color,
    polygonColor: Color,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "m3e_polygon_loader")
    val rotationDeg by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "m3e_polygon_rotation"
    )
    val morphPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "m3e_polygon_morph"
    )

    Box(
        modifier = modifier
            .size(size + 18.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(containerColor),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val cx = this.size.width / 2f
            val cy = this.size.height / 2f
            val baseRadius = this.size.minDimension * 0.38f
            val blend = (sin(morphPhase) + 1f) * 0.5f

            val path = Path()
            val samples = 96
            for (i in 0..samples) {
                val theta = (i.toFloat() / samples) * (2.0 * PI)
                val lobe4 = 0.16f * cos(4.0 * theta).toFloat()
                val lobe8 = 0.11f * cos(8.0 * theta).toFloat()
                val r = baseRadius * (1f + (1f - blend) * lobe4 + blend * lobe8)
                val x = cx + r * cos(theta).toFloat()
                val y = cy + r * sin(theta).toFloat()
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            path.close()

            rotate(degrees = rotationDeg, pivot = center) {
                drawPath(path = path, color = polygonColor)
            }
        }
    }
}
