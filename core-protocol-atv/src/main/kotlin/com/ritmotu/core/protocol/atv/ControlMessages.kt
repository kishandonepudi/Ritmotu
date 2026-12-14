package com.ritmotu.core.protocol.atv

import android.view.KeyEvent
import com.ritmotu.core.data.connection.RemoteKey
import com.ritmotu.core.protocol.atv.proto.ControlClientInfo
import com.ritmotu.core.protocol.atv.proto.ControlConfigure
import com.ritmotu.core.protocol.atv.proto.ControlFrame
import com.ritmotu.core.protocol.atv.proto.ControlImeBatchEdit
import com.ritmotu.core.protocol.atv.proto.ControlImeEdit
import com.ritmotu.core.protocol.atv.proto.ControlImeText
import com.ritmotu.core.protocol.atv.proto.ControlKeyInject
import com.ritmotu.core.protocol.atv.proto.ControlPingResponse
import com.ritmotu.core.protocol.atv.proto.ControlSetActive
import com.ritmotu.core.protocol.atv.proto.KeyDirection

/** Builds the client → TV control frames of ADR-0004 (:6466). Pure, so golden-byte tests cover them. */
object ControlMessages {
    /** PING | KEY | IME | POWER | VOLUME | APP_LINK: the features we use (RIT-013). */
    const val FEATURES = 0b10_0110_0111

    /** Max characters per text send (ADR-0004). */
    const val MAX_TEXT = 500

    fun configure(model: String, vendor: String, appVersion: String): ControlFrame = ControlFrame.newBuilder()
        .setConfigure(
            ControlConfigure.newBuilder().setFeatures(FEATURES).setClientInfo(
                ControlClientInfo.newBuilder()
                    .setModel(model)
                    .setVendor(vendor)
                    .setReservedFlag(1)
                    .setReservedText("1")
                    .setPackageName(PACKAGE_NAME)
                    .setAppVersion(appVersion)
            )
        ).build()

    fun setActive(): ControlFrame =
        ControlFrame.newBuilder().setSetActive(ControlSetActive.newBuilder().setFeatures(FEATURES)).build()

    fun pingResponse(value: Int): ControlFrame =
        ControlFrame.newBuilder().setPingResponse(ControlPingResponse.newBuilder().setValue(value)).build()

    fun key(key: RemoteKey): ControlFrame = ControlFrame.newBuilder().setKeyInject(
        ControlKeyInject.newBuilder().setKeyCode(keyCode(key)).setDirection(KeyDirection.KEY_DIRECTION_SHORT)
    ).build()

    /** Replaces the focused TV field with [text]. @throws IllegalArgumentException if it is too long. */
    fun text(text: String, imeCounter: Int, fieldCounter: Int): ControlFrame {
        require(text.length <= MAX_TEXT) { "text too long" }
        val cursor = (text.length - 1).coerceAtLeast(0)
        return ControlFrame.newBuilder().setImeBatchEdit(
            ControlImeBatchEdit.newBuilder()
                .setImeCounter(imeCounter)
                .setFieldCounter(fieldCounter)
                .addEdits(
                    ControlImeEdit.newBuilder().setInsert(1).setText(
                        ControlImeText.newBuilder().setStart(cursor).setEnd(cursor).setValue(text)
                    )
                )
        ).build()
    }

    /**
     * [text] as one key press per character, for when the TV has not opened a keyboard session and so
     * would drop an IME edit. Null if any character has no plain key (capitals, accents, most symbols).
     */
    fun textAsKeys(text: String): List<ControlFrame>? = text.map { c ->
        val code = charKeyCode(c) ?: return null
        ControlFrame.newBuilder().setKeyInject(
            ControlKeyInject.newBuilder().setKeyCode(code).setDirection(KeyDirection.KEY_DIRECTION_SHORT)
        ).build()
    }

    private fun charKeyCode(c: Char): Int? = when (c) {
        in 'a'..'z' -> KeyEvent.KEYCODE_A + (c - 'a')
        in '0'..'9' -> KeyEvent.KEYCODE_0 + (c - '0')
        else -> CHAR_KEY_CODES[c]
    }

    private val CHAR_KEY_CODES = mapOf(
        ' ' to KeyEvent.KEYCODE_SPACE,
        '.' to KeyEvent.KEYCODE_PERIOD,
        ',' to KeyEvent.KEYCODE_COMMA,
        '-' to KeyEvent.KEYCODE_MINUS,
        '/' to KeyEvent.KEYCODE_SLASH,
        '@' to KeyEvent.KEYCODE_AT,
        '\'' to KeyEvent.KEYCODE_APOSTROPHE
    )

    /** Android KeyEvent key codes, as the protocol carries them. */
    fun keyCode(key: RemoteKey): Int = KEY_CODES.getValue(key)

    private val KEY_CODES = mapOf(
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

    private const val PACKAGE_NAME = "com.ritmotu.tvremote"
}
