package com.custom.pixelboard

import android.content.Context
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.custom.pixelboard.ui.SantaGlobeScreen
import com.custom.pixelboard.ui.theme.SantaTrackerTheme
import java.io.File

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        cleanStaleWebViewVariationSeeds()
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContent {
            SantaTrackerTheme {
                SantaGlobeScreen()
            }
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
