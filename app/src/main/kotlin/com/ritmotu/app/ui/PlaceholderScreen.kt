package com.ritmotu.app.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import com.ritmotu.app.R

/** Test tag of the placeholder message. */
const val PLACEHOLDER_MESSAGE_TAG = "placeholder_message"

/** Temporary start screen until the device list (feature-devices) exists. */
@Composable
fun PlaceholderScreen(modifier: Modifier = Modifier) {
    Surface(modifier = modifier.fillMaxSize()) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = stringResource(R.string.placeholder_message),
                modifier = Modifier.testTag(PLACEHOLDER_MESSAGE_TAG)
            )
        }
    }
}
