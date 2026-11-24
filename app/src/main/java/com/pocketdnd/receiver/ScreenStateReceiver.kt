package com.pocketdnd.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.util.Log

/**
 * Receives screen on/off broadcasts.
 *
 * Note: ACTION_SCREEN_ON and ACTION_SCREEN_OFF are NOT available as
 * manifest-declared receivers. They must be registered dynamically
 * with [Context.registerReceiver].
 */
class ScreenStateReceiver : BroadcastReceiver() {

    var listener: ScreenStateListener? = null

    override fun onReceive(context: Context?, intent: Intent?) {
        when (intent?.action) {
            Intent.ACTION_SCREEN_ON -> {
                Log.d(TAG, "Screen ON")
                listener?.onScreenStateChanged(true)
            }
            Intent.ACTION_SCREEN_OFF -> {
                Log.d(TAG, "Screen OFF")
                listener?.onScreenStateChanged(false)
            }
        }
    }

    interface ScreenStateListener {
        fun onScreenStateChanged(isScreenOn: Boolean)
    }

    companion object {
        private const val TAG = "ScreenStateReceiver"

        fun createIntentFilter(): IntentFilter {
            return IntentFilter().apply {
                addAction(Intent.ACTION_SCREEN_ON)
                addAction(Intent.ACTION_SCREEN_OFF)
            }
        }
    }
}
