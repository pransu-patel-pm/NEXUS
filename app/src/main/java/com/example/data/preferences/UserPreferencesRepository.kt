package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AccountRole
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

data class OnboardingDraft(
    val hasPendingSetup: Boolean = false,
    val accountRole: AccountRole = AccountRole.STUDENT,
    val fullName: String = "",
    val college: String = "CHARUSAT",
    val batchYear: String = "2027",
    val mentorRoleTitle: String = "",
    val mentorOrganization: String = "",
    val mentorTopicsCsv: String = ""
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val HAS_PENDING_SETUP = booleanPreferencesKey("has_pending_setup")
        val PREFERRED_ROLE = stringPreferencesKey("preferred_role")
        val PREFERRED_COLLEGE = stringPreferencesKey("preferred_college")
        val PREFERRED_BATCH = stringPreferencesKey("preferred_batch")
        val PREFERRED_NAME = stringPreferencesKey("preferred_name")
        val MENTOR_ROLE_TITLE = stringPreferencesKey("mentor_role_title")
        val MENTOR_ORG = stringPreferencesKey("mentor_org")
        val MENTOR_TOPICS_CSV = stringPreferencesKey("mentor_topics_csv")
    }

    val themeModeFlow: Flow<ThemeMode> = context.nexusDataStore.data.map { prefs ->
        ThemeMode.fromKey(prefs[Keys.THEME_MODE])
    }

    val onboardingDraftFlow: Flow<OnboardingDraft> = context.nexusDataStore.data.map { prefs ->
        OnboardingDraft(
            hasPendingSetup = prefs[Keys.HAS_PENDING_SETUP] ?: false,
            accountRole = AccountRole.fromRaw(prefs[Keys.PREFERRED_ROLE]),
            fullName = prefs[Keys.PREFERRED_NAME] ?: "",
            college = prefs[Keys.PREFERRED_COLLEGE] ?: "CHARUSAT",
            batchYear = prefs[Keys.PREFERRED_BATCH] ?: "2027",
            mentorRoleTitle = prefs[Keys.MENTOR_ROLE_TITLE] ?: "",
            mentorOrganization = prefs[Keys.MENTOR_ORG] ?: "",
            mentorTopicsCsv = prefs[Keys.MENTOR_TOPICS_CSV] ?: ""
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.nexusDataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = mode.key
        }
    }

    suspend fun saveStudentOnboardingDraft(name: String, college: String, batch: String) {
        context.nexusDataStore.edit { prefs ->
            prefs[Keys.HAS_PENDING_SETUP] = true
            prefs[Keys.PREFERRED_ROLE] = AccountRole.STUDENT.raw
            prefs[Keys.PREFERRED_NAME] = name.trim()
            prefs[Keys.PREFERRED_COLLEGE] = college.trim().ifBlank { "CHARUSAT" }
            prefs[Keys.PREFERRED_BATCH] = batch.trim().ifBlank { "2027" }
        }
    }

    suspend fun saveMentorOnboardingDraft(
        name: String,
        roleTitle: String,
        organization: String,
        topicsCsv: String
    ) {
        context.nexusDataStore.edit { prefs ->
            prefs[Keys.HAS_PENDING_SETUP] = true
            prefs[Keys.PREFERRED_ROLE] = AccountRole.MENTOR.raw
            prefs[Keys.PREFERRED_NAME] = name.trim()
            prefs[Keys.MENTOR_ROLE_TITLE] = roleTitle.trim().ifBlank { "Staff Engineer" }
            prefs[Keys.MENTOR_ORG] = organization.trim().ifBlank { "Nexus Mentor Network" }
            prefs[Keys.MENTOR_TOPICS_CSV] = topicsCsv.trim().ifBlank { "Android Systems, Jetpack Compose" }
        }
    }

    suspend fun clearPendingSetup() {
        context.nexusDataStore.edit { prefs ->
            prefs[Keys.HAS_PENDING_SETUP] = false
        }
    }
}
