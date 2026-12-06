package com.ritmotu.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import com.ritmotu.app.ui.PlaceholderScreen
import dagger.hilt.android.AndroidEntryPoint

/** The single activity (ADR-0001). The Ritmotu theme replaces [MaterialTheme] in RIT-004. */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                PlaceholderScreen()
            }
        }
    }
}
