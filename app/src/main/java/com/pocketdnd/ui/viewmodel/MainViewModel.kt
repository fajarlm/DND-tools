package com.pocketdnd.ui.viewmodel

import android.app.Application
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.PowerManager
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.pocketdnd.data.AppSettings
import com.pocketdnd.data.MonitoringState
import com.pocketdnd.data.PocketState
import com.pocketdnd.data.SettingsRepository
import com.pocketdnd.dnd.DndController
import com.pocketdnd.sensor.ProximitySensorManager
import com.pocketdnd.service.PocketMonitoringService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val context: Context get() = getApplication()
    val settingsRepository = SettingsRepository(context)
    val dndController = DndController(context)
    val proximitySensorManager = ProximitySensorManager(context)

    private val _monitoringState = MutableStateFlow(MonitoringState())
    val monitoringState: StateFlow<MonitoringState> = _monitoringState.asStateFlow()

    private val _settings = MutableStateFlow(AppSettings())
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    // Sensor test state
    private val _sensorTestValue = MutableStateFlow<Float?>(null)
    val sensorTestValue: StateFlow<Float?> = _sensorTestValue.asStateFlow()

    private val _sensorTestNear = MutableStateFlow(false)
    val sensorTestNear: StateFlow<Boolean> = _sensorTestNear.asStateFlow()

    private val _isSensorTesting = MutableStateFlow(false)
    val isSensorTesting: StateFlow<Boolean> = _isSensorTesting.asStateFlow()

    // Service listener for live updates
    private val serviceListener = object : PocketMonitoringService.ServiceStatusListener {
        override fun onServiceStatusChanged(isRunning: Boolean) {
            _monitoringState.update { it.copy(isServiceRunning = isRunning) }
        }

        override fun onProximityChanged(distance: Float, isNear: Boolean) {
            _monitoringState.update {
                it.copy(
                    isProximityNear = isNear,
                    proximityValue = distance
                )
            }
            if (_isSensorTesting.value) {
                _sensorTestValue.value = distance
                _sensorTestNear.value = isNear
            }
        }

        override fun onScreenStateChanged(isScreenOn: Boolean) {
            _monitoringState.update { it.copy(isScreenOn = isScreenOn) }
        }

        override fun onPocketStateChanged(state: PocketState) {
            _monitoringState.update { it.copy(pocketState = state) }
        }

        override fun onDndChanged(isDndActive: Boolean) {
            _monitoringState.update { it.copy(isDndActive = isDndActive) }
        }
    }

    init {
        PocketMonitoringService.addListener(serviceListener)

        // Observe settings
        viewModelScope.launch {
            settingsRepository.settingsFlow.collectLatest { settings ->
                _settings.value = settings
                _monitoringState.update {
                    it.copy(isAutomationEnabled = settings.isAutomationEnabled)
                }
            }
        }
    }

    /**
     * Refreshes all status checks. Call when the app resumes.
     */
    fun refreshStatus() {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE)
            as NotificationManager

        val powerManager = context.getSystemService(Context.POWER_SERVICE) as PowerManager

        val notificationPermissionGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }

        _monitoringState.update { current ->
            current.copy(
                isDndAccessGranted = notificationManager.isNotificationPolicyAccessGranted,
                isProximitySensorAvailable = proximitySensorManager.isAvailable,
                proximityMaxRange = proximitySensorManager.maxRange,
                isScreenOn = powerManager.isInteractive,
                isDndActive = dndController.isDndActive,
                isServiceRunning = PocketMonitoringService.isRunning,
                isNotificationPermissionGranted = notificationPermissionGranted
            )
        }
    }

    /**
     * Toggles automation on/off.
     */
    fun toggleAutomation(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setAutomationEnabled(enabled)

            if (enabled) {
                // Check prerequisites
                if (!dndController.isDndAccessGranted) {
                    // Can't enable without DND access
                    settingsRepository.setAutomationEnabled(false)
                    return@launch
                }

                PocketMonitoringService.start(context)
            } else {
                // When disabling, restore DND if app changed it
                dndController.deactivateDnd(force = false)
                dndController.resetTracking()
                PocketMonitoringService.stop(context)
            }

            refreshStatus()
        }
    }

    fun updateConfirmationDuration(seconds: Int) {
        viewModelScope.launch {
            settingsRepository.setConfirmationDuration(seconds)
        }
    }

    fun updateRequireScreenOff(required: Boolean) {
        viewModelScope.launch {
            settingsRepository.setRequireScreenOff(required)
        }
    }

    fun updateShowServiceNotification(show: Boolean) {
        viewModelScope.launch {
            settingsRepository.setShowServiceNotification(show)
        }
    }

    /**
     * Starts a continuous sensor test that updates values as sensor changes.
     */
    fun startSensorTest() {
        _isSensorTesting.value = true
        _sensorTestValue.value = null

        // Reuse the running foreground service stream to avoid registering a duplicate listener
        if (PocketMonitoringService.isRunning) {
            val current = _monitoringState.value
            if (current.proximityMaxRange > 0f) {
                _sensorTestValue.value = current.proximityValue
                _sensorTestNear.value = current.isProximityNear
            }
            return
        }

        proximitySensorManager.startListening(object : ProximitySensorManager.ProximityListener {
            override fun onProximityChanged(distance: Float, isNear: Boolean) {
                _sensorTestValue.value = distance
                _sensorTestNear.value = isNear
            }
        })
    }

    /**
     * Stops the sensor test.
     */
    fun stopSensorTest() {
        // Only stop if the service isn't also using the sensor
        if (!PocketMonitoringService.isRunning) {
            proximitySensorManager.stopListening()
        }
        _isSensorTesting.value = false
    }

    override fun onCleared() {
        PocketMonitoringService.removeListener(serviceListener)
        if (_isSensorTesting.value) {
            proximitySensorManager.stopListening()
        }
        super.onCleared()
    }
}
