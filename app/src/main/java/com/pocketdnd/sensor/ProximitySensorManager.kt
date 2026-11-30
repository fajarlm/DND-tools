package com.pocketdnd.sensor

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.util.Log

/**
 * Manages the proximity sensor lifecycle and provides readings.
 *
 * Important notes about proximity sensors:
 * - Most devices report binary values: 0 (near) or maxRange (far)
 * - Some devices report continuous distance in cm
 * - Sensor may not deliver callbacks when CPU is in deep sleep
 * - We use SENSOR_DELAY_NORMAL to conserve battery
 */
class ProximitySensorManager(context: Context) {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    // Prefer wake-up sensor so sensor events are reported even when screen is OFF
    private val proximitySensor: Sensor? =
        sensorManager.getDefaultSensor(Sensor.TYPE_PROXIMITY, true)
            ?: sensorManager.getDefaultSensor(Sensor.TYPE_PROXIMITY)

    val isAvailable: Boolean get() = proximitySensor != null
    val maxRange: Float get() = proximitySensor?.maximumRange ?: 0f

    private var listener: ProximityListener? = null
    private var isRegistered = false

    private val sensorEventListener = object : SensorEventListener {
        override fun onSensorChanged(event: SensorEvent?) {
            event ?: return
            if (event.sensor.type == Sensor.TYPE_PROXIMITY) {
                val distance = event.values[0]
                val maxRange = event.sensor.maximumRange.takeIf { it > 0 } ?: (proximitySensor?.maximumRange ?: 5f)
                val isNear = distance < maxRange || distance == 0f
                Log.d(TAG, "Proximity sensor: value=$distance, maxRange=$maxRange, isNear=$isNear")
                listener?.onProximityChanged(distance, isNear)
            }
        }

        override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
            Log.d(TAG, "Proximity sensor accuracy changed: $accuracy")
        }
    }

    /**
     * Starts listening to proximity sensor events.
     * Uses SENSOR_DELAY_NORMAL (~200ms) to balance responsiveness and battery usage.
     *
     * Note: When the screen is off and CPU enters deep sleep, sensor callbacks
     * may stop or be severely delayed. A partial wake lock is needed to ensure
     * continuous readings. This is handled by [PocketMonitoringService].
     */
    fun startListening(listener: ProximityListener): Boolean {
        if (!isAvailable) {
            Log.w(TAG, "Proximity sensor not available on this device")
            return false
        }

        this.listener = listener

        if (!isRegistered) {
            val registered = sensorManager.registerListener(
                sensorEventListener,
                proximitySensor,
                SensorManager.SENSOR_DELAY_NORMAL
            )
            isRegistered = registered

            if (!registered) {
                Log.e(TAG, "Failed to register proximity sensor listener")
            }
            return registered
        }
        return true
    }

    /**
     * Stops listening to proximity sensor events.
     * Always call this when monitoring stops to free resources.
     */
    fun stopListening() {
        if (isRegistered) {
            sensorManager.unregisterListener(sensorEventListener)
            isRegistered = false
            Log.d(TAG, "Proximity sensor listener unregistered")
        }
        listener = null
    }

    /**
     * Gets a single reading for sensor testing purposes.
     * Registers temporarily and unregisters after the first callback.
     */
    fun testSensor(callback: (Float, Boolean) -> Unit): Boolean {
        if (!isAvailable) return false

        val testListener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                event ?: return
                if (event.sensor.type == Sensor.TYPE_PROXIMITY) {
                    val distance = event.values[0]
                    val isNear = distance < (proximitySensor?.maximumRange ?: 5f)
                    callback(distance, isNear)
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }

        return sensorManager.registerListener(
            testListener,
            proximitySensor,
            SensorManager.SENSOR_DELAY_NORMAL
        )
    }

    interface ProximityListener {
        fun onProximityChanged(distance: Float, isNear: Boolean)
    }

    companion object {
        private const val TAG = "ProximitySensorManager"
    }
}
