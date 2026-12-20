package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "edumitra_prefs")

data class AppPreferencesState(
    val darkThemeOverride: Boolean? = null,
    val ttsSpeechRate: Float = 0.95f,
    val aiBackendBaseUrl: String = "",
    val tanglishAutoDetect: Boolean = true,
    val floatingAssistantPreferred: Boolean = false
)

class AppPreferencesDataStore(private val context: Context) {

    private object Keys {
        val DARK_THEME_MODE = stringPreferencesKey("dark_theme_mode") // SYSTEM, LIGHT, DARK
        val TTS_SPEECH_RATE = floatPreferencesKey("tts_speech_rate")
        val AI_BACKEND_BASE_URL = stringPreferencesKey("ai_backend_base_url")
        val TANGLISH_AUTO_DETECT = booleanPreferencesKey("tanglish_auto_detect")
        val FLOATING_ASSISTANT_PREFERRED = booleanPreferencesKey("floating_assistant_preferred")
    }

    val preferencesFlow: Flow<AppPreferencesState> = context.applicationContext.dataStore.data.map { prefs ->
        val darkOverride = when (prefs[Keys.DARK_THEME_MODE]) {
            "LIGHT" -> false
            "DARK" -> true
            else -> null
        }
        AppPreferencesState(
            darkThemeOverride = darkOverride,
            ttsSpeechRate = (prefs[Keys.TTS_SPEECH_RATE] ?: 0.95f).coerceIn(0.6f, 1.4f),
            aiBackendBaseUrl = prefs[Keys.AI_BACKEND_BASE_URL] ?: "",
            tanglishAutoDetect = prefs[Keys.TANGLISH_AUTO_DETECT] ?: true,
            floatingAssistantPreferred = prefs[Keys.FLOATING_ASSISTANT_PREFERRED] ?: false
        )
    }

    suspend fun setThemeMode(darkOverride: Boolean?) {
        context.applicationContext.dataStore.edit { prefs ->
            prefs[Keys.DARK_THEME_MODE] = when (darkOverride) {
                true -> "DARK"
                false -> "LIGHT"
                null -> "SYSTEM"
            }
        }
    }

    suspend fun setTtsSpeechRate(rate: Float) {
        context.applicationContext.dataStore.edit { prefs ->
            prefs[Keys.TTS_SPEECH_RATE] = rate.coerceIn(0.6f, 1.4f)
        }
    }

    suspend fun setAiBackendBaseUrl(url: String) {
        context.applicationContext.dataStore.edit { prefs ->
            prefs[Keys.AI_BACKEND_BASE_URL] = url.trim()
        }
    }

    suspend fun setTanglishAutoDetect(enabled: Boolean) {
        context.applicationContext.dataStore.edit { prefs ->
            prefs[Keys.TANGLISH_AUTO_DETECT] = enabled
        }
    }

    suspend fun setFloatingAssistantPreferred(enabled: Boolean) {
        context.applicationContext.dataStore.edit { prefs ->
            prefs[Keys.FLOATING_ASSISTANT_PREFERRED] = enabled
        }
    }
}
