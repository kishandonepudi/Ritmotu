package com.ritmotu.app.ui

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RemoteLayoutTest {
    private fun assertPadFits(layout: RemoteLayout, width: Dp) {
        val panes = if (layout.twoPane) 2 else 1
        val used = layout.padSize * panes + layout.gutter * 2 + if (layout.twoPane) PaneGap else 0.dp
        assertTrue("pad ${layout.padSize} too wide for $width", used <= width)
    }

    @Test
    fun nordCe3LitePortraitIsOnePaneAndFitsTheWidth() {
        val layout = remoteLayout(411.dp, 860.dp)
        assertFalse(layout.twoPane)
        assertPadFits(layout, 411.dp)
        assertTrue(layout.keyHeight >= 64.dp)
    }

    @Test
    fun smallPhoneKeepsAPadBigEnoughForThreeKeysDownTheMiddle() {
        val layout = remoteLayout(320.dp, 520.dp)
        assertFalse(layout.twoPane)
        assertEquals(208.dp, layout.padSize)
        assertPadFits(layout, 320.dp)
    }

    @Test
    fun tabletPortraitSplitsIntoTwoPanesWithBiggerKeys() {
        val layout = remoteLayout(686.dp, 1100.dp)
        assertTrue(layout.twoPane)
        assertPadFits(layout, 686.dp)
        assertTrue(layout.keyHeight > 64.dp)
    }

    @Test
    fun phoneLandscapeSplitsIntoTwoPanes() {
        val layout = remoteLayout(860.dp, 390.dp)
        assertTrue(layout.twoPane)
        assertPadFits(layout, 860.dp)
    }

    @Test
    fun keysStopGrowingAtTheCap() {
        assertEquals(96.dp, remoteLayout(1280.dp, 1800.dp).keyHeight)
    }
}
