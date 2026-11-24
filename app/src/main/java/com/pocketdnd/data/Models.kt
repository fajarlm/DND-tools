package com.pocketdnd.data

/**
 * Represents the current pocket detection state.
 */
enum class PocketState {
    /** Not monitoring or conditions are insufficient */
    IDLE,
    /** Screen off + proximity near detected, waiting for confirmation */
    POSSIBLY_IN_POCKET,
    /** Confirmed in pocket — DND has been activated by the app */
    IN_POCKET,
    /** Conditions no longer met, waiting for confirmation before deactivating DND */
    POSSIBLY_OUT_OF_POCKET,
    /** Device is being actively used */
    DEVICE_IN_USE
}

/**
 * Represents the DND state as tracked by the app.
 */
data class DndState(
    /** Whether DND is currently active on the device */
    val isDndActive: Boolean = false,
    /** Whether the app was the one that activated the current DND state */
    val activatedByApp: Boolean = false,
    /** The DND filter policy before app made changes (for restoration) */
    val previousInterruptionFilter: Int = 0
)

/**
 * Holds all live status information displayed on the main screen.
 */
data class MonitoringState(
    val isAutomationEnabled: Boolean = false,
    val isDndAccessGranted: Boolean = false,
    val isProximitySensorAvailable: Boolean = false,
    val isScreenOn: Boolean = true,
    val isProximityNear: Boolean = false,
    val proximityValue: Float = 0f,
    val proximityMaxRange: Float = 0f,
    val pocketState: PocketState = PocketState.IDLE,
    val isDndActive: Boolean = false,
    val isServiceRunning: Boolean = false,
    val isNotificationPermissionGranted: Boolean = true
)

/**
 * User-configurable settings persisted with DataStore.
 */
data class AppSettings(
    /** Whether automatic DND is enabled */
    val isAutomationEnabled: Boolean = false,
    /** Duration in seconds before confirming pocket detection */
    val confirmationDurationSeconds: Int = 5,
    /** Whether screen-off is required for pocket detection */
    val requireScreenOff: Boolean = true,
    /** Whether to show the persistent monitoring notification */
    val showServiceNotification: Boolean = true
)
