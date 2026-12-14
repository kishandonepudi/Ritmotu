package com.ritmotu.app.ui

import androidx.compose.ui.test.DeviceConfigurationOverride
import androidx.compose.ui.test.FontScale
import androidx.compose.ui.test.ForcedSize
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.accessibility.enableAccessibilityChecks
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.then
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.ritmotu.core.data.connection.ConnectionError
import com.ritmotu.core.data.connection.ConnectionState
import com.ritmotu.core.ui.theme.RitmotuTheme
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * The remote on the phones and tablet we target, at normal and double font size. Forced sizes
 * larger than the test device are drawn at a lower density, so run these on a tablet.
 */
@RunWith(AndroidJUnit4::class)
class RemoteScreenSizesTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Before
    fun checkAccessibility() {
        composeRule.enableAccessibilityChecks()
    }

    private fun show(width: Dp, height: Dp, fontScale: Float = 1f, touchpad: Boolean = false) = composeRule.setContent {
        DeviceConfigurationOverride(
            DeviceConfigurationOverride.ForcedSize(DpSize(width, height)) then
                DeviceConfigurationOverride.FontScale(fontScale)
        ) {
            RitmotuTheme {
                RemoteScreen(
                    statusText("Living room", ConnectionState.Error(ConnectionError.TIMEOUT)),
                    showRetry = true,
                    onFind = {},
                    onAbout = {},
                    onRetry = {},
                    onKey = {},
                    onKeyboard = {},
                    touchpad = touchpad,
                    onTouchpadChange = {}
                )
            }
        }
    }

    private fun assertKeysUsable() {
        Keys.forEach { name ->
            composeRule.onNodeWithContentDescription(name)
                .performScrollTo()
                .assertIsDisplayed()
                .assertHeightIsAtLeast(MIN_KEY)
        }
        listOf("Retry", "TVs", "About").forEach { label ->
            composeRule.onNodeWithText(label).assertIsDisplayed().assertHeightIsAtLeast(MIN_KEY)
        }
        composeRule.onNodeWithTag(STATUS_TAG).assertIsDisplayed()
    }

    // Every key fully on screen with no scrolling: the whole node, not a clipped sliver of it.
    private fun assertFitsWithoutScrolling() {
        Keys.forEach { name ->
            val node = composeRule.onNodeWithContentDescription(name).assertIsDisplayed().fetchSemanticsNode()
            assertEquals(name, node.size.height.toFloat(), node.boundsInRoot.height, 1f)
        }
    }

    @Test
    fun nordCe3LiteNeedsNoScrolling() {
        show(411.dp, 914.dp)
        assertFitsWithoutScrolling()
    }

    @Test
    fun nordCe3LiteAtLargeFontNeedsNoScrolling() {
        show(411.dp, 914.dp, fontScale = 1.3f)
        assertFitsWithoutScrolling()
    }

    @Test
    fun commonPhoneNeedsNoScrolling() {
        show(360.dp, 740.dp)
        assertFitsWithoutScrolling()
    }

    @Test
    fun phoneLandscapeNeedsNoScrolling() {
        show(860.dp, 411.dp)
        assertFitsWithoutScrolling()
    }

    @Test
    fun realmePadPortraitNeedsNoScrolling() {
        show(686.dp, 1143.dp)
        assertFitsWithoutScrolling()
    }

    @Test
    fun realmePadLandscapeNeedsNoScrolling() {
        show(1143.dp, 686.dp)
        assertFitsWithoutScrolling()
    }

    @Test
    fun nordCe3Lite() {
        show(411.dp, 914.dp)
        assertKeysUsable()
    }

    @Test
    fun nordCe3LiteAtDoubleFont() {
        show(411.dp, 914.dp, fontScale = 2f)
        assertKeysUsable()
    }

    @Test
    fun smallPhone() {
        show(360.dp, 640.dp)
        assertKeysUsable()
    }

    @Test
    fun smallPhoneAtDoubleFont() {
        show(360.dp, 640.dp, fontScale = 2f)
        assertKeysUsable()
    }

    @Test
    fun realmePad() {
        show(686.dp, 1143.dp)
        assertKeysUsable()
    }

    @Test
    fun realmePadAtDoubleFont() {
        show(686.dp, 1143.dp, fontScale = 2f)
        assertKeysUsable()
    }

    @Test
    fun touchpadFitsASmallPhoneAtDoubleFont() {
        show(360.dp, 640.dp, fontScale = 2f, touchpad = true)
        composeRule.onNodeWithTag(TOUCHPAD_TAG).performScrollTo().assertIsDisplayed().assertHeightIsAtLeast(MIN_KEY)
    }

    private companion object {
        val MIN_KEY = 64.dp
        val Keys = listOf(
            "Power", "Assistant and search", "Keyboard", "Mute",
            "Up", "Down", "Left", "Right", "OK", "Back", "Home", "Menu",
            "Volume down", "Volume up", "Rewind", "Play or pause", "Fast forward", "Use touchpad"
        )
    }
}
