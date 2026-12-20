package com.custom.pixelboard.ui

import android.annotation.SuppressLint
import android.app.Activity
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
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeOut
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.webkit.WebViewAssetLoader
import com.custom.pixelboard.R

private const val LOCAL_GLOBE_URL =
    "https://appassets.androidplatform.net/assets/santa-tracker/index.html"

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun SantaGlobeScreen(modifier: Modifier = Modifier) {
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

    // Close open modal, side drawer, or layers popover on Android back press before finishing
    BackHandler(enabled = true) {
        val wv = webViewRef ?: return@BackHandler
        wv.evaluateJavascript(
            """
            (function() {
              var openModal = document.querySelector('.modal-backdrop.open');
              if (openModal) {
                openModal.classList.remove('open');
                document.querySelectorAll('.m3-seg-btn.active').forEach(function(b) { b.classList.remove('active'); });
                return 'closed';
              }
              var drawer = document.getElementById('sideDrawer');
              if (drawer && drawer.classList.contains('open')) {
                drawer.classList.remove('open');
                var bd = document.getElementById('drawerBackdrop');
                if (bd) bd.classList.remove('open');
                return 'closed';
              }
              var pop = document.getElementById('layersPopover');
              if (pop && pop.classList.contains('open')) { pop.classList.remove('open'); return 'closed'; }
              return 'none';
            })();
            """.trimIndent()
        ) { result ->
            if (result == "\"none\"") {
                (context as? Activity)?.finish()
            }
        }
    }

    // Inject system bar safe-area insets into CSS custom properties so controls never clip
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
            .background(Color(0xFF0F1511))
    ) {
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
                    setBackgroundColor(AndroidColor.parseColor("#0F1511"))

                    settings.apply {
                        javaScriptEnabled = true
                        domStorageEnabled = true
                        databaseEnabled = true
                        mediaPlaybackRequiresUserGesture = false
                        cacheMode = WebSettings.LOAD_DEFAULT
                        useWideViewPort = true
                        loadWithOverviewMode = true
                        setSupportZoom(false)
                        builtInZoomControls = false
                        displayZoomControls = false
                        // Strictly disable browser geolocation (zero location services)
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

                    loadUrl(LOCAL_GLOBE_URL)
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
                    .background(Color(0xFF0F1511))
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_santa_launcher),
                    contentDescription = stringResource(id = R.string.app_name),
                    modifier = Modifier
                        .size(76.dp)
                        .clip(RoundedCornerShape(24.dp))
                )
                Spacer(modifier = Modifier.height(18.dp))
                CircularProgressIndicator(
                    color = Color(0xFF8BD4A9),
                    strokeWidth = 3.dp
                )
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = stringResource(id = R.string.globe_loading_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = Color(0xFFDEE4DD),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(id = R.string.globe_loading_privacy),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF8B938B),
                    textAlign = TextAlign.Center
                )
            }
        }

        if (hasMainFrameError) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF0F1511))
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = stringResource(id = R.string.globe_error_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(id = R.string.globe_error_desc),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFCBD5E1),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(18.dp))
                Button(
                    onClick = {
                        hasMainFrameError = false
                        isPageLoaded = false
                        webViewRef?.loadUrl(LOCAL_GLOBE_URL)
                    },
                    modifier = Modifier.testTag("retry_globe_button")
                ) {
                    Text(text = stringResource(id = R.string.globe_retry_action))
                }
            }
        }
    }
}
