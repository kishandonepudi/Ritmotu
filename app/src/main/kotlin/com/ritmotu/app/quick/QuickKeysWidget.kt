package com.ritmotu.app.quick

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.ritmotu.app.R
import com.ritmotu.core.data.connection.RemoteKey
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/** Home-screen widget with Power, Vol+, Vol-, Mute and Home (F9). It only draws; [QuickKeyReceiver] sends. */
class QuickKeysWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        val views = RemoteViews(context.packageName, R.layout.quick_keys_widget)
        BUTTONS.forEach { (id, key) -> views.setOnClickPendingIntent(id, QuickKeyReceiver.intent(context, key)) }
        ids.forEach { manager.updateAppWidget(it, views) }
    }

    private companion object {
        val BUTTONS = listOf(
            R.id.quick_power to RemoteKey.POWER,
            R.id.quick_vol_down to RemoteKey.VOL_DOWN,
            R.id.quick_vol_up to RemoteKey.VOL_UP,
            R.id.quick_mute to RemoteKey.MUTE,
            R.id.quick_home to RemoteKey.HOME
        )
    }
}

/**
 * Handles widget taps. Not exported, so only our own PendingIntents reach it: other apps cannot press keys on
 * the user's TV through it.
 */
@AndroidEntryPoint
class QuickKeyReceiver : BroadcastReceiver() {
    @Inject lateinit var sender: QuickKeySender

    override fun onReceive(context: Context, intent: Intent) {
        val key = RemoteKey.entries.firstOrNull { it.name == intent.getStringExtra(EXTRA_KEY) } ?: return
        val pending = goAsync()
        val app = context.applicationContext
        // press() calls back in a finally block, so finish() runs on every path (sent, failed, timed out).
        sender.press(key) {
            try {
                showQuickFeedback(app, it)
            } finally {
                pending.finish()
            }
        }
    }

    internal companion object {
        private const val EXTRA_KEY = "key"

        fun intent(context: Context, key: RemoteKey): PendingIntent = PendingIntent.getBroadcast(
            context,
            key.ordinal,
            Intent(context, QuickKeyReceiver::class.java).putExtra(EXTRA_KEY, key.name),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
    }
}
