package com.pocketdnd.dnd

import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import android.util.Log

/**
 * Controls the device's Do Not Disturb (DND) mode.
 *
 * ## Android DND API Notes
 *
 * - DND is controlled via [NotificationManager.setInterruptionFilter]
 * - Requires ACCESS_NOTIFICATION_POLICY permission, granted through system settings
 * - The app cannot distinguish between DND changes made by the user vs. other apps
 * - [NotificationManager.getCurrentInterruptionFilter] returns the current DND state
 * - DND policies (priority-only, alarms-only, total-silence) are separate from the on/off state
 *
 * ## Limitations
 *
 * Android does not provide an API to determine WHO last changed DND.
 * We track our own changes with [DndTracker] but this is best-effort —
 * if another app changes DND between our checks, we cannot detect that reliably.
 */
class DndController(private val context: Context) {

    private val notificationManager =
        context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    /**
     * Tracks whether the app is responsible for the current DND state.
     * This helps avoid overriding user's manual DND changes.
     */
    private val tracker = DndTracker()

    /**
     * Checks if the app has been granted DND access through system settings.
     * This is NOT a runtime permission — it requires the user to manually
     * toggle access in Settings > Apps > Special access > Do Not Disturb access.
     */
    val isDndAccessGranted: Boolean
        get() = notificationManager.isNotificationPolicyAccessGranted

    /**
     * Returns true if DND is currently active on the device.
     */
    val isDndActive: Boolean
        get() = notificationManager.currentInterruptionFilter != NotificationManager.INTERRUPTION_FILTER_ALL

    /**
     * Returns the current interruption filter value.
     */
    val currentInterruptionFilter: Int
        get() = notificationManager.currentInterruptionFilter

    /**
     * Activates DND mode. Saves the previous state for later restoration.
     *
     * @return true if DND was successfully activated, false otherwise
     */
    fun activateDnd(): Boolean {
        if (!isDndAccessGranted) {
            Log.w(TAG, "Cannot activate DND: access not granted")
            return false
        }

        // Don't activate if already active (possibly by user)
        if (isDndActive) {
            Log.d(TAG, "DND already active, not changing. Marking as NOT app-controlled.")
            // DND is already on — we didn't turn it on, so don't take responsibility
            return true
        }

        return try {
            // Save the current state before we change anything
            tracker.saveStateBeforeChange(currentInterruptionFilter)

            // Use INTERRUPTION_FILTER_PRIORITY which allows priority notifications through
            // This is less aggressive than TOTAL_SILENCE and more user-friendly
            notificationManager.setInterruptionFilter(
                NotificationManager.INTERRUPTION_FILTER_PRIORITY
            )

            tracker.markActivatedByApp()
            Log.i(TAG, "DND activated by PocketDND (priority mode)")
            true
        } catch (e: SecurityException) {
            Log.e(TAG, "SecurityException activating DND: ${e.message}")
            false
        } catch (e: Exception) {
            Log.e(TAG, "Error activating DND: ${e.message}")
            false
        }
    }

    /**
     * Deactivates DND mode, restoring the previous interruption filter.
     * Only deactivates if the app was the one that activated it.
     *
     * @param force If true, deactivates regardless of who activated it.
     *              Use with caution — typically only when user explicitly disables automation.
     * @return true if DND was deactivated or was already off, false on error
     */
    fun deactivateDnd(force: Boolean = false): Boolean {
        if (!isDndAccessGranted) {
            Log.w(TAG, "Cannot deactivate DND: access not granted")
            return false
        }

        if (!isDndActive) {
            Log.d(TAG, "DND already inactive")
            tracker.reset()
            return true
        }

        // Check if we should deactivate
        if (!force && !tracker.wasActivatedByApp()) {
            Log.i(TAG, "DND was not activated by app, respecting user's manual DND setting")
            return false
        }

        return try {
            val restoreFilter = tracker.getPreviousFilter()
            notificationManager.setInterruptionFilter(restoreFilter)
            tracker.reset()
            Log.i(TAG, "DND deactivated by PocketDND, restored filter: $restoreFilter")
            true
        } catch (e: SecurityException) {
            Log.e(TAG, "SecurityException deactivating DND: ${e.message}")
            false
        } catch (e: Exception) {
            Log.e(TAG, "Error deactivating DND: ${e.message}")
            false
        }
    }

    /**
     * Called when the user manually changes DND (detected through observation).
     * Resets the app's tracking so we don't try to undo the user's change.
     */
    fun onManualDndChange() {
        if (tracker.wasActivatedByApp()) {
            Log.i(TAG, "DND appears to have been manually changed. Resetting app tracking.")
            tracker.reset()
        }
    }

    /**
     * Checks if the current DND state matches what we expect.
     * If it doesn't, the user (or another app) likely changed it.
     */
    fun checkForManualChange(): Boolean {
        if (!tracker.wasActivatedByApp()) return false

        // If we activated DND but it's now off, user turned it off manually
        if (!isDndActive) {
            Log.i(TAG, "DND was turned off externally while app had it on")
            tracker.reset()
            return true
        }
        return false
    }

    /**
     * Creates an intent to open the system DND access settings page.
     */
    fun createDndAccessSettingsIntent(): Intent {
        return Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    /**
     * Resets all tracking state. Call when automation is fully disabled.
     */
    fun resetTracking() {
        tracker.reset()
    }

    companion object {
        private const val TAG = "DndController"
    }
}

/**
 * Internal tracker for DND state changes made by the app.
 * Thread-safe through @Synchronized access.
 */
internal class DndTracker {
    private var activatedByApp = false
    private var previousFilter = NotificationManager.INTERRUPTION_FILTER_ALL

    @Synchronized
    fun saveStateBeforeChange(currentFilter: Int) {
        previousFilter = currentFilter
    }

    @Synchronized
    fun markActivatedByApp() {
        activatedByApp = true
    }

    @Synchronized
    fun wasActivatedByApp(): Boolean = activatedByApp

    @Synchronized
    fun getPreviousFilter(): Int = previousFilter

    @Synchronized
    fun reset() {
        activatedByApp = false
        previousFilter = NotificationManager.INTERRUPTION_FILTER_ALL
    }
}
