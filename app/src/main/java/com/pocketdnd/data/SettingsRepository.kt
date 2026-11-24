package com.pocketdnd.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "pocket_dnd_settings")

/**
 * Persists user settings using DataStore Preferences.
 * All settings are exposed as Flows for reactive UI updates.
 */
class SettingsRepository(private val context: Context) {

    private object Keys {
        val AUTOMATION_ENABLED = booleanPreferencesKey("automation_enabled")
        val CONFIRMATION_DURATION = intPreferencesKey("confirmation_duration_seconds")
        val REQUIRE_SCREEN_OFF = booleanPreferencesKey("require_screen_off")
        val SHOW_SERVICE_NOTIFICATION = booleanPreferencesKey("show_service_notification")
    }

    /**
     * Observe settings changes reactively.
     */
    val settingsFlow: Flow<AppSettings> = context.dataStore.data.map { prefs ->
        AppSettings(
            isAutomationEnabled = prefs[Keys.AUTOMATION_ENABLED] ?: false,
            confirmationDurationSeconds = prefs[Keys.CONFIRMATION_DURATION] ?: 5,
            requireScreenOff = prefs[Keys.REQUIRE_SCREEN_OFF] ?: true,
            showServiceNotification = prefs[Keys.SHOW_SERVICE_NOTIFICATION] ?: true
        )
    }

    suspend fun setAutomationEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.AUTOMATION_ENABLED] = enabled
        }
    }

    suspend fun setConfirmationDuration(seconds: Int) {
        context.dataStore.edit { prefs ->
            prefs[Keys.CONFIRMATION_DURATION] = seconds.coerceIn(1, 30)
        }
    }

    suspend fun setRequireScreenOff(required: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.REQUIRE_SCREEN_OFF] = required
        }
    }

    suspend fun setShowServiceNotification(show: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.SHOW_SERVICE_NOTIFICATION] = show
        }
    }
}
