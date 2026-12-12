package com.ritmotu.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.ritmotu.app.remote.RemoteViewModel
import com.ritmotu.app.ui.FireTvSetupDialog
import com.ritmotu.app.ui.PairingDialog
import com.ritmotu.app.ui.RemoteScreen
import com.ritmotu.app.ui.TvPickerDialog
import com.ritmotu.app.ui.statusText
import com.ritmotu.core.data.connection.ConnectionState
import com.ritmotu.core.ui.theme.RitmotuTheme
import dagger.hilt.android.AndroidEntryPoint

/** The single activity (ADR-0001). All UI is wrapped in [RitmotuTheme]. */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val viewModel: RemoteViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            RitmotuTheme {
                val ui by viewModel.ui.collectAsState()
                RemoteScreen(
                    status = statusText(ui.tvName, ui.connection, ui.platform, ui.reconnecting),
                    showRetry = ui.connection is ConnectionState.Error,
                    onFind = viewModel::openPicker,
                    onRetry = viewModel::reconnect,
                    onKey = viewModel::press
                )
                if (ui.pickerOpen) {
                    TvPickerDialog(
                        scanning = ui.scanning,
                        found = ui.found,
                        onChoose = viewModel::choose,
                        onManual = viewModel::chooseManual,
                        onDismiss = viewModel::closePicker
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
}
