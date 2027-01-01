package com.pocketdnd.detection

import android.os.Handler
import android.os.Looper
import android.util.Log
import com.pocketdnd.data.AppSettings
import com.pocketdnd.data.PocketState
import com.pocketdnd.dnd.DndController
import com.pocketdnd.sensor.ProximitySensorManager

interface DelayScheduler {
    fun postDelayed(delayMs: Long, runnable: Runnable)
    fun removeCallbacks(runnable: Runnable)
}

class DefaultHandlerScheduler : DelayScheduler {
    private val handler: Handler by lazy { Handler(Looper.getMainLooper()) }
    override fun postDelayed(delayMs: Long, runnable: Runnable) {
        handler.postDelayed(runnable, delayMs)
    }
    override fun removeCallbacks(runnable: Runnable) {
        handler.removeCallbacks(runnable)
    }
}

/**
 * Core detection engine that determines when the device is in a pocket
 * and manages DND activation/deactivation accordingly.
 *
 * ## Detection Logic
 *
 * The state machine works as follows:
 *
 * ```
 * IDLE / DEVICE_IN_USE
 *   ↓ (screen off + proximity near)
 * POSSIBLY_IN_POCKET
 *   ↓ (conditions maintained for confirmationDuration)
 *   ↓ (if conditions break → back to IDLE)
 * IN_POCKET (DND activated)
 *   ↓ (screen on + proximity far)
 * POSSIBLY_OUT_OF_POCKET
 *   ↓ (conditions maintained for brief confirmation)
 *   ↓ (if conditions break → back to IN_POCKET)
 * DEVICE_IN_USE (DND deactivated if app-activated)
 * ```
 *
 * ## Why not just proximity sensor?
 *
 * Proximity sensor alone is unreliable because:
 * - Phone face-down on table triggers "near"
 * - Cases or screen protectors can interfere
 * - Some sensors have very short range (< 1cm)
 * - Video calls use proximity to turn off screen
 *
 * Combining screen state provides much better accuracy:
 * - Screen off + near → likely in pocket/bag
 * - Screen on + near → likely face-down or in a call
 * - Screen off + far → likely on table
 */
class PocketDetectionManager(
    private val dndController: DndController,
    private val scheduler: DelayScheduler = DefaultHandlerScheduler()
) {


    private var currentState = PocketState.IDLE
    private var isScreenOn = true
    private var isProximityNear = false
    private var settings = AppSettings()
    private var listener: PocketStateListener? = null

    // Pending confirmation runnables
    private var pocketConfirmationRunnable: Runnable? = null
    private var outOfPocketConfirmationRunnable: Runnable? = null
    private var nearClearDebounceRunnable: Runnable? = null

    /** Out-of-pocket confirmation is shorter since the user is actively reaching for the phone */
    private val outOfPocketConfirmationMs = 2000L

    /**
     * Debounce window for brief FAR flickers from hardware proximity sensors (e.g. tmd2755)
     * while the screen remains OFF during pocket confirmation.
     */
    private val nearClearDebounceMs = 1500L

    val state: PocketState get() = currentState

    fun setListener(listener: PocketStateListener?) {
        this.listener = listener
    }

    fun updateSettings(newSettings: AppSettings) {
        settings = newSettings
    }

    /**
     * Called when screen state changes (via broadcast receiver).
     */
    fun onScreenStateChanged(screenOn: Boolean) {
        isScreenOn = screenOn
        Log.d(TAG, "Screen state changed: screenOn=$screenOn")
        evaluateState()
    }

    /**
     * Called when proximity sensor value changes.
     */
    fun onProximityChanged(isNear: Boolean) {
        isProximityNear = isNear
        Log.d(TAG, "Proximity changed: isNear=$isNear")
        evaluateState()
    }

    /**
     * Evaluates current conditions and transitions the state machine.
     */
    private fun evaluateState() {
        val screenConditionMet = if (settings.requireScreenOff) !isScreenOn else true
        val pocketConditionsMet = screenConditionMet && isProximityNear
        val outConditionsMet = isScreenOn && !isProximityNear

        Log.d(TAG, "Evaluating: state=$currentState, screenOn=$isScreenOn, " +
                "proximityNear=$isProximityNear, pocketConditions=$pocketConditionsMet, " +
                "outConditions=$outConditionsMet")

        when (currentState) {
            PocketState.IDLE, PocketState.DEVICE_IN_USE -> {
                if (pocketConditionsMet) {
                    transitionTo(PocketState.POSSIBLY_IN_POCKET)
                    startPocketConfirmation()
                } else if (isScreenOn && !isProximityNear) {
                    transitionTo(PocketState.DEVICE_IN_USE)
                }
            }

            PocketState.POSSIBLY_IN_POCKET -> {
                if (!screenConditionMet) {
                    // Explicit screen wake cancels confirmation immediately
                    cancelNearClearDebounce()
                    cancelPocketConfirmation()
                    transitionTo(if (isScreenOn) PocketState.DEVICE_IN_USE else PocketState.IDLE)
                } else if (!isProximityNear) {
                    // Brief FAR flicker while screen is OFF — debounce before cancelling
                    startNearClearDebounce()
                } else {
                    // Sensor returned to NEAR — cancel any pending flicker cancellation
                    cancelNearClearDebounce()
                }
            }

            PocketState.IN_POCKET -> {
                // Check if user manually changed DND
                if (dndController.checkForManualChange()) {
                    Log.i(TAG, "User manually changed DND while in pocket state")
                    // Don't change state, just stop tracking DND
                }

                if (outConditionsMet) {
                    transitionTo(PocketState.POSSIBLY_OUT_OF_POCKET)
                    startOutOfPocketConfirmation()
                } else if (isScreenOn && isProximityNear) {
                    // Screen on but sensor still near — could be a brief screen wake
                    // or the phone is face-down. Stay in pocket state but don't
                    // start any confirmation yet.
                    Log.d(TAG, "Screen on but proximity still near — staying in pocket state")
                }
            }

            PocketState.POSSIBLY_OUT_OF_POCKET -> {
                if (!outConditionsMet) {
                    // Conditions broke — back to pocket
                    cancelOutOfPocketConfirmation()
                    transitionTo(PocketState.IN_POCKET)
                }
                // If conditions still met, let the confirmation timer complete
            }
        }
    }

    private fun startPocketConfirmation() {
        cancelPocketConfirmation()
        val delayMs = settings.confirmationDurationSeconds * 1000L

        pocketConfirmationRunnable = Runnable {
            if (currentState == PocketState.POSSIBLY_IN_POCKET) {
                cancelNearClearDebounce()
                Log.i(TAG, "Pocket detection confirmed after ${settings.confirmationDurationSeconds}s")
                transitionTo(PocketState.IN_POCKET)

                // Activate DND
                val activated = dndController.activateDnd()
                if (activated) {
                    Log.i(TAG, "DND activated due to pocket detection")
                } else {
                    Log.w(TAG, "Failed to activate DND")
                }
                listener?.onDndChanged(dndController.isDndActive)
            }
        }

        scheduler.postDelayed(delayMs, pocketConfirmationRunnable!!)
        Log.d(TAG, "Pocket confirmation started, will confirm in ${delayMs}ms")
    }

    private fun startNearClearDebounce() {
        if (nearClearDebounceRunnable != null) return
        nearClearDebounceRunnable = Runnable {
            nearClearDebounceRunnable = null
            if (currentState == PocketState.POSSIBLY_IN_POCKET && !isProximityNear) {
                Log.d(TAG, "Proximity stayed FAR for ${nearClearDebounceMs}ms — cancelling pocket confirmation")
                cancelPocketConfirmation()
                transitionTo(if (isScreenOn) PocketState.DEVICE_IN_USE else PocketState.IDLE)
            }
        }
        scheduler.postDelayed(nearClearDebounceMs, nearClearDebounceRunnable!!)
        Log.d(TAG, "Proximity flickered FAR — debouncing for ${nearClearDebounceMs}ms")
    }

    private fun cancelNearClearDebounce() {
        nearClearDebounceRunnable?.let {
            scheduler.removeCallbacks(it)
            nearClearDebounceRunnable = null
        }
    }

    private fun cancelPocketConfirmation() {
        pocketConfirmationRunnable?.let {
            scheduler.removeCallbacks(it)
            pocketConfirmationRunnable = null
            Log.d(TAG, "Pocket confirmation cancelled")
        }
    }

    private fun startOutOfPocketConfirmation() {
        cancelOutOfPocketConfirmation()

        outOfPocketConfirmationRunnable = Runnable {
            if (currentState == PocketState.POSSIBLY_OUT_OF_POCKET) {
                Log.i(TAG, "Out-of-pocket confirmed")
                transitionTo(PocketState.DEVICE_IN_USE)

                // Deactivate DND (only if app activated it)
                val deactivated = dndController.deactivateDnd()
                if (deactivated) {
                    Log.i(TAG, "DND deactivated — device out of pocket")
                }
                listener?.onDndChanged(dndController.isDndActive)
            }
        }

        scheduler.postDelayed(outOfPocketConfirmationMs, outOfPocketConfirmationRunnable!!)
        Log.d(TAG, "Out-of-pocket confirmation started, will confirm in ${outOfPocketConfirmationMs}ms")
    }

    private fun cancelOutOfPocketConfirmation() {
        outOfPocketConfirmationRunnable?.let {
            scheduler.removeCallbacks(it)
            outOfPocketConfirmationRunnable = null
            Log.d(TAG, "Out-of-pocket cancelled")
        }
    }

    private fun transitionTo(newState: PocketState) {
        if (currentState != newState) {
            Log.i(TAG, "State transition: $currentState → $newState")
            currentState = newState
            listener?.onPocketStateChanged(newState)
        }
    }

    /**
     * Resets all state. Call when automation is disabled.
     */
    fun reset() {
        cancelNearClearDebounce()
        cancelPocketConfirmation()
        cancelOutOfPocketConfirmation()
        currentState = PocketState.IDLE
        isProximityNear = false
        listener?.onPocketStateChanged(PocketState.IDLE)
        Log.d(TAG, "Detection manager reset")
    }

    /**
     * Clean shutdown — deactivates DND if the app activated it.
     */
    fun shutdown() {
        cancelNearClearDebounce()
        cancelPocketConfirmation()
        cancelOutOfPocketConfirmation()

        if (currentState == PocketState.IN_POCKET) {
            dndController.deactivateDnd()
        }

        currentState = PocketState.IDLE
        listener = null
        Log.d(TAG, "Detection manager shut down")
    }

    interface PocketStateListener {
        fun onPocketStateChanged(state: PocketState)
        fun onDndChanged(isDndActive: Boolean)
    }

    companion object {
        private const val TAG = "PocketDetectionManager"
    }
}
