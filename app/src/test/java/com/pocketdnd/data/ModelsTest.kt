package com.pocketdnd.data

import org.junit.Assert.*
import org.junit.Test

/**
 * Tests for data models and their default values.
 */
class ModelsTest {

    @Test
    fun `PocketState has correct number of states`() {
        assertEquals(5, PocketState.values().size)
    }

    @Test
    fun `PocketState contains expected values`() {
        val states = PocketState.values().map { it.name }
        assertTrue(states.contains("IDLE"))
        assertTrue(states.contains("POSSIBLY_IN_POCKET"))
        assertTrue(states.contains("IN_POCKET"))
        assertTrue(states.contains("POSSIBLY_OUT_OF_POCKET"))
        assertTrue(states.contains("DEVICE_IN_USE"))
    }

    @Test
    fun `DndState default values are correct`() {
        val state = DndState()
        assertFalse(state.isDndActive)
        assertFalse(state.activatedByApp)
        assertEquals(0, state.previousInterruptionFilter)
    }

    @Test
    fun `MonitoringState default values are correct`() {
        val state = MonitoringState()
        assertFalse(state.isAutomationEnabled)
        assertFalse(state.isDndAccessGranted)
        assertFalse(state.isProximitySensorAvailable)
        assertTrue(state.isScreenOn)
        assertFalse(state.isProximityNear)
        assertEquals(0f, state.proximityValue, 0.001f)
        assertEquals(PocketState.IDLE, state.pocketState)
        assertFalse(state.isDndActive)
        assertFalse(state.isServiceRunning)
    }

    @Test
    fun `AppSettings default values are correct`() {
        val settings = AppSettings()
        assertFalse(settings.isAutomationEnabled)
        assertEquals(5, settings.confirmationDurationSeconds)
        assertTrue(settings.requireScreenOff)
        assertTrue(settings.showServiceNotification)
    }

    @Test
    fun `AppSettings can be created with custom values`() {
        val settings = AppSettings(
            isAutomationEnabled = true,
            confirmationDurationSeconds = 10,
            requireScreenOff = false,
            showServiceNotification = false
        )
        assertTrue(settings.isAutomationEnabled)
        assertEquals(10, settings.confirmationDurationSeconds)
        assertFalse(settings.requireScreenOff)
        assertFalse(settings.showServiceNotification)
    }

    @Test
    fun `MonitoringState copy works correctly`() {
        val original = MonitoringState()
        val modified = original.copy(
            isAutomationEnabled = true,
            isDndActive = true,
            pocketState = PocketState.IN_POCKET
        )

        assertFalse(original.isAutomationEnabled)
        assertTrue(modified.isAutomationEnabled)
        assertTrue(modified.isDndActive)
        assertEquals(PocketState.IN_POCKET, modified.pocketState)
        // Unmodified fields should remain the same
        assertEquals(original.isProximitySensorAvailable, modified.isProximitySensorAvailable)
    }
}
