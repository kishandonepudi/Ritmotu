package com.ritmotu.app.quick

import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import com.ritmotu.core.data.connection.RemoteKey
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/** Quick-settings tile that sends Power to the last-used TV (F9). A stateless action, so it never shows "on". */
@AndroidEntryPoint
class PowerTileService : TileService() {
    @Inject lateinit var sender: QuickKeySender

    override fun onStartListening() {
        qsTile?.apply {
            state = Tile.STATE_INACTIVE
            updateTile()
        }
    }

    override fun onClick() {
        // Someone holding a locked phone must not switch the TV off.
        if (isLocked) unlockAndRun(::press) else press()
    }

    private fun press() {
        val app = applicationContext
        sender.press(RemoteKey.POWER) { showQuickFeedback(app, it) }
    }
}
