package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.nexusDataStore: DataStore<Preferences> by preferencesDataStore(name = "nexus_prefs")

enum class ThemeMode(val key: String, val label: String) {
    SYSTEM("system", "System Default"),
    LIGHT("light", "Warm Light"),
    DARK("dark", "Midnight Dark");

    companion object {
        fun fromKey(key: String?): ThemeMode =
            entries.firstOrNull { it.key == key } ?: LIGHT
    }
}

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val PREFERRED_COLLEGE = stringPreferencesKey("preferred_college")
        val PREFERRED_BATCH = stringPreferencesKey("preferred_batch")
        val PREFERRED_NAME = stringPreferencesKey("preferred_name")
    }

    val themeModeFlow: Flow<ThemeMode> = context.nexusDataStore.data.map { prefs ->
        ThemeMode.fromKey(prefs[Keys.THEME_MODE])
    }

    val onboardingDraftFlow: Flow<Triple<String, String, String>> = context.nexusDataStore.data.map { prefs ->
        Triple(
            prefs[Keys.PREFERRED_NAME] ?: "",
            prefs[Keys.PREFERRED_COLLEGE] ?: "CHARUSAT",
            prefs[Keys.PREFERRED_BATCH] ?: "2027"
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.nexusDataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = mode.key
        }
    }

    suspend fun saveOnboardingDraft(name: String, college: String, batch: String) {
        context.nexusDataStore.edit { prefs ->
            prefs[Keys.PREFERRED_NAME] = name.trim()
            prefs[Keys.PREFERRED_COLLEGE] = college.trim().ifBlank { "CHARUSAT" }
            prefs[Keys.PREFERRED_BATCH] = batch.trim().ifBlank { "2027" }
        }
    }
}
