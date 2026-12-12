package com.ritmotu.app

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.core.content.edit
import com.ritmotu.app.remote.RemoteViewModel
import com.ritmotu.app.ui.FireTvSetupDialog
import com.ritmotu.app.ui.InfoPage
import com.ritmotu.app.ui.InfoPages
import com.ritmotu.app.ui.KeyboardDialog
import com.ritmotu.app.ui.PairingDialog
import com.ritmotu.app.ui.RemoteScreen
import com.ritmotu.app.ui.TvPickerActions
import com.ritmotu.app.ui.TvPickerDialog
import com.ritmotu.app.ui.statusText
import com.ritmotu.core.data.connection.ConnectionState
import com.ritmotu.core.ui.theme.RitmotuTheme
import dagger.hilt.android.AndroidEntryPoint

/** The single activity (ADR-0001). All UI is wrapped in [RitmotuTheme]. */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val viewModel: RemoteViewModel by viewModels()

    // UI choices only, in a private file; shared_prefs is excluded from backup and transfer.
    private val uiPrefs by lazy { getSharedPreferences(UI_PREFS, Context.MODE_PRIVATE) }

    private val pickerActions by lazy {
        TvPickerActions(
            onChoose = viewModel::choose,
            onSaved = viewModel::chooseSaved,
            onForget = viewModel::forget,
            onManual = viewModel::chooseManual,
            onClearAll = viewModel::clearAllData,
            onDismiss = viewModel::closePicker
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            RitmotuTheme {
                val ui by viewModel.ui.collectAsState()
                var keyboardOpen by rememberSaveable { mutableStateOf(false) }
                var info by rememberSaveable { mutableStateOf<InfoPage?>(null) }
                var touchpad by rememberSaveable { mutableStateOf(uiPrefs.getBoolean(KEY_TOUCHPAD, false)) }
                // Full pages, not dialogs: the legal text is long and needs to scroll.
                val page = info
                if (page != null) {
                    InfoPages(page) { info = it }
                } else {
                    RemoteScreen(
                        status = statusText(ui.tvName, ui.connection, ui.platform, ui.reconnecting),
                        showRetry = ui.connection is ConnectionState.Error,
                        onFind = viewModel::openPicker,
                        onAbout = { info = InfoPage.ABOUT },
                        onRetry = viewModel::reconnect,
                        onKey = viewModel::press,
                        onKeyboard = { keyboardOpen = true },
                        touchpad = touchpad,
                        onTouchpadChange = { on ->
                            touchpad = on
                            uiPrefs.edit { putBoolean(KEY_TOUCHPAD, on) }
                        }
                    )
                }
                if (keyboardOpen) {
                    KeyboardDialog(
                        onSend = { text ->
                            viewModel.type(text)
                            keyboardOpen = false
                        },
                        onDismiss = { keyboardOpen = false }
                    )
                }
                if (ui.pickerOpen) {
                    TvPickerDialog(
                        scanning = ui.scanning,
                        found = ui.found,
                        saved = ui.saved,
                        actions = pickerActions
                    )
                }
                ui.fireSetup?.let {
                    FireTvSetupDialog(it, viewModel::confirmFireSetup, viewModel::cancelFireSetup)
                }
                ui.pairing?.let {
                    PairingDialog(it, viewModel::submitCode, viewModel::retryPairing, viewModel::cancelPairing)
                }
            }
        }
    }

    // Reconnects pause while the screen is hidden and retry at once when it is back (ADR-0004).
    override fun onStart() {
        super.onStart()
        viewModel.setForeground(true)
    }

    override fun onStop() {
        viewModel.setForeground(false)
        super.onStop()
    }

    private companion object {
        const val UI_PREFS = "ritmotu_ui"
        const val KEY_TOUCHPAD = "touchpad"
    }
}
