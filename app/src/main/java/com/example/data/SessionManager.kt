package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "sawan_session_prefs")

class SessionManager(private val context: Context) {
    private val keyLoggedInUid = stringPreferencesKey("logged_in_uid")
    private val keyNotificationsEnabled = booleanPreferencesKey("notifications_enabled")
    private val keyEmailAlertsEnabled = booleanPreferencesKey("email_alerts_enabled")

    val loggedInUid: Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[keyLoggedInUid]?.takeIf { it.isNotBlank() }
    }

    val notificationsEnabled: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[keyNotificationsEnabled] ?: true
    }

    val emailAlertsEnabled: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[keyEmailAlertsEnabled] ?: true
    }

    suspend fun saveSession(uid: String) {
        context.dataStore.edit { prefs ->
            prefs[keyLoggedInUid] = uid
        }
    }

    suspend fun clearSession() {
        context.dataStore.edit { prefs ->
            prefs.remove(keyLoggedInUid)
        }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[keyNotificationsEnabled] = enabled
        }
    }

    suspend fun setEmailAlertsEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[keyEmailAlertsEnabled] = enabled
        }
    }
}
