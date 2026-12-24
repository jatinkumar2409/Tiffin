package com.igurus.tiffin.core.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private const val SESSION_DATASTORE_NAME = "user_session"

private val Context.sessionDataStore: DataStore<Preferences> by preferencesDataStore(
    name = SESSION_DATASTORE_NAME
)

/**
 * Represents the currently signed-in user session persisted in Preferences DataStore.
 */
data class UserSession(
    val uid: Long,
    val name: String
)

/**
 * Session manager backed by Preferences DataStore storing the active user's [UserSession.uid] and [UserSession.name].
 */
class SessionManager(
    private val context: Context
) {
    private val preferencesFlow: Flow<Preferences> = context.sessionDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }

    val userSessionFlow: Flow<UserSession?> = preferencesFlow.map { prefs ->
        val uid = prefs[KEY_USER_UID]
        val name = prefs[KEY_USER_NAME]
        if (uid != null && name != null) {
            UserSession(uid = uid, name = name)
        } else {
            null
        }
    }

    val currentUidFlow: Flow<Long?> = preferencesFlow.map { it[KEY_USER_UID] }

    val currentNameFlow: Flow<String?> = preferencesFlow.map { it[KEY_USER_NAME] }

    val isLoggedInFlow: Flow<Boolean> = userSessionFlow.map { it != null }

    suspend fun saveSession(uid: Long, name: String) {
        context.sessionDataStore.edit { prefs ->
            prefs[KEY_USER_UID] = uid
            prefs[KEY_USER_NAME] = name
        }
    }

    suspend fun updateUserName(name: String) {
        context.sessionDataStore.edit { prefs ->
            prefs[KEY_USER_NAME] = name
        }
    }

    suspend fun clearSession() {
        context.sessionDataStore.edit { prefs ->
            prefs.remove(KEY_USER_UID)
            prefs.remove(KEY_USER_NAME)
        }
    }

    val launchCountFlow: Flow<Int> = preferencesFlow.map { it[KEY_LAUNCH_COUNT] ?: 0 }

    suspend fun getLaunchCount(): Int = launchCountFlow.first()

    /**
     * Atomically increments and returns the persisted app launch count.
     */
    suspend fun incrementAndGetLaunchCount(): Int {
        var updatedCount = 0
        context.sessionDataStore.edit { prefs ->
            updatedCount = (prefs[KEY_LAUNCH_COUNT] ?: 0) + 1
            prefs[KEY_LAUNCH_COUNT] = updatedCount
        }
        return updatedCount
    }

    suspend fun getCurrentSession(): UserSession? = userSessionFlow.first()

    private companion object {
        val KEY_USER_UID = longPreferencesKey("user_uid")
        val KEY_USER_NAME = stringPreferencesKey("user_name")
        val KEY_LAUNCH_COUNT = intPreferencesKey("app_launch_count")
    }
}
