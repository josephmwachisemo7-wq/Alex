package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.alexDataStore by preferencesDataStore(name = "alex_preferences")

data class UserPreferences(
    val userName: String = "",
    val darkMode: Boolean = true,
    val dailyNotifications: Boolean = false,
    val preferredStyle: String = "Confident",
    val useOnlineAi: Boolean = true,
    val offlineModeEntered: Boolean = false,
    val completedChallengeDates: Set<String> = emptySet()
)

class UserPreferencesStore(private val context: Context) {
    private object Keys {
        val USER_NAME = stringPreferencesKey("user_name")
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val DAILY_NOTIFICATIONS = booleanPreferencesKey("daily_notifications")
        val PREFERRED_STYLE = stringPreferencesKey("preferred_style")
        val USE_ONLINE_AI = booleanPreferencesKey("use_online_ai")
        val OFFLINE_MODE_ENTERED = booleanPreferencesKey("offline_mode_entered")
        val COMPLETED_CHALLENGES = stringSetPreferencesKey("completed_challenges")
    }

    val preferences: Flow<UserPreferences> = context.alexDataStore.data.map { prefs ->
        UserPreferences(
            userName = prefs[Keys.USER_NAME].orEmpty(),
            darkMode = prefs[Keys.DARK_MODE] ?: true,
            dailyNotifications = prefs[Keys.DAILY_NOTIFICATIONS] ?: false,
            preferredStyle = prefs[Keys.PREFERRED_STYLE] ?: "Confident",
            useOnlineAi = prefs[Keys.USE_ONLINE_AI] ?: true,
            offlineModeEntered = prefs[Keys.OFFLINE_MODE_ENTERED] ?: false,
            completedChallengeDates = prefs[Keys.COMPLETED_CHALLENGES] ?: emptySet()
        )
    }

    suspend fun setUserName(name: String) {
        context.alexDataStore.edit { it[Keys.USER_NAME] = name.trim().take(40) }
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.alexDataStore.edit { it[Keys.DARK_MODE] = enabled }
    }

    suspend fun setDailyNotifications(enabled: Boolean) {
        context.alexDataStore.edit { it[Keys.DAILY_NOTIFICATIONS] = enabled }
    }

    suspend fun setPreferredStyle(style: String) {
        context.alexDataStore.edit { it[Keys.PREFERRED_STYLE] = style }
    }

    suspend fun setUseOnlineAi(enabled: Boolean) {
        context.alexDataStore.edit { it[Keys.USE_ONLINE_AI] = enabled }
    }

    suspend fun setOfflineModeEntered(entered: Boolean) {
        context.alexDataStore.edit { it[Keys.OFFLINE_MODE_ENTERED] = entered }
    }

    suspend fun toggleChallengeCompleted(dateKey: String) {
        context.alexDataStore.edit { prefs ->
            val current = prefs[Keys.COMPLETED_CHALLENGES]?.toMutableSet() ?: mutableSetOf()
            if (current.contains(dateKey)) current.remove(dateKey) else current.add(dateKey)
            prefs[Keys.COMPLETED_CHALLENGES] = current
        }
    }
}
