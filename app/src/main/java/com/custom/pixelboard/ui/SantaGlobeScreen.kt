package com.custom.pixelboard.ui

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color as AndroidColor
import android.os.Build
import android.provider.Settings
import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.webkit.ConsoleMessage
import android.webkit.GeolocationPermissions
import android.webkit.JavascriptInterface
import android.webkit.RenderProcessGoneDetail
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
import androidx.core.content.ContextCompat
import com.custom.pixelboard.liveupdate.SantaLiveUpdateService
import kotlinx.coroutines.delay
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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.webkit.WebViewAssetLoader
import com.custom.pixelboard.R
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private const val LOCAL_GLOBE_URL =
    "https://appassets.androidplatform.net/assets/santa-tracker/index.html?v=11"

private val M3EDarkSurface = Color(0xFF121316)
private val M3EDarkContainer = Color(0xFF1C1F24)
private val M3EDarkPrimary = Color(0xFF8BE4B5)
private val M3EDarkOnPrimary = Color(0xFF003820)
private val M3EDarkOnSurface = Color(0xFFE4E6EC)
private val M3EDarkOnSurfaceVariant = Color(0xFFB8BEC8)

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun SantaGlobeScreen(
    modifier: Modifier = Modifier,
    focusTrackerSignal: Int = 0
) {
    val context = LocalContext.current
    val statusBarTopDp = WindowInsets.statusBars.asPaddingValues().calculateTopPadding().value
    val navBarBottomDp = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding().value

    var isPageLoaded by remember { mutableStateOf(false) }
    var hasMainFrameError by remember { mutableStateOf(false) }
    var webViewGeneration by remember { mutableIntStateOf(0) }
    var useSafeMapMode by remember { mutableStateOf(false) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var pendingGeoOrigin by remember { mutableStateOf<String?>(null) }
    var pendingGeoCallback by remember { mutableStateOf<GeolocationPermissions.Callback?>(null) }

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

    val activeGlobeUrl = if (useSafeMapMode) "$LOCAL_GLOBE_URL&safe_gl=1" else LOCAL_GLOBE_URL

    val assetLoader = remember(context) {
        WebViewAssetLoader.Builder()
            .addPathHandler("/assets/", WebViewAssetLoader.AssetsPathHandler(context))
            .build()
    }

    // Close open modal, side drawer, or layers popover on Android back press before finishing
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
              var pop = document.getElementById('layersPopover');
              if (pop && pop.classList.contains('open')) {
                pop.classList.remove('open');
                var lb = document.getElementById('layersBtn');
                if (lb) lb.classList.remove('active');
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

    // Inject system bar safe-area insets into CSS custom properties so controls never clip
    LaunchedEffect(isPageLoaded, statusBarTopDp, navBarBottomDp, webViewGeneration) {
        if (isPageLoaded) {
            webViewRef?.evaluateJavascript(
                """
                document.documentElement.style.setProperty('--safe-top', '${statusBarTopDp}px');
                document.documentElement.style.setProperty('--safe-bottom', '${navBarBottomDp}px');
                """.trimIndent(),
                null
            )
            val enabled = SantaLiveUpdateService.isServiceRunning || SantaLiveUpdateService.isUserEnabled(context)
            notifyJsLiveUpdateState(enabled)
        }
    }

    // When the user taps the Android Live Updates status pill or expandable card, close overlays and focus Santa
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
                        setBackgroundColor(AndroidColor.parseColor("#121316"))
                        isVerticalScrollBarEnabled = true
                        isHorizontalScrollBarEnabled = false
                        overScrollMode = WebView.OVER_SCROLL_IF_CONTENT_SCROLLS

                        // Keep default compositor layer (window is already hardware-accelerated)
                        // to avoid allocating an extra offscreen FBO that increases renderer memory pressure.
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
                            // Optional coarse-only location strictly for local time zone & general area weather
                            setGeolocationEnabled(true)
                        }

                        addJavascriptInterface(
                            object {
                                @JavascriptInterface
                                fun isSupported(): Boolean = true

                                @JavascriptInterface
                                fun isEnabled(): Boolean =
                                    SantaLiveUpdateService.isServiceRunning || SantaLiveUpdateService.isUserEnabled(ctx)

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
                                    progressPermille: Int
                                ) {
                                    if (!SantaLiveUpdateService.isServiceRunning) return
                                    runCatching {
                                        val intent = Intent(ctx, SantaLiveUpdateService::class.java).apply {
                                            action = SantaLiveUpdateService.ACTION_UPDATE
                                            putExtra(SantaLiveUpdateService.EXTRA_PHASE, phase)
                                            putExtra(SantaLiveUpdateService.EXTRA_DESTINATION, destination)
                                            putExtra(SantaLiveUpdateService.EXTRA_SUBTITLE, subtitle)
                                            putExtra(SantaLiveUpdateService.EXTRA_CHIP_TEXT, chipText)
                                            putExtra(SantaLiveUpdateService.EXTRA_PROGRESS, progressPermille)
                                        }
                                        ctx.startService(intent)
                                    }
                                }

                                @JavascriptInterface
                                fun openNotificationSettings() {
                                    post {
                                        runCatching {
                                            val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                                                putExtra(Settings.EXTRA_APP_PACKAGE, ctx.packageName)
                                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                            }
                                            ctx.startActivity(intent)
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
                                view?.evaluateJavascript(
                                    """
                                    document.documentElement.style.setProperty('--safe-top', '${statusBarTopDp}px');
                                    document.documentElement.style.setProperty('--safe-bottom', '${navBarBottomDp}px');
                                    """.trimIndent(),
                                    null
                                )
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
                Text(
                    text = stringResource(id = R.string.globe_loading_title),
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = (-0.5).sp
                    ),
                    color = M3EDarkOnSurface,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(id = R.string.globe_loading_privacy),
                    style = MaterialTheme.typography.bodySmall,
                    color = M3EDarkOnSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }

        if (hasMainFrameError) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(M3EDarkSurface)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = stringResource(id = R.string.globe_error_title),
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = (-0.6).sp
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
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}

/**
 * Material 3 Expressive shape-morphing organic polygon loader:
 * smoothly blends between an 8-petal scalloped clover and a 4-lobe soft diamond while rotating.
 */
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
            val blend = (sin(morphPhase) + 1f) * 0.5f // 0..1 smooth morph

            val path = Path()
            val samples = 96
            for (i in 0..samples) {
                val theta = (i.toFloat() / samples) * (2.0 * PI)
                // Blend between 4-lobe soft clover/diamond and 8-petal scalloped starburst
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

