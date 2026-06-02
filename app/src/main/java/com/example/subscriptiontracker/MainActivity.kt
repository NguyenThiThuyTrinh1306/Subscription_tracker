package com.example.subscriptiontracker

import android.graphics.Color
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.SystemBarStyle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import com.example.subscriptiontracker.core.theme.SubTrackTheme
import com.example.subscriptiontracker.ui.SubTrackApp

class MainActivity : ComponentActivity() {
    private var widgetHomeSignal by mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        val wasProcessAlive = isProcessAlive
        isProcessAlive = true
        super.onCreate(savedInstanceState)
        if (wasProcessAlive && intent.shouldOpenHomeFromWidget()) {
            widgetHomeSignal++
        }
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.BLACK),
        )
        setContent {
            SubTrackTheme {
                SubTrackApp(widgetHomeSignal = widgetHomeSignal)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (intent.shouldOpenHomeFromWidget()) {
            widgetHomeSignal++
        }
    }

    private fun Intent?.shouldOpenHomeFromWidget(): Boolean {
        return this?.getBooleanExtra(EXTRA_OPEN_HOME_FROM_WIDGET, false) == true
    }

    companion object {
        const val EXTRA_OPEN_HOME_FROM_WIDGET = "extra_open_home_from_widget"
        private var isProcessAlive = false
    }
}
