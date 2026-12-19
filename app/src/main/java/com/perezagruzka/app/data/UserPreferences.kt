package com.perezagruzka.app.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.perezagruzka.app.domain.PersonalityType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.userDataStore by preferencesDataStore(name = "user_settings")

data class UserSettings(
    val personalityType: PersonalityType?,
    val onboardingCompleted: Boolean,
)

class UserPreferences(context: Context) {
    private val store = context.applicationContext.userDataStore

    val settings: Flow<UserSettings> = store.data.map { preferences ->
        val savedType = preferences[PersonalityKey]
        val type = PersonalityType.entries.firstOrNull { it.name == savedType }
        UserSettings(
            personalityType = type,
            onboardingCompleted = type != null && preferences[OnboardingCompletedKey] == true,
        )
    }

    suspend fun completeOnboarding(type: PersonalityType) {
        store.edit { preferences ->
            preferences[PersonalityKey] = type.name
            preferences[OnboardingCompletedKey] = true
        }
    }

    private companion object {
        val PersonalityKey = stringPreferencesKey("personality_type")
        val OnboardingCompletedKey = booleanPreferencesKey("onboarding_completed")
    }
}
