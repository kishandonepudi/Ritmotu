package com.ritmotu.app.ui

import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.accessibility.enableAccessibilityChecks
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.swipeRight
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.ritmotu.core.data.connection.RemoteKey
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TouchpadTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Before
    fun checkAccessibility() {
        // Fails on low contrast or small touch targets in anything the test touches.
        composeRule.enableAccessibilityChecks()
    }

    private val sent = mutableListOf<RemoteKey>()

    private fun pad() = composeRule.onNodeWithTag(TOUCHPAD_TAG)

    private fun setPad() = composeRule.setContent {
        Touchpad({ sent += it }, Modifier.size(264.dp).testTag(TOUCHPAD_TAG))
    }

    @Test
    fun eachSwipeSendsOneDirection() {
        setPad()
        pad().performTouchInput { swipeRight() }
        pad().performTouchInput { swipeLeft() }
        pad().performTouchInput { swipeUp() }
        pad().performTouchInput { swipeDown() }
        composeRule.waitForIdle()
        assertEquals(listOf(RemoteKey.RIGHT, RemoteKey.LEFT, RemoteKey.UP, RemoteKey.DOWN), sent)
    }

    @Test
    fun tapSendsOk() {
        setPad()
        pad().performTouchInput { click() }
        composeRule.waitForIdle()
        assertEquals(listOf(RemoteKey.OK), sent)
    }
}
