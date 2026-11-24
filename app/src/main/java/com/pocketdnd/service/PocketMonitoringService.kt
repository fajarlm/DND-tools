package com.pocketdnd.service

import android.app.Notification
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import android.util.Log
import androidx.core.app.NotificationCompat
import com.pocketdnd.MainActivity
import com.pocketdnd.PocketDndApplication
import com.pocketdnd.R
import com.pocketdnd.data.AppSettings
import com.pocketdnd.data.PocketState
import com.pocketdnd.data.SettingsRepository
import com.pocketdnd.detection.PocketDetectionManager
import com.pocketdnd.dnd.DndController
import com.pocketdnd.receiver.ScreenStateReceiver
import com.pocketdnd.sensor.ProximitySensorManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

/**
 * Foreground service that performs continuous pocket detection monitoring.
 *
 * ## Why a foreground service?
 *
 * Android restricts background execution severely. To continuously read
 * the proximity sensor (especially when the screen is off), we need:
 * 1. A foreground service to prevent the process from being killed
 * 2. A partial wake lock to keep the CPU active for sensor callbacks
 *
 * ## Battery considerations
 *
 * - The proximity sensor is very low power (it uses IR, not the main CPU)
 * - PARTIAL_WAKE_LOCK prevents deep sleep but allows screen to stay off
 * - We use SENSOR_DELAY_NORMAL (~200ms) to minimize CPU wakeups
 * - The wake lock is only held while automation is active
 *
 * ## Android 14+ foreground service type
 *
 * We use `specialUse` because sensor monitoring doesn't fit standard
 * foreground service types (camera, location, etc.). The `specialUse`
 * type requires a description of why the foreground service is needed,
 * provided in the manifest via PROPERTY_SPECIAL_USE_FGS_SUBTYPE.
 */
class PocketMonitoringService : Service(),
    ProximitySensorManager.ProximityListener,
    ScreenStateReceiver.ScreenStateListener,
    PocketDetectionManager.PocketStateListener {

    private lateinit var proximitySensorManager: ProximitySensorManager
    private lateinit var dndController: DndController
    private lateinit var detectionManager: PocketDetectionManager
    private lateinit var settingsRepository: SettingsRepository
    private lateinit var screenStateReceiver: ScreenStateReceiver

    private var wakeLock: PowerManager.WakeLock? = null
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    private var currentSettings = AppSettings()

    override fun onCreate() {
        super.onCreate()
        Log.i(TAG, "Service created")

        proximitySensorManager = ProximitySensorManager(this)
        dndController = DndController(this)
        detectionManager = PocketDetectionManager(dndController)
        settingsRepository = SettingsRepository(this)
        screenStateReceiver = ScreenStateReceiver()

        detectionManager.setListener(this)
        screenStateReceiver.listener = this

        // Observe settings changes
        serviceScope.launch {
            settingsRepository.settingsFlow.collectLatest { settings ->
                currentSettings = settings
                detectionManager.updateSettings(settings)

                if (!settings.isAutomationEnabled) {
                    Log.i(TAG, "Automation disabled via settings, stopping service")
                    stopSelf()
                }
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                Log.i(TAG, "Stop action received")
                serviceScope.launch {
                    settingsRepository.setAutomationEnabled(false)
                }
                stopMonitoring()
                stopSelf()
                return START_NOT_STICKY
            }
        }

        Log.i(TAG, "Service starting")
        startForegroundWithNotification()
        startMonitoring()

        // START_STICKY: system will restart the service if killed
        return START_STICKY
    }

    private fun startForegroundWithNotification() {
        val notification = createNotification(getString(R.string.notification_text_monitoring))

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            // Android 14+ requires specifying foreground service type
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun createNotification(text: String): Notification {
        // Intent to open the app
        val contentIntent = PendingIntent.getActivity(
            this, 0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Intent to stop the service
        val stopIntent = PendingIntent.getService(
            this, 1,
            Intent(this, PocketMonitoringService::class.java).apply {
                action = ACTION_STOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, PocketDndApplication.MONITORING_CHANNEL_ID)
            .setContentTitle(getString(R.string.notification_title))
            .setContentText(text)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentIntent(contentIntent)
            .addAction(0, getString(R.string.notification_action_stop), stopIntent)
            .setOngoing(true)
            .setSilent(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .build()
    }

    private fun updateNotification(text: String) {
        val notification = createNotification(text)
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE)
            as android.app.NotificationManager
        notificationManager.notify(NOTIFICATION_ID, notification)
    }

    private fun startMonitoring() {
        // Acquire partial wake lock to keep CPU active for sensor callbacks
        acquireWakeLock()

        // Register screen state receiver
        registerReceiver(screenStateReceiver, ScreenStateReceiver.createIntentFilter())

        // Determine initial screen state
        val powerManager = getSystemService(Context.POWER_SERVICE) as PowerManager
        val isScreenOn = powerManager.isInteractive
        detectionManager.onScreenStateChanged(isScreenOn)

        // Start proximity sensor
        val sensorStarted = proximitySensorManager.startListening(this)
        if (!sensorStarted) {
            Log.w(TAG, "Failed to start proximity sensor")
        }

        // Broadcast that service is running
        isRunning = true
        serviceStatusListeners.forEach { it.onServiceStatusChanged(true) }

        Log.i(TAG, "Monitoring started (screen=$isScreenOn, sensorAvailable=${proximitySensorManager.isAvailable})")
    }

    private fun stopMonitoring() {
        proximitySensorManager.stopListening()
        detectionManager.shutdown()

        try {
            unregisterReceiver(screenStateReceiver)
        } catch (e: IllegalArgumentException) {
            // Receiver not registered
        }

        releaseWakeLock()

        isRunning = false
        serviceStatusListeners.forEach { it.onServiceStatusChanged(false) }

        Log.i(TAG, "Monitoring stopped")
    }

    private fun acquireWakeLock() {
        if (wakeLock == null) {
            val powerManager = getSystemService(Context.POWER_SERVICE) as PowerManager
            wakeLock = powerManager.newWakeLock(
                PowerManager.PARTIAL_WAKE_LOCK,
                "PocketDND::SensorMonitoring"
            ).apply {
                // Acquire with timeout as safety net (8 hours max)
                // Service restart will re-acquire if needed
                acquire(8 * 60 * 60 * 1000L)
            }
            Log.d(TAG, "Wake lock acquired")
        }
    }

    private fun releaseWakeLock() {
        wakeLock?.let {
            if (it.isHeld) {
                it.release()
                Log.d(TAG, "Wake lock released")
            }
        }
        wakeLock = null
    }

    // ProximitySensorManager.ProximityListener
    override fun onProximityChanged(distance: Float, isNear: Boolean) {
        detectionManager.onProximityChanged(isNear)
        // Broadcast proximity change to UI
        serviceStatusListeners.forEach { it.onProximityChanged(distance, isNear) }
    }

    // ScreenStateReceiver.ScreenStateListener
    override fun onScreenStateChanged(isScreenOn: Boolean) {
        detectionManager.onScreenStateChanged(isScreenOn)
        serviceStatusListeners.forEach { it.onScreenStateChanged(isScreenOn) }
    }

    // PocketDetectionManager.PocketStateListener
    override fun onPocketStateChanged(state: PocketState) {
        Log.i(TAG, "Pocket state changed: $state")
        serviceStatusListeners.forEach { it.onPocketStateChanged(state) }

        // Update notification text
        val notificationText = when (state) {
            PocketState.IN_POCKET -> getString(R.string.notification_text_pocket_detected)
            else -> getString(R.string.notification_text_monitoring)
        }
        updateNotification(notificationText)
    }

    override fun onDndChanged(isDndActive: Boolean) {
        serviceStatusListeners.forEach { it.onDndChanged(isDndActive) }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        stopMonitoring()
        serviceScope.cancel()
        Log.i(TAG, "Service destroyed")
        super.onDestroy()
    }

    /**
     * Listener for UI to observe service state changes.
     */
    interface ServiceStatusListener {
        fun onServiceStatusChanged(isRunning: Boolean)
        fun onProximityChanged(distance: Float, isNear: Boolean)
        fun onScreenStateChanged(isScreenOn: Boolean)
        fun onPocketStateChanged(state: PocketState)
        fun onDndChanged(isDndActive: Boolean)
    }

    companion object {
        private const val TAG = "PocketMonitoringService"
        private const val NOTIFICATION_ID = 1001
        const val ACTION_STOP = "com.pocketdnd.action.STOP"

        @Volatile
        var isRunning = false
            private set

        // Simple listener registry for UI communication
        private val serviceStatusListeners = mutableSetOf<ServiceStatusListener>()

        fun addListener(listener: ServiceStatusListener) {
            serviceStatusListeners.add(listener)
        }

        fun removeListener(listener: ServiceStatusListener) {
            serviceStatusListeners.remove(listener)
        }

        fun start(context: Context) {
            val intent = Intent(context, PocketMonitoringService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stop(context: Context) {
            val intent = Intent(context, PocketMonitoringService::class.java).apply {
                action = ACTION_STOP
            }
            context.startService(intent)
        }
    }
}
