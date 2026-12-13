package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "bustan_settings")

data class AppSettings(
    val activeLevel: Int = 1,
    val dailyGoalMinutes: Int = 15,
    val speechEnabled: Boolean = true,
    val soundEffectsEnabled: Boolean = true,
    val autoSpeakEnabled: Boolean = true,
    val speechSpeed: Float = 0.95f,
    val useArabicIndicDigits: Boolean = true
)

class SettingsRepository(private val context: Context) {
    private object Keys {
        val ACTIVE_LEVEL = intPreferencesKey("active_level")
        val DAILY_GOAL_MINUTES = intPreferencesKey("daily_goal_minutes")
        val SPEECH_ENABLED = booleanPreferencesKey("speech_enabled")
        val SOUND_EFFECTS_ENABLED = booleanPreferencesKey("sound_effects_enabled")
        val AUTO_SPEAK_ENABLED = booleanPreferencesKey("auto_speak_enabled")
        val SPEECH_SPEED = floatPreferencesKey("speech_speed")
        val USE_ARABIC_INDIC_DIGITS = booleanPreferencesKey("use_arabic_indic_digits")
    }

    val settingsFlow: Flow<AppSettings> = context.settingsDataStore.data.map { prefs ->
        AppSettings(
            activeLevel = (prefs[Keys.ACTIVE_LEVEL] ?: 1).coerceIn(1, 4),
            dailyGoalMinutes = (prefs[Keys.DAILY_GOAL_MINUTES] ?: 15).coerceIn(5, 60),
            speechEnabled = prefs[Keys.SPEECH_ENABLED] ?: true,
            soundEffectsEnabled = prefs[Keys.SOUND_EFFECTS_ENABLED] ?: true,
            autoSpeakEnabled = prefs[Keys.AUTO_SPEAK_ENABLED] ?: true,
            speechSpeed = (prefs[Keys.SPEECH_SPEED] ?: 0.95f).coerceIn(0.65f, 1.3f),
            useArabicIndicDigits = prefs[Keys.USE_ARABIC_INDIC_DIGITS] ?: true
        )
    }

    suspend fun getSettingsOnce(): AppSettings = settingsFlow.first()

    suspend fun setActiveLevel(level: Int) {
        context.settingsDataStore.edit { it[Keys.ACTIVE_LEVEL] = level.coerceIn(1, 4) }
    }

    suspend fun setDailyGoalMinutes(minutes: Int) {
        context.settingsDataStore.edit { it[Keys.DAILY_GOAL_MINUTES] = minutes.coerceIn(5, 60) }
    }

    suspend fun setSpeechEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.SPEECH_ENABLED] = enabled }
    }

    suspend fun setSoundEffectsEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.SOUND_EFFECTS_ENABLED] = enabled }
    }

    suspend fun setAutoSpeakEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.AUTO_SPEAK_ENABLED] = enabled }
    }

    suspend fun setSpeechSpeed(speed: Float) {
        context.settingsDataStore.edit { it[Keys.SPEECH_SPEED] = speed.coerceIn(0.65f, 1.3f) }
    }

    suspend fun setUseArabicIndicDigits(useIndic: Boolean) {
        context.settingsDataStore.edit { it[Keys.USE_ARABIC_INDIC_DIGITS] = useIndic }
    }

    suspend fun replaceAllSettings(settings: AppSettings) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.ACTIVE_LEVEL] = settings.activeLevel.coerceIn(1, 4)
            prefs[Keys.DAILY_GOAL_MINUTES] = settings.dailyGoalMinutes.coerceIn(5, 60)
            prefs[Keys.SPEECH_ENABLED] = settings.speechEnabled
            prefs[Keys.SOUND_EFFECTS_ENABLED] = settings.soundEffectsEnabled
            prefs[Keys.AUTO_SPEAK_ENABLED] = settings.autoSpeakEnabled
            prefs[Keys.SPEECH_SPEED] = settings.speechSpeed.coerceIn(0.65f, 1.3f)
            prefs[Keys.USE_ARABIC_INDIC_DIGITS] = settings.useArabicIndicDigits
        }
    }
}
