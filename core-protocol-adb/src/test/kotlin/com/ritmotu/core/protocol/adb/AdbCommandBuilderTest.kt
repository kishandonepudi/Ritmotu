package com.ritmotu.core.protocol.adb

import com.ritmotu.core.data.connection.RemoteKey
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class AdbCommandBuilderTest {
    private val shellMeta = "\\;&|$`'\"()<>*?[]{}#~!=^"

    @Test
    fun `every RemoteKey maps to its golden Android key code`() {
        val golden =
            mapOf(
                RemoteKey.UP to 19,
                RemoteKey.DOWN to 20,
                RemoteKey.LEFT to 21,
                RemoteKey.RIGHT to 22,
                RemoteKey.OK to 23,
                RemoteKey.BACK to 4,
                RemoteKey.HOME to 3,
                RemoteKey.MENU to 82,
                RemoteKey.VOL_UP to 24,
                RemoteKey.VOL_DOWN to 25,
                RemoteKey.MUTE to 164,
                RemoteKey.POWER to 26,
                RemoteKey.PLAY_PAUSE to 85,
                RemoteKey.REWIND to 89,
                RemoteKey.FAST_FORWARD to 90,
                RemoteKey.ASSISTANT to 84
            )
        assertEquals(16, RemoteKey.entries.size)
        assertEquals(RemoteKey.entries.toSet(), golden.keys)
        golden.forEach { (key, code) ->
            assertEquals(key.name, code, AdbCommandBuilder.keyCode(key))
            assertEquals("input keyevent $code", AdbCommandBuilder.keyEvent(key).line)
        }
    }

    @Test
    fun `alphanumerics pass through and space becomes percent s`() {
        assertEquals("input text Hello%sWorld42", AdbCommandBuilder.text("Hello World42").line)
    }

    @Test
    fun `punctuation is backslash escaped`() {
        assertEquals("input text a\\.b\\@c\\-d", AdbCommandBuilder.text("a.b@c-d").line)
    }

    @Test
    fun `injection payloads are neutralised`() {
        val payloads =
            listOf(
                "; reboot",
                "a && rm -rf /",
                "a || reboot",
                "\$(reboot)",
                "`reboot`",
                "'; reboot; '",
                "\"; reboot; \"",
                "a | sh",
                "a > /sdcard/x",
                "\${IFS}reboot",
                "\\; reboot"
            )
        payloads.forEach { payload ->
            val arg = AdbCommandBuilder.text(payload).line.removePrefix("input text ")
            assertEveryMetaEscaped(payload, arg)
            assertFalse(payload, arg.contains(' '))
        }
    }

    @Test
    fun `newline, carriage return, tab, NUL and DEL are rejected`() {
        listOf("a\nreboot", "a\rreboot", "a\treboot", "a\u0000b", "a\u007Fb", "\n").forEach {
            assertRejected { AdbCommandBuilder.text(it) }
        }
    }

    @Test
    fun `empty and over-long text are rejected, max length is accepted`() {
        assertRejected { AdbCommandBuilder.text("") }
        assertRejected { AdbCommandBuilder.text("a".repeat(AdbCommandBuilder.MAX_TEXT_LENGTH + 1)) }
        val max = AdbCommandBuilder.text("a".repeat(AdbCommandBuilder.MAX_TEXT_LENGTH))
        assertTrue(max.line.endsWith("a".repeat(AdbCommandBuilder.MAX_TEXT_LENGTH)))
    }

    @Test
    fun `valid package builds monkey command`() {
        assertEquals("monkey -p com.example.app_1 1", AdbCommandBuilder.launch("com.example.app_1").line)
    }

    @Test
    fun `invalid or injected package names are rejected`() {
        listOf(
            "",
            "noDots",
            "1com.example",
            "com.example;reboot",
            "com.example && reboot",
            "com.example\$(reboot)",
            "com.example`reboot`",
            "com.example'x",
            "com.example\"x",
            "com.example\nreboot",
            "com.example/.Main",
            "com..example",
            "com.example.",
            "com.ex ample",
            "com.exämple",
            "a." + "b".repeat(300)
        ).forEach { assertRejected { AdbCommandBuilder.launch(it) } }
    }

    @Test
    fun `command toString never reveals typed text`() {
        assertFalse(AdbCommandBuilder.text("secret").toString().contains("secret"))
    }

    private fun assertEveryMetaEscaped(payload: String, arg: String) {
        var i = 0
        while (i < arg.length) {
            val c = arg[i]
            if (c == '\\') {
                assertTrue(payload, i + 1 < arg.length)
                i += 2
                continue
            }
            assertFalse("$payload: unescaped '$c'", c in shellMeta)
            i++
        }
    }

    private fun assertRejected(block: () -> Unit) {
        try {
            block()
            fail("expected IllegalArgumentException")
        } catch (_: IllegalArgumentException) {
            // expected
        }
    }
}
