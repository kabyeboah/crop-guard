package com.cropguard.ai.data.local.preferences

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private const val SESSION_PREFERENCES_NAME = "session_preferences"

private val Context.sessionDataStore by preferencesDataStore(name = SESSION_PREFERENCES_NAME)

/**
 * DataStore source that stores session-related metadata such as last activity timestamp.
 */
class SessionPreferencesDataSource(
    private val context: Context
) {

    private object Keys {
        val LastActiveAtMillis: Preferences.Key<Long> = longPreferencesKey("last_active_at_millis")
        val CurrentUserId: Preferences.Key<String> = stringPreferencesKey("current_user_id")
    }

    /**
     * Observes the last active timestamp in milliseconds.
     */
    val lastActiveAtMillis: Flow<Long> = context.sessionDataStore.data.map { prefs ->
        prefs[Keys.LastActiveAtMillis] ?: 0L
    }

    /**
     * Updates the last active timestamp.
     */
    suspend fun updateLastActiveAt(millis: Long) {
        context.sessionDataStore.edit { prefs ->
            prefs[Keys.LastActiveAtMillis] = millis
        }
    }

    val currentUserId: Flow<String?> = context.sessionDataStore.data.map { prefs ->
        prefs[Keys.CurrentUserId]
    }

    suspend fun setCurrentUserId(id: String) {
        context.sessionDataStore.edit { prefs ->
            prefs[Keys.CurrentUserId] = id
        }
    }

    suspend fun clearCurrentUserId() {
        context.sessionDataStore.edit { prefs ->
            prefs.remove(Keys.CurrentUserId)
        }
    }

    suspend fun clearLastActiveAt() {
        context.sessionDataStore.edit { prefs ->
            prefs.remove(Keys.LastActiveAtMillis)
        }
    }
}

