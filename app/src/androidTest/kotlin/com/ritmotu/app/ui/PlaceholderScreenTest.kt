package com.ritmotu.app.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.ritmotu.app.R
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PlaceholderScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun showsPlaceholderMessage() {
        val expected = InstrumentationRegistry.getInstrumentation().targetContext
            .getString(R.string.placeholder_message)

        composeRule.setContent { PlaceholderScreen() }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag(PLACEHOLDER_MESSAGE_TAG)
            .assertIsDisplayed()
            .assertTextEquals(expected)
    }
}
