package com.pocketdnd.dnd

import android.app.NotificationManager
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

/**
 * Tests for the DndTracker internal state tracking.
 *
 * DndController itself requires Android context and NotificationManager,
 * so we test the tracker logic separately.
 *
 * ## Integration testing on a physical device
 *
 * To test DndController fully:
 * 1. Install PocketDND on a device
 * 2. Grant DND access through Settings > Apps > Special access > Do Not Disturb access
 * 3. Verify DND toggles correctly when pocket detection triggers
 * 4. Test manual DND toggle while automation is running
 * 5. Verify the app doesn't override manual DND changes
 * 6. Disable automation and verify DND is restored if app was the one that changed it
 */
class DndTrackerTest {

    private lateinit var tracker: DndTracker

    @Before
    fun setup() {
        tracker = DndTracker()
    }

    @Test
    fun `initial state is not activated by app`() {
        assertFalse(tracker.wasActivatedByApp())
    }

    @Test
    fun `default previous filter is INTERRUPTION_FILTER_ALL`() {
        assertEquals(NotificationManager.INTERRUPTION_FILTER_ALL, tracker.getPreviousFilter())
    }

    @Test
    fun `markActivatedByApp sets flag correctly`() {
        tracker.markActivatedByApp()
        assertTrue(tracker.wasActivatedByApp())
    }

    @Test
    fun `saveStateBeforeChange preserves filter`() {
        tracker.saveStateBeforeChange(NotificationManager.INTERRUPTION_FILTER_PRIORITY)
        assertEquals(NotificationManager.INTERRUPTION_FILTER_PRIORITY, tracker.getPreviousFilter())
    }

    @Test
    fun `reset clears all state`() {
        tracker.saveStateBeforeChange(NotificationManager.INTERRUPTION_FILTER_PRIORITY)
        tracker.markActivatedByApp()

        assertTrue(tracker.wasActivatedByApp())
        assertEquals(NotificationManager.INTERRUPTION_FILTER_PRIORITY, tracker.getPreviousFilter())

        tracker.reset()

        assertFalse(tracker.wasActivatedByApp())
        assertEquals(NotificationManager.INTERRUPTION_FILTER_ALL, tracker.getPreviousFilter())
    }

    @Test
    fun `multiple saves overwrite previous filter`() {
        tracker.saveStateBeforeChange(NotificationManager.INTERRUPTION_FILTER_PRIORITY)
        tracker.saveStateBeforeChange(NotificationManager.INTERRUPTION_FILTER_ALARMS)

        assertEquals(NotificationManager.INTERRUPTION_FILTER_ALARMS, tracker.getPreviousFilter())
    }

    @Test
    fun `reset after activation clears activated flag`() {
        tracker.markActivatedByApp()
        assertTrue(tracker.wasActivatedByApp())

        tracker.reset()
        assertFalse(tracker.wasActivatedByApp())
    }
}
