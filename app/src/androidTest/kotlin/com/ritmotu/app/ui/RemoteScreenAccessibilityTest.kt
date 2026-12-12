package com.ritmotu.app.ui

import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.ritmotu.core.data.connection.ConnectionState
import com.ritmotu.core.ui.theme.RitmotuTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RemoteScreenAccessibilityTest {
    @get:Rule
    val composeRule = createComposeRule()

    private fun setScreen(status: String = statusText("Living room", ConnectionState.Connected)) =
        composeRule.setContent {
            RitmotuTheme {
                RemoteScreen(status, showRetry = false, onFind = {}, onRetry = {}, onKey = {}, onKeyboard = {})
            }
        }

    @Test
    fun everyRemoteButtonHasASpokenLabel() {
        setScreen()
        listOf(
            "Power", "Keyboard", "Mute", "Up", "Down", "Left", "Right", "OK", "Back", "Home", "Menu",
            "Volume down", "Volume up", "Rewind", "Play or pause", "Fast forward"
        ).forEach { name ->
            composeRule.onNodeWithContentDescription(name).performScrollTo().assertHasClickAction()
        }
    }

    @Test
    fun noClickableNodeIsUnlabelled() {
        setScreen()
        val clickable = composeRule.onAllNodes(hasClickAction()).fetchSemanticsNodes()
        assertTrue(clickable.isNotEmpty())
        clickable.forEach { node ->
            val config = node.config
            val described = config.getOrNull(SemanticsProperties.ContentDescription).orEmpty().any { it.isNotBlank() }
            val texted = config.getOrNull(SemanticsProperties.Text).orEmpty().any { it.isNotBlank() }
            assertTrue("Clickable node ${node.id} has no label", described || texted)
        }
    }

    @Test
    fun statusLineIsAPoliteLiveRegion() {
        setScreen()
        composeRule.onNodeWithTag(STATUS_TAG)
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Polite))
            .assert(hasContentDescription("Connected to Living room"))
    }

    @Test
    fun touchpadToggleReportsItsState() {
        setScreen()
        composeRule.onAllNodesWithTag(TOUCHPAD_TAG).assertCountEquals(0)
        composeRule.onNodeWithText("Use touchpad").performScrollTo()
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "D-pad on"))
            .performClick()
        composeRule.onNodeWithTag(TOUCHPAD_TAG).assertExists()
        composeRule.onNodeWithText("Use D-pad").performScrollTo()
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Touchpad on"))
            .performClick()
        composeRule.onNodeWithContentDescription("OK").assertExists()
    }
}
