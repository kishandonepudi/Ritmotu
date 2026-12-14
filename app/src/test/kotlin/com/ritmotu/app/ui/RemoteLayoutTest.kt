package com.ritmotu.app.ui

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

// Rough header heights: wordmark, status and a button row on a phone; one row on a wide window.
private val PhoneHeader = 170.dp
private val WideHeader = 90.dp

class RemoteLayoutTest {
    private fun body(width: Dp, height: Dp): RemoteBody {
        val layout = remoteLayout(width, height)
        val header = if (layout.twoPane) WideHeader else PhoneHeader
        return remoteBody(layout.twoPane, width - layout.gutter * 2, height - header)
    }

    private fun assertFits(width: Dp, height: Dp) {
        val layout = remoteLayout(width, height)
        val header = if (layout.twoPane) WideHeader else PhoneHeader
        val body = body(width, height)
        assertEquals("$width x $height scrolls", height - header, body.height)
        val content = width - layout.gutter * 2
        val paneWidth = if (layout.twoPane) (content - PaneGap) / 2 else content
        assertTrue("pad ${body.padSize} wider than $paneWidth", body.padSize <= paneWidth)
    }

    @Test
    fun nordCe3LiteFitsWithoutScrolling() {
        assertFalse(remoteLayout(411.dp, 860.dp).twoPane)
        assertFits(411.dp, 860.dp)
    }

    @Test
    fun commonPhonesFitWithoutScrolling() {
        assertFits(360.dp, 740.dp)
        assertFits(393.dp, 851.dp)
        assertFits(360.dp, 690.dp)
    }

    @Test
    fun tabletsFitWithoutScrollingBothWays() {
        assertTrue(remoteLayout(686.dp, 1100.dp).twoPane)
        assertFits(686.dp, 1100.dp)
        assertFits(1143.dp, 650.dp)
    }

    @Test
    fun phoneLandscapeFitsWithoutScrolling() {
        assertTrue(remoteLayout(860.dp, 390.dp).twoPane)
        assertFits(860.dp, 390.dp)
    }

    @Test
    fun padNeverShrinksBelowThreeTouchTargets() {
        assertEquals(MinPad, body(320.dp, 520.dp).padSize)
    }

    @Test
    fun onlyATinyScreenFallsBackToScrolling() {
        val tiny = body(320.dp, 520.dp)
        assertTrue(tiny.height > 520.dp - PhoneHeader)
    }

    @Test
    fun keysGetMostOfATallPhone() {
        val b = body(411.dp, 860.dp)
        val keyHeight = (b.height - b.padSize - KeyGap * KEY_ROWS) / KEY_ROWS
        assertTrue("keys $keyHeight", keyHeight >= 80.dp)
    }
}
