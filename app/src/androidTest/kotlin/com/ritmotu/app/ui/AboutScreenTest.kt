package com.ritmotu.app.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.accessibility.enableAccessibilityChecks
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.ritmotu.app.BuildConfig
import com.ritmotu.core.ui.theme.RitmotuTheme
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AboutScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Before
    fun checkAccessibility() {
        // Fails on low contrast or small touch targets in anything the test touches.
        composeRule.enableAccessibilityChecks()
    }

    private var page: InfoPage? = InfoPage.ABOUT

    private fun show() = composeRule.setContent {
        RitmotuTheme {
            var current by remember { mutableStateOf(page) }
            current?.let { shown ->
                InfoPages(shown) {
                    current = it
                    page = it
                }
            }
        }
    }

    @Test
    fun aboutShowsPublisherVersionAndVerbatimDisclaimer() {
        show()
        composeRule.onNodeWithText("Ritmotu").assertIsDisplayed()
        composeRule.onNodeWithText("by Freetia").assertIsDisplayed()
        composeRule.onNodeWithText("Version ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})")
            .assertIsDisplayed()
        composeRule.onNodeWithText(DISCLAIMER).performScrollTo().assertIsDisplayed()
    }

    @Test
    fun privacyPolicyOpensAndShowsBundledText() {
        show()
        composeRule.onNodeWithText("Privacy policy").performScrollTo().performClick()
        composeRule.onNodeWithText("We collect no personal data.", substring = true).assertIsDisplayed()
    }

    @Test
    fun licensesOpenAndShowBundledText() {
        show()
        composeRule.onNodeWithText("Open-source licenses").performScrollTo().performClick()
        composeRule.onNodeWithText("Open-source licences", substring = true).assertIsDisplayed()
        composeRule.onAllNodesWithText("Apache License 2.0", substring = true).onFirst().assertExists()
    }

    @Test
    fun backGoesFromDocumentToAboutThenToRemote() {
        page = InfoPage.LICENSES
        show()
        composeRule.onNodeWithText("Back").performClick()
        composeRule.onNodeWithText("by Freetia").assertIsDisplayed()
        composeRule.onNodeWithText("Back").performClick()
        composeRule.waitForIdle()
        assertNull(page)
    }

    private companion object {
        // Typed out, not read from strings.xml, so a reworded disclaimer fails here.
        const val DISCLAIMER = "Ritmotu is an independent app and is not affiliated with, endorsed by, " +
            "or sponsored by Google LLC or Amazon.com, Inc. Android TV and Google TV are trademarks of " +
            "Google LLC. Fire TV is a trademark of Amazon.com, Inc. or its affiliates."
    }
}
