package com.ritmotu.core.protocol.atv

import com.ritmotu.core.data.connection.RemoteKey
import com.ritmotu.core.protocol.atv.proto.ControlFrame
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Test

/** Golden bytes for the :6466 control frames we send (ADR-0004). */
class ControlGoldenBytesTest {
    private fun hex(s: String) = s.chunked(2).map { it.toInt(16).toByte() }.toByteArray()

    @Test fun `key inject is a short press of the Android key code`() {
        assertArrayEquals(hex("520408171003"), ControlMessages.key(RemoteKey.OK).toByteArray())
        assertArrayEquals(hex("520508a4011003"), ControlMessages.key(RemoteKey.MUTE).toByteArray())
    }

    @Test fun `set active answers with the feature mask`() {
        assertEquals(615, ControlMessages.FEATURES)
        assertArrayEquals(hex("120308e704"), ControlMessages.setActive().toByteArray())
    }

    @Test fun `ping response echoes the value`() {
        assertArrayEquals(hex("4a020805"), ControlMessages.pingResponse(5).toByteArray())
    }

    @Test fun `configure carries the mask and client info`() {
        val frame = ControlFrame.parseFrom(ControlMessages.configure("m", "v", "1.0").toByteArray())
        assertEquals(615, frame.configure.features)
        assertEquals("com.ritmotu.tvremote", frame.configure.clientInfo.packageName)
        assertEquals("1.0", frame.configure.clientInfo.appVersion)
    }

    @Test fun `text echoes the TV counters and puts the cursor at the end`() {
        val edit = ControlMessages.text("abc", 7, 9).imeBatchEdit
        assertEquals(7, edit.imeCounter)
        assertEquals(9, edit.fieldCounter)
        assertEquals("abc", edit.getEdits(0).text.value)
        assertEquals(2, edit.getEdits(0).text.end)
    }

    @Test fun `plain text becomes one key press per character`() {
        val keys = requireNotNull(ControlMessages.textAsKeys("a1 .")).map { it.keyInject.keyCode }
        // KEYCODE_A, KEYCODE_1, KEYCODE_SPACE, KEYCODE_PERIOD
        assertEquals(listOf(29, 8, 62, 56), keys)
    }

    @Test fun `text with capitals or accents has no key form`() {
        assertEquals(null, ControlMessages.textAsKeys("Abc"))
        assertEquals(null, ControlMessages.textAsKeys("café"))
    }

    @Test fun `focus messages from the TV carry the field counter`() {
        val show = ControlFrame.parseFrom(byteArrayOf(0xB2.toByte(), 0x01, 0x04, 0x12, 0x02, 0x08, 0x05))
        assertEquals(5, show.imeShowRequest.textFieldStatus.counterField)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `text over 500 chars is refused`() {
        ControlMessages.text("x".repeat(ControlMessages.MAX_TEXT + 1), 0, 0)
    }

    @Test fun `every remote key has a distinct key code`() {
        val codes = RemoteKey.entries.map(ControlMessages::keyCode)
        assertEquals(codes.size, codes.toSet().size)
    }
}
