package com.ritmotu.app.ui

import com.ritmotu.core.data.connection.RemoteKey
import org.junit.Assert.assertEquals
import org.junit.Test

class TouchpadKeyTest {
    private val min = 100f

    @Test
    fun `short movement is a tap`() {
        assertEquals(RemoteKey.OK, touchpadKey(0f, 0f, min))
        assertEquals(RemoteKey.OK, touchpadKey(99f, -99f, min))
    }

    @Test
    fun `horizontal swipes map to left and right`() {
        assertEquals(RemoteKey.RIGHT, touchpadKey(150f, 20f, min))
        assertEquals(RemoteKey.LEFT, touchpadKey(-150f, -20f, min))
    }

    @Test
    fun `vertical swipes map to up and down`() {
        assertEquals(RemoteKey.DOWN, touchpadKey(20f, 150f, min))
        assertEquals(RemoteKey.UP, touchpadKey(-20f, -150f, min))
    }

    @Test
    fun `dominant axis wins on diagonals`() {
        assertEquals(RemoteKey.DOWN, touchpadKey(120f, 130f, min))
        assertEquals(RemoteKey.LEFT, touchpadKey(-130f, 120f, min))
    }

    @Test
    fun `exact threshold counts as a swipe`() {
        assertEquals(RemoteKey.RIGHT, touchpadKey(100f, 0f, min))
    }

    @Test
    fun `equal axes resolve horizontally`() {
        assertEquals(RemoteKey.RIGHT, touchpadKey(150f, 150f, min))
        assertEquals(RemoteKey.LEFT, touchpadKey(-150f, -150f, min))
    }
}
