package com.ritmotu.core.protocol.adb

import android.view.KeyEvent
import com.ritmotu.core.data.connection.RemoteKey

/**
 * One shell line that passed the ADR-0002 allow-list. Only [AdbCommandBuilder] can create it, so the
 * shell stream never accepts a raw string. [toString] hides the line because it may carry typed text.
 */
class AdbCommand internal constructor(internal val line: String) {
    override fun toString(): String = "AdbCommand(<redacted>)"
}

/**
 * The single place that turns user actions into ADB shell commands (ADR-0002 allow-list).
 * Any change here is a security boundary change and needs a Security review.
 */
object AdbCommandBuilder {
    /** Longest text accepted by [text] (ADR-0002). */
    const val MAX_TEXT_LENGTH = 500

    private const val MAX_PACKAGE_LENGTH = 255
    private val packageRegex = Regex("^[a-zA-Z]\\w*(\\.\\w+)+$")

    /** `input keyevent <code>`; the code comes only from [keyCode]. */
    fun keyEvent(key: RemoteKey): AdbCommand = AdbCommand("input keyevent ${keyCode(key)}")

    /**
     * `input text <escaped>`. `[A-Za-z0-9]` pass through, space becomes `%s`, every other printable
     * character is backslash-escaped. Control characters (newline, CR, tab, NUL, DEL) are rejected,
     * because a backslash-escaped newline is a shell line continuation, not a literal.
     *
     * @throws IllegalArgumentException if [s] is empty, longer than [MAX_TEXT_LENGTH] or has a control character.
     */
    fun text(s: String): AdbCommand {
        require(s.isNotEmpty() && s.length <= MAX_TEXT_LENGTH) { "text length out of range" }
        val escaped = StringBuilder(s.length * 2)
        for (c in s) {
            require(!c.isISOControl()) { "control character in text" }
            when {
                c.isAsciiAlphanumeric() -> escaped.append(c)
                c == ' ' -> escaped.append("%s")
                else -> escaped.append('\\').append(c)
            }
        }
        return AdbCommand("input text $escaped")
    }

    /**
     * `monkey -p <pkg> 1` to open an app by package name.
     *
     * @throws IllegalArgumentException if [pkg] is not a valid Android package name.
     */
    fun launch(pkg: String): AdbCommand {
        require(pkg.length <= MAX_PACKAGE_LENGTH && packageRegex.matches(pkg)) { "invalid package name" }
        return AdbCommand("monkey -p $pkg 1")
    }

    /** The only source of key codes. The unit test checks it covers every [RemoteKey]. */
    private val keyCodes: Map<RemoteKey, Int> =
        mapOf(
            RemoteKey.UP to KeyEvent.KEYCODE_DPAD_UP,
            RemoteKey.DOWN to KeyEvent.KEYCODE_DPAD_DOWN,
            RemoteKey.LEFT to KeyEvent.KEYCODE_DPAD_LEFT,
            RemoteKey.RIGHT to KeyEvent.KEYCODE_DPAD_RIGHT,
            RemoteKey.OK to KeyEvent.KEYCODE_DPAD_CENTER,
            RemoteKey.BACK to KeyEvent.KEYCODE_BACK,
            RemoteKey.HOME to KeyEvent.KEYCODE_HOME,
            RemoteKey.MENU to KeyEvent.KEYCODE_MENU,
            RemoteKey.VOL_UP to KeyEvent.KEYCODE_VOLUME_UP,
            RemoteKey.VOL_DOWN to KeyEvent.KEYCODE_VOLUME_DOWN,
            RemoteKey.MUTE to KeyEvent.KEYCODE_VOLUME_MUTE,
            RemoteKey.POWER to KeyEvent.KEYCODE_POWER,
            RemoteKey.PLAY_PAUSE to KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE,
            RemoteKey.REWIND to KeyEvent.KEYCODE_MEDIA_REWIND,
            RemoteKey.FAST_FORWARD to KeyEvent.KEYCODE_MEDIA_FAST_FORWARD,
            RemoteKey.ASSISTANT to KeyEvent.KEYCODE_SEARCH
        )

    /** Android key code for [key]. */
    fun keyCode(key: RemoteKey): Int = keyCodes.getValue(key)

    private fun Char.isAsciiAlphanumeric(): Boolean = this in 'a'..'z' || this in 'A'..'Z' || this in '0'..'9'
}
