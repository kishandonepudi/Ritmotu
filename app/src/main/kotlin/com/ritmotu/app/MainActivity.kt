package com.ritmotu.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.ritmotu.app.ui.PlaceholderScreen
import com.ritmotu.core.ui.theme.RitmotuTheme
import dagger.hilt.android.AndroidEntryPoint

/** The single activity (ADR-0001). All UI is wrapped in [RitmotuTheme]. */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            RitmotuTheme {
                PlaceholderScreen()
            }
        }
    }
}
