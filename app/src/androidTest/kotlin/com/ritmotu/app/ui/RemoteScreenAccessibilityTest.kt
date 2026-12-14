package com.ritmotu.app.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.junit4.accessibility.enableAccessibilityChecks
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.ritmotu.app.BuildConfig
import com.ritmotu.core.data.connection.ConnectionState
import com.ritmotu.core.ui.theme.RitmotuTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RemoteScreenAccessibilityTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Before
    fun checkAccessibility() {
        // Fails on low contrast or small touch targets in anything the test touches.
        composeRule.enableAccessibilityChecks()
    }

    /** Choices passed to onTouchpadChange, in order (the screen persists them through it). */
    private val touchpadChoices = mutableListOf<Boolean>()

    private fun setScreen(
        status: String = statusText("Living room", ConnectionState.Connected),
        startOnTouchpad: Boolean = false
    ) = composeRule.setContent {
        RitmotuTheme {
            var touchpad by remember { mutableStateOf(startOnTouchpad) }
            RemoteScreen(
                status,
                showRetry = false,
                onFind = {},
                onAbout = {},
                onRetry = {},
                onKey = {},
                onKeyboard = {},
                touchpad = touchpad,
                onTouchpadChange = {
                    touchpadChoices += it
                    touchpad = it
                }
            )
        }
    }

    @Test
    fun everyRemoteButtonHasASpokenLabel() {
        setScreen()
        listOf(
            "Power", "Assistant and search", "Keyboard", "Mute",
            "Up", "Down", "Left", "Right", "OK", "Back", "Home", "Menu",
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
    fun wordmarkIsReadOnceAndBrandMarkAndVersionStampAreSilent() {
        setScreen()
        composeRule.onAllNodesWithText("Ritmotu").assertCountEquals(1)
        // The tile is decorative (null description) and the version stamp is cleared from semantics.
        composeRule.onAllNodes(hasContentDescription("Ritmotu", substring = true)).assertCountEquals(0)
        composeRule.onAllNodesWithText("v${BuildConfig.VERSION_NAME}", substring = true).assertCountEquals(0)
    }

    @Test
    fun touchpadToggleReportsItsState() {
        setScreen()
        composeRule.onAllNodesWithTag(TOUCHPAD_TAG).assertCountEquals(0)
        composeRule.onNodeWithContentDescription("Use touchpad").performScrollTo()
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "D-pad on"))
            .performClick()
        composeRule.onNodeWithTag(TOUCHPAD_TAG).assertExists()
        composeRule.onNodeWithContentDescription("Use D-pad").performScrollTo()
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Touchpad on"))
            .performClick()
        composeRule.onNodeWithContentDescription("OK").assertExists()
    }

    @Test
    fun savedTouchpadChoiceIsShownAndChangesAreReported() {
        setScreen(startOnTouchpad = true)
        composeRule.onNodeWithTag(TOUCHPAD_TAG).assertExists()
        composeRule.onNodeWithContentDescription("Use D-pad").performScrollTo().performClick()
        composeRule.onAllNodesWithTag(TOUCHPAD_TAG).assertCountEquals(0)
        assertEquals(listOf(false), touchpadChoices)
    }
}
