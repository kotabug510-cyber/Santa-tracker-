package com.custom.pixelboard.ui

import android.annotation.SuppressLint
import android.graphics.Color as AndroidColor
import android.view.ViewGroup
import android.webkit.GeolocationPermissions
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.layout.statusBars
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.webkit.WebViewAssetLoader
import com.custom.pixelboard.R

private const val LOCAL_DISPATCH_URL =
    "https://appassets.androidplatform.net/assets/santa-tracker/index.html"

private val RadarBackdrop = Color(0xFF0B1018)
private val RadarInk = Color(0xFFF1F5F9)
private val RadarMuted = Color(0xFF94A3B8)
private val RadarAccent = Color(0xFF4ADE80)

/**
 * Full-bleed edge-to-edge Android WebView host for the self-contained single-file
 * North Pole Dispatch index.html radar app. Injects Android safe-area insets cleanly
 * into CSS custom properties and enforces zero geolocation access.
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun NorthPoleDispatchScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val statusBarTopDp = WindowInsets.statusBars.asPaddingValues().calculateTopPadding().value
    val navBarBottomDp = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding().value

    var isPageLoaded by remember { mutableStateOf(false) }
    var hasMainFrameError by remember { mutableStateOf(false) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    val assetLoader = remember(context) {
        WebViewAssetLoader.Builder()
            .addPathHandler("/assets/", WebViewAssetLoader.AssetsPathHandler(context))
            .build()
    }

    LaunchedEffect(isPageLoaded, statusBarTopDp, navBarBottomDp) {
        if (isPageLoaded) {
            webViewRef?.evaluateJavascript(
                """
                document.documentElement.style.setProperty('--safe-top', '${statusBarTopDp}px');
                document.documentElement.style.setProperty('--safe-bottom', '${navBarBottomDp}px');
                """.trimIndent(),
                null
            )
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            webViewRef?.destroy()
            webViewRef = null
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(RadarBackdrop)
    ) {
        AndroidView(
            modifier = Modifier
                .fillMaxSize()
                .testTag("north_pole_dispatch_webview"),
            factory = { ctx ->
                WebView(ctx).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    setBackgroundColor(AndroidColor.parseColor("#0B1018"))

                    settings.apply {
                        javaScriptEnabled = true
                        domStorageEnabled = true
                        cacheMode = WebSettings.LOAD_DEFAULT
                        useWideViewPort = true
                        loadWithOverviewMode = true
                        setSupportZoom(false)
                        builtInZoomControls = false
                        displayZoomControls = false
                        setGeolocationEnabled(false)
                    }

                    webChromeClient = object : WebChromeClient() {
                        override fun onGeolocationPermissionsShowPrompt(
                            origin: String?,
                            callback: GeolocationPermissions.Callback?
                        ) {
                            callback?.invoke(origin, false, false)
                        }
                    }

                    webViewClient = object : WebViewClient() {
                        override fun shouldInterceptRequest(
                            view: WebView?,
                            request: WebResourceRequest
                        ): WebResourceResponse? {
                            return assetLoader.shouldInterceptRequest(request.url)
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
                    }

                    loadUrl(LOCAL_DISPATCH_URL)
                    webViewRef = this
                }
            }
        )

        AnimatedVisibility(
            visible = !isPageLoaded && !hasMainFrameError,
            exit = fadeOut()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(RadarBackdrop)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                CircularProgressIndicator(
                    color = RadarAccent,
                    strokeWidth = 2.5.dp
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.headlineSmall,
                    color = RadarInk,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.dispatch_subtitle),
                    style = MaterialTheme.typography.labelMedium,
                    color = RadarMuted,
                    textAlign = TextAlign.Center
                )
            }
        }

        if (hasMainFrameError) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(RadarBackdrop)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Dispatch Radar Interrupted",
                    style = MaterialTheme.typography.headlineSmall,
                    color = RadarInk,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Unable to initialize the local radar view. Tap below to reload.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = RadarMuted,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(18.dp))
                Button(
                    onClick = {
                        hasMainFrameError = false
                        isPageLoaded = false
                        webViewRef?.loadUrl(LOCAL_DISPATCH_URL)
                    },
                    modifier = Modifier.testTag("retry_dispatch_button")
                ) {
                    Text(text = "Reload Dispatch")
                }
            }
        }
    }
}
