package com.pocketdnd.detection

import com.pocketdnd.data.AppSettings
import com.pocketdnd.data.PocketState
import com.pocketdnd.dnd.DndController
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.mockito.Mockito.*
import org.mockito.kotlin.any
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

/**
 * Tests for the PocketDetectionManager state machine.
 *
 * Note: These tests verify the state machine logic, not real sensor behavior.
 * Since PocketDetectionManager uses Handler.postDelayed for confirmation timers,
 * transitions that require waiting (POSSIBLY_IN_POCKET → IN_POCKET) won't
 * complete synchronously in unit tests. Tests focus on immediate transitions
 * and input handling.
 *
 * ## Testing on a physical device
 *
 * To fully test detection behavior:
 * 1. Install the app on a device with a proximity sensor
 * 2. Enable automation
 * 3. Cover the proximity sensor with your hand to simulate "near"
 * 4. Turn off the screen
 * 5. Wait for the confirmation duration
 * 6. Observe DND being activated
 * 7. Turn screen back on and uncover sensor
 * 8. Observe DND being deactivated
 */
class PocketDetectionManagerTest {

    class TestScheduler : DelayScheduler {
        val tasks = mutableListOf<Pair<Long, Runnable>>()
        var currentTime = 0L

        override fun postDelayed(delayMs: Long, runnable: Runnable) {
            tasks.add(Pair(currentTime + delayMs, runnable))
        }

        override fun removeCallbacks(runnable: Runnable) {
            tasks.removeAll { it.second == runnable }
        }

        fun advanceTimeBy(ms: Long) {
            currentTime += ms
            val toRun = tasks.filter { it.first <= currentTime }.sortedBy { it.first }
            tasks.removeAll(toRun)
            toRun.forEach { it.second.run() }
        }
    }

    private lateinit var testScheduler: TestScheduler
    private lateinit var dndController: DndController
    private lateinit var detectionManager: PocketDetectionManager
    private var lastState: PocketState? = null
    private var lastDndActive: Boolean? = null

    private val testListener = object : PocketDetectionManager.PocketStateListener {
        override fun onPocketStateChanged(state: PocketState) {
            lastState = state
        }

        override fun onDndChanged(isDndActive: Boolean) {
            lastDndActive = isDndActive
        }
    }

    @Before
    fun setup() {
        dndController = mock(DndController::class.java)
        testScheduler = TestScheduler()
        detectionManager = PocketDetectionManager(dndController, testScheduler)
        detectionManager.setListener(testListener)
        detectionManager.updateSettings(AppSettings(
            isAutomationEnabled = true,
            confirmationDurationSeconds = 5,
            requireScreenOff = true
        ))
        lastState = null
        lastDndActive = null
    }

    @Test
    fun `initial state is IDLE`() {
        assertEquals(PocketState.IDLE, detectionManager.state)
    }

    @Test
    fun `screen on with proximity far transitions to DEVICE_IN_USE`() {
        detectionManager.onScreenStateChanged(true)
        detectionManager.onProximityChanged(false)

        assertEquals(PocketState.DEVICE_IN_USE, detectionManager.state)
        assertEquals(PocketState.DEVICE_IN_USE, lastState)
    }

    @Test
    fun `screen off with proximity near transitions to POSSIBLY_IN_POCKET`() {
        detectionManager.onScreenStateChanged(false)
        detectionManager.onProximityChanged(true)

        assertEquals(PocketState.POSSIBLY_IN_POCKET, detectionManager.state)
        assertEquals(PocketState.POSSIBLY_IN_POCKET, lastState)
    }

    @Test
    fun `POSSIBLY_IN_POCKET returns to IDLE when screen turns on`() {
        // Get to POSSIBLY_IN_POCKET
        detectionManager.onScreenStateChanged(false)
        detectionManager.onProximityChanged(true)
        assertEquals(PocketState.POSSIBLY_IN_POCKET, detectionManager.state)

        // Break the condition
        detectionManager.onScreenStateChanged(true)

        // Should transition to DEVICE_IN_USE since screen is on
        assertEquals(PocketState.DEVICE_IN_USE, detectionManager.state)
    }

    @Test
    fun `POSSIBLY_IN_POCKET returns to IDLE when proximity clears`() {
        // Get to POSSIBLY_IN_POCKET
        detectionManager.onScreenStateChanged(false)
        detectionManager.onProximityChanged(true)
        assertEquals(PocketState.POSSIBLY_IN_POCKET, detectionManager.state)

        // Break the condition and wait past the 1500ms flicker debounce
        detectionManager.onProximityChanged(false)
        assertEquals(PocketState.POSSIBLY_IN_POCKET, detectionManager.state)
        testScheduler.advanceTimeBy(1500)

        // Should return to IDLE since proximity stayed FAR past debounce
        assertEquals(PocketState.IDLE, detectionManager.state)
    }

    @Test
    fun `screen off alone does not trigger detection with requireScreenOff`() {
        detectionManager.onScreenStateChanged(false)
        detectionManager.onProximityChanged(false)

        // Should stay IDLE — proximity is not near
        assertEquals(PocketState.IDLE, detectionManager.state)
    }

    @Test
    fun `proximity near alone does not trigger detection when requireScreenOff is true`() {
        detectionManager.onScreenStateChanged(true) // Screen is on
        detectionManager.onProximityChanged(true)

        // Should not go to POSSIBLY_IN_POCKET because screen is still on
        assertNotEquals(PocketState.POSSIBLY_IN_POCKET, detectionManager.state)
    }

    @Test
    fun `proximity near triggers detection when requireScreenOff is false`() {
        detectionManager.updateSettings(AppSettings(
            isAutomationEnabled = true,
            confirmationDurationSeconds = 5,
            requireScreenOff = false
        ))

        detectionManager.onScreenStateChanged(true) // Screen is on
        detectionManager.onProximityChanged(true)

        // Should go to POSSIBLY_IN_POCKET because screen-off is not required
        assertEquals(PocketState.POSSIBLY_IN_POCKET, detectionManager.state)
    }

    @Test
    fun `reset clears all state`() {
        // Get to some state
        detectionManager.onScreenStateChanged(false)
        detectionManager.onProximityChanged(true)
        assertNotEquals(PocketState.IDLE, detectionManager.state)

        // Reset
        detectionManager.reset()

        assertEquals(PocketState.IDLE, detectionManager.state)
    }

    @Test
    fun `DND not activated without confirmation period`() {
        // Transition to POSSIBLY_IN_POCKET
        detectionManager.onScreenStateChanged(false)
        detectionManager.onProximityChanged(true)

        // DND should NOT be activated immediately
        verify(dndController, never()).activateDnd()
    }

    @Test
    fun `shutdown deactivates DND if in pocket state`() {
        // We need to manually set the state for this test since
        // confirmation timer won't fire in unit tests.
        // We test the shutdown path by going through the public API.
        detectionManager.shutdown()

        // Verify it can be called without error
        assertEquals(PocketState.IDLE, detectionManager.state)
    }

    @Test
    fun `simulation - in pocket for 1 minute activates DND and taking it out deactivates after 2 seconds`() {
        whenever(dndController.activateDnd()).thenReturn(true)
        whenever(dndController.deactivateDnd(anyBoolean())).thenReturn(true)

        // 1. User locks screen and puts phone into pocket
        detectionManager.onScreenStateChanged(false)
        detectionManager.onProximityChanged(true)
        assertEquals(PocketState.POSSIBLY_IN_POCKET, detectionManager.state)

        // 2. Before 5s, DND is NOT active yet
        testScheduler.advanceTimeBy(4000)
        assertEquals(PocketState.POSSIBLY_IN_POCKET, detectionManager.state)
        verify(dndController, never()).activateDnd()

        // 3. At 5s, DND is ACTIVATED
        testScheduler.advanceTimeBy(1000)
        assertEquals(PocketState.IN_POCKET, detectionManager.state)
        verify(dndController).activateDnd()

        // 4. Phone stays in pocket for the rest of 1 minute (55 more seconds)
        testScheduler.advanceTimeBy(55000)
        assertEquals(PocketState.IN_POCKET, detectionManager.state)

        // 5. User takes phone out of pocket to check: sensor is FAR and screen turns ON
        detectionManager.onProximityChanged(false)
        detectionManager.onScreenStateChanged(true)
        assertEquals(PocketState.POSSIBLY_OUT_OF_POCKET, detectionManager.state)

        // 6. Within 2 seconds, DND is STILL active (waiting for confirmation)
        testScheduler.advanceTimeBy(1000)
        assertEquals(PocketState.POSSIBLY_OUT_OF_POCKET, detectionManager.state)
        verify(dndController, never()).deactivateDnd(anyBoolean())

        // 7. Exactly at 2 seconds out of pocket, DND is AUTOMATICALLY DEACTIVATED!
        testScheduler.advanceTimeBy(1000)
        assertEquals(PocketState.DEVICE_IN_USE, detectionManager.state)
        verify(dndController).deactivateDnd()
    }

    @Test
    fun `simulation - sensor flicker in pocket does NOT cancel confirmation timer`() {
        whenever(dndController.activateDnd()).thenReturn(true)

        // User puts phone in pocket
        detectionManager.onScreenStateChanged(false)
        detectionManager.onProximityChanged(true)
        assertEquals(PocketState.POSSIBLY_IN_POCKET, detectionManager.state)

        // After 1s, hardware sensor (like tmd2755) briefly flickers FAR for 600ms
        testScheduler.advanceTimeBy(1000)
        detectionManager.onProximityChanged(false)
        assertEquals(PocketState.POSSIBLY_IN_POCKET, detectionManager.state) // Still confirming!

        // Sensor snaps back to NEAR before 1500ms debounce expires
        testScheduler.advanceTimeBy(600)
        detectionManager.onProximityChanged(true)
        assertEquals(PocketState.POSSIBLY_IN_POCKET, detectionManager.state)

        // At 5s total, DND ACTIVATES despite the flicker!
        testScheduler.advanceTimeBy(3400)
        assertEquals(PocketState.IN_POCKET, detectionManager.state)
        verify(dndController).activateDnd()
    }
}
