package com.pocketdnd.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.pocketdnd.data.SettingsRepository
import com.pocketdnd.service.PocketMonitoringService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Restarts the monitoring service after device reboot if automation was enabled.
 */
class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context?, intent: Intent?) {
        if (context == null) return

        if (intent?.action == Intent.ACTION_BOOT_COMPLETED ||
            intent?.action == "android.intent.action.QUICKBOOT_POWERON"
        ) {
            Log.i(TAG, "Boot completed, checking if automation should restart")

            val pendingResult = goAsync()
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val settingsRepo = SettingsRepository(context)
                    val settings = settingsRepo.settingsFlow.first()

                    if (settings.isAutomationEnabled) {
                        Log.i(TAG, "Automation was enabled, restarting monitoring service")
                        PocketMonitoringService.start(context)
                    } else {
                        Log.d(TAG, "Automation not enabled, not starting service")
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Error checking settings on boot: ${e.message}")
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }

    companion object {
        private const val TAG = "BootReceiver"
    }
}
