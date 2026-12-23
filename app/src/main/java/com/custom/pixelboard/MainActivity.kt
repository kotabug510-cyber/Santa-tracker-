package com.custom.pixelboard

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import com.custom.pixelboard.liveupdate.SantaLiveUpdateService
import com.custom.pixelboard.ui.SantaGlobeScreen
import com.custom.pixelboard.ui.theme.SantaTrackerTheme
import java.io.File

class MainActivity : ComponentActivity() {

    private var focusTrackerSignal by mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        cleanStaleWebViewVariationSeeds()
        SantaLiveUpdateService.ensureNotificationChannel(this)
        if (intent?.getBooleanExtra(SantaLiveUpdateService.EXTRA_FROM_LIVE_UPDATE, false) == true) {
            focusTrackerSignal += 1
        }
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContent {
            SantaTrackerTheme {
                SantaGlobeScreen(focusTrackerSignal = focusTrackerSignal)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (intent.getBooleanExtra(SantaLiveUpdateService.EXTRA_FROM_LIVE_UPDATE, false)) {
            focusTrackerSignal += 1
        }
    }

    /**
     * Removes empty or truncated WebView variations seed placeholder files from this app's
     * private app_webview directory before Chromium initializes, preventing spurious
     * "Seed missing signature" errors on startup.
     */
    private fun cleanStaleWebViewVariationSeeds() {
        runCatching {
            val webViewDir = getDir("webview", Context.MODE_PRIVATE)
            listOf("variations_seed", "variations_seed_new").forEach { name ->
                val seedFile = File(webViewDir, name)
                if (seedFile.exists() && seedFile.isFile && seedFile.length() < 32L) {
                    seedFile.delete()
                }
            }
        }
    }
}
