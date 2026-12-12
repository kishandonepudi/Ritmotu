package com.ritmotu.app.quick

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import com.ritmotu.app.R

/** A short plain-text hint when a widget or tile press did not reach the TV. A sent key needs no message. */
internal fun showQuickFeedback(context: Context, result: QuickResult) {
    val message = when (result) {
        QuickResult.SENT -> return
        QuickResult.NO_TV -> R.string.quick_no_tv
        QuickResult.NEEDS_PAIRING -> R.string.quick_needs_pairing
        QuickResult.FAILED -> R.string.quick_failed
    }
    val app = context.applicationContext
    Handler(Looper.getMainLooper()).post { Toast.makeText(app, message, Toast.LENGTH_SHORT).show() }
}
