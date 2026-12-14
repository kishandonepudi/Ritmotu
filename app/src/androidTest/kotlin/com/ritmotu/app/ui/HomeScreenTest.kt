package com.ritmotu.app.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.DeviceConfigurationOverride
import androidx.compose.ui.test.FontScale
import androidx.compose.ui.test.ForcedSize
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.accessibility.enableAccessibilityChecks
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.then
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.ritmotu.app.remote.SavedTv
import com.ritmotu.core.data.connection.TvPlatform
import com.ritmotu.core.discovery.DiscoveredTv
import com.ritmotu.core.ui.theme.RitmotuTheme
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class HomeScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val bedroom = SavedTv("a1", "Living room", "192.168.1.20", TvPlatform.ANDROID_TV, nickname = "Bedroom")
    private val twins = listOf(
        DiscoveredTv("Living room", "192.168.1.21", TvPlatform.ANDROID_TV),
        DiscoveredTv("Living room", "192.168.1.22", TvPlatform.FIRE_TV),
        // The saved TV answering the scan must not show a second time.
        DiscoveredTv("Living room", "192.168.1.20", TvPlatform.ANDROID_TV)
    )

    private val chosenSaved = mutableListOf<SavedTv>()
    private val chosenFound = mutableListOf<DiscoveredTv>()
    private val renamed = mutableListOf<Pair<SavedTv, String>>()
    private val forgotten = mutableListOf<SavedTv>()

    @Before
    fun checkAccessibility() {
        composeRule.enableAccessibilityChecks()
    }

    private fun show(
        scanning: Boolean = false,
        connectedId: String? = null,
        size: DpSize = DpSize(411.dp, 914.dp),
        fontScale: Float = 1f
    ) = composeRule.setContent {
        DeviceConfigurationOverride(
            DeviceConfigurationOverride.ForcedSize(size) then DeviceConfigurationOverride.FontScale(fontScale)
        ) { Home(scanning, connectedId) }
    }

    @Composable
    private fun Home(scanning: Boolean, connectedId: String?) {
        RitmotuTheme {
            HomeScreen(
                scanning = scanning,
                found = twins,
                saved = listOf(bedroom),
                connectedId = connectedId,
                actions = HomeActions(
                    onConnect = { entry ->
                        entry.saved?.let { chosenSaved += it }
                        entry.found?.let { chosenFound += it }
                    },
                    onRename = { tv, name -> renamed += tv to name },
                    onForget = { forgotten += it },
                    onManual = { _, _ -> true },
                    onSearchAgain = {},
                    onAbout = {},
                    onClearAll = {}
                )
            )
        }
    }

    // The Home buttons are fixed on screen except with a huge font, when they sit at the end of the list.
    private fun scrollTo(text: String) {
        if (composeRule.onAllNodesWithText(text).fetchSemanticsNodes().isEmpty()) {
            composeRule.onNode(hasScrollAction()).performScrollToNode(hasText(text))
        }
    }

    @Test
    fun sameNamedTvsAreToldApartByAddressAndType() {
        show()
        listOf("IP address 192.168.1.21", "IP address 192.168.1.22").forEach {
            scrollTo(it)
            composeRule.onNodeWithText(it).assertIsDisplayed()
        }
        composeRule.onAllNodesWithText("IP address 192.168.1.20").assertCountEquals(1)
        scrollTo("Fire TV")
        composeRule.onAllNodesWithText("Fire TV").onFirst().assertIsDisplayed()
    }

    @Test
    fun connectedTvSaysSoInWordsAndTapsConnect() {
        show(connectedId = "a1")
        composeRule.onNodeWithText("Bedroom").assertIsDisplayed()
        composeRule.onNodeWithText("Connected").assertIsDisplayed()
        composeRule.onNodeWithText("Bedroom").performClick()
        assertEquals(listOf(bedroom), chosenSaved)
        scrollTo("IP address 192.168.1.21")
        composeRule.onNodeWithText("IP address 192.168.1.21").performClick()
        assertEquals(twins.first(), chosenFound.single())
    }

    @Test
    fun renameKeepsAtMostThirtyLetters() {
        show()
        composeRule.onNodeWithText("Rename").performClick()
        composeRule.onNode(hasSetTextAction() and hasText("Bedroom")).performTextReplacement("A".repeat(40))
        composeRule.onNodeWithText("Save").performClick()
        assertEquals(bedroom to "A".repeat(30), renamed.single())
    }

    @Test
    fun scanningShowsProgressInWordsAndHoldsSearchAgain() {
        show(scanning = true)
        composeRule.onNodeWithText("Looking for TVs on your Wi-Fi…").assertIsDisplayed()
        composeRule.onNodeWithText("Searching…").assertIsNotEnabled()
    }

    @Test
    fun clearAllAsksBeforeWiping() {
        show()
        scrollTo("Clear all data")
        composeRule.onNodeWithText("Clear all data").performClick()
        composeRule.onAllNodesWithText("Clear all data?").onFirst().assertIsDisplayed()
    }

    @Test
    fun forgetAsksFirstAndKeepCancels() {
        show()
        composeRule.onNodeWithText("Forget").performClick()
        composeRule.onNodeWithText("Keep").performClick()
        assertEquals(emptyList<SavedTv>(), forgotten)
        composeRule.onNodeWithText("Forget").performClick()
        composeRule.onAllNodesWithText("Forget").onLast().performClick()
        assertEquals(listOf(bedroom), forgotten)
    }

    private fun assertCardUsable() {
        scrollTo("Bedroom")
        listOf("Rename", "Forget").forEach {
            composeRule.onNodeWithText(it).performScrollTo().assertIsDisplayed().assertHeightIsAtLeast(48.dp)
        }
        scrollTo("IP address 192.168.1.22")
        composeRule.onNodeWithText("IP address 192.168.1.22").assertIsDisplayed()
        scrollTo("Clear all data")
        composeRule.onNodeWithText("Clear all data").assertIsDisplayed()
    }

    @Test
    fun smallPhoneAtDoubleFont() {
        show(size = DpSize(320.dp, 640.dp), fontScale = 2f)
        assertCardUsable()
    }

    @Test
    fun nordCe3Lite() {
        show(size = DpSize(411.dp, 914.dp))
        assertCardUsable()
    }

    @Test
    fun realmePadPortrait() {
        show(size = DpSize(686.dp, 1143.dp))
        assertCardUsable()
    }

    @Test
    fun realmePadLandscape() {
        show(size = DpSize(1143.dp, 686.dp))
        assertCardUsable()
    }
}
