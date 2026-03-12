package com.kidscheckin.game.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "game_time_settings")

@Singleton
class GameTimePreferences @Inject constructor(
    private val context: Context
) {
    companion object {
        private val GAME_TIME_MINUTES = intPreferencesKey("game_time_minutes")
        private val LAST_RESET_TIMESTAMP = longPreferencesKey("last_reset_timestamp")
        private val CURRENT_WEEK_START = longPreferencesKey("current_week_start")

        const val DEFAULT_GAME_TIME = 60 // 默认60分钟
    }

    val gameTimeMinutes: Flow<Int> = context.dataStore.data.map { preferences ->
        preferences[GAME_TIME_MINUTES] ?: DEFAULT_GAME_TIME
    }

    val lastResetTimestamp: Flow<Long> = context.dataStore.data.map { preferences ->
        preferences[LAST_RESET_TIMESTAMP] ?: 0L
    }

    val currentWeekStart: Flow<Long> = context.dataStore.data.map { preferences ->
        preferences[CURRENT_WEEK_START] ?: 0L
    }

    suspend fun setGameTimeMinutes(minutes: Int) {
        context.dataStore.edit { preferences ->
            preferences[GAME_TIME_MINUTES] = minutes
        }
    }

    suspend fun updateGameTime(change: Int) {
        context.dataStore.edit { preferences ->
            val currentTime = preferences[GAME_TIME_MINUTES] ?: DEFAULT_GAME_TIME
            val newTime = (currentTime + change).coerceAtLeast(0) // 不能为负数
            preferences[GAME_TIME_MINUTES] = newTime
        }
    }

    suspend fun resetGameTime() {
        context.dataStore.edit { preferences ->
            preferences[GAME_TIME_MINUTES] = DEFAULT_GAME_TIME
            preferences[LAST_RESET_TIMESTAMP] = System.currentTimeMillis()
        }
    }

    suspend fun setCurrentWeekStart(timestamp: Long) {
        context.dataStore.edit { preferences ->
            preferences[CURRENT_WEEK_START] = timestamp
        }
    }
}
