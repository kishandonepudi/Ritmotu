package com.ritmotu.app

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalView
import androidx.core.content.edit
import androidx.core.view.WindowCompat
import com.ritmotu.app.remote.RemoteViewModel
import com.ritmotu.app.ui.FireTvSetupDialog
import com.ritmotu.app.ui.HomeActions
import com.ritmotu.app.ui.HomeScreen
import com.ritmotu.app.ui.InfoPage
import com.ritmotu.app.ui.InfoPages
import com.ritmotu.app.ui.KeyboardDialog
import com.ritmotu.app.ui.LookScreen
import com.ritmotu.app.ui.PairingDialog
import com.ritmotu.app.ui.RemoteScreen
import com.ritmotu.app.ui.statusText
import com.ritmotu.core.data.connection.ConnectionState
import com.ritmotu.core.ui.theme.RitmotuLook
import com.ritmotu.core.ui.theme.RitmotuTheme
import dagger.hilt.android.AndroidEntryPoint

/** The single activity (ADR-0001). All UI is wrapped in [RitmotuTheme]. */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val viewModel: RemoteViewModel by viewModels()

    // UI choices only, in a private file; shared_prefs is excluded from backup and transfer.
    private val uiPrefs by lazy { getSharedPreferences(UI_PREFS, Context.MODE_PRIVATE) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var look by rememberSaveable { mutableStateOf(savedLook()) }
            // Asked once, on first launch; About can bring it back.
            var picking by rememberSaveable { mutableStateOf(!uiPrefs.contains(KEY_LOOK)) }
            // Above the picker, so changing the look from About comes back to About.
            var info by rememberSaveable { mutableStateOf<InfoPage?>(null) }
            SystemBarIcons(look)
            RitmotuTheme(look) {
                if (picking) {
                    LookScreen(look, onSelect = { look = it }) {
                        uiPrefs.edit { putString(KEY_LOOK, look.name) }
                        picking = false
                    }
                    BackHandler(enabled = uiPrefs.contains(KEY_LOOK)) {
                        look = savedLook()
                        picking = false
                    }
                } else {
                    Screens(info, onInfo = { info = it }, onLook = { picking = true })
                }
            }
        }
    }

    // Dark icons on the Light look, light icons on Colorful's indigo.
    @Composable
    private fun SystemBarIcons(look: RitmotuLook) {
        val view = LocalView.current
        SideEffect {
            WindowCompat.getInsetsController(window, view).run {
                isAppearanceLightStatusBars = look == RitmotuLook.LIGHT
                isAppearanceLightNavigationBars = look == RitmotuLook.LIGHT
            }
        }
    }

    @Composable
    private fun Screens(info: InfoPage?, onInfo: (InfoPage?) -> Unit, onLook: () -> Unit) {
        val ui by viewModel.ui.collectAsState()
        var keyboardOpen by rememberSaveable { mutableStateOf(false) }
        val homeActions = remember { homeActions(onAbout = { onInfo(InfoPage.ABOUT) }) }
        var touchpad by rememberSaveable { mutableStateOf(uiPrefs.getBoolean(KEY_TOUCHPAD, false)) }
        // The TV list is home until a TV is chosen; launching with a saved TV goes straight to the remote.
        val home = ui.pickerOpen || ui.tvName == null
        LaunchedEffect(home) { if (home && !viewModel.ui.value.pickerOpen) viewModel.openPicker() }
        BackHandler(enabled = info == null && !home, onBack = viewModel::openPicker)
        BackHandler(enabled = info == null && home && ui.tvName != null, onBack = viewModel::closePicker)
        // Full pages, not dialogs: the legal text is long and needs to scroll.
        val page = info
        if (page != null) {
            InfoPages(page, onLook = onLook, onNavigate = onInfo)
        } else if (home) {
            HomeScreen(
                scanning = ui.scanning,
                found = ui.found,
                saved = ui.saved,
                connectedId = ui.currentId.takeIf { ui.connection == ConnectionState.Connected },
                actions = homeActions
            )
        } else {
            RemoteScreen(
                status = statusText(ui.tvName, ui.connection, ui.platform, ui.reconnecting),
                showRetry = ui.connection is ConnectionState.Error,
                onFind = viewModel::openPicker,
                onAbout = { onInfo(InfoPage.ABOUT) },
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
        ui.fireSetup?.let {
            FireTvSetupDialog(it, viewModel::confirmFireSetup, viewModel::cancelFireSetup)
        }
        ui.pairing?.let {
            PairingDialog(it, viewModel::submitCode, viewModel::retryPairing, viewModel::cancelPairing)
        }
    }

    private fun savedLook(): RitmotuLook =
        RitmotuLook.entries.firstOrNull { it.name == uiPrefs.getString(KEY_LOOK, null) } ?: RitmotuLook.COLORFUL

    private fun homeActions(onAbout: () -> Unit) = HomeActions(
        onConnect = { entry -> entry.saved?.let(viewModel::chooseSaved) ?: entry.found?.let(viewModel::choose) },
        onRename = viewModel::rename,
        onForget = viewModel::forget,
        onManual = viewModel::chooseManual,
        onSearchAgain = viewModel::openPicker,
        onAbout = onAbout,
        onClearAll = viewModel::clearAllData,
        onInfo = { entry ->
            // Show info popup with full details
            showInfoDialog(entry)
        }
    )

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
        const val KEY_LOOK = "look"
    }
}
