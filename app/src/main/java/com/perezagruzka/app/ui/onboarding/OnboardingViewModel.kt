package com.perezagruzka.app.ui.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.perezagruzka.app.data.UserPreferences
import com.perezagruzka.app.domain.PersonalityType
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal enum class OnboardingStatus {
    LOADING,
    REQUIRED,
    COMPLETED,
    READ_FAILED,
}

internal data class OnboardingState(
    val status: OnboardingStatus = OnboardingStatus.LOADING,
    val saving: Boolean = false,
    val saveFailed: Boolean = false,
)

internal class OnboardingViewModel(private val preferences: UserPreferences) : ViewModel() {
    private val mutableState = MutableStateFlow(OnboardingState())
    val state = mutableState.asStateFlow()

    init {
        loadSettings()
    }

    fun retryLoading() {
        if (state.value.status == OnboardingStatus.READ_FAILED) loadSettings()
    }

    private fun loadSettings() {
        mutableState.value = OnboardingState()
        viewModelScope.launch {
            val status = try {
                if (preferences.settings.first().onboardingCompleted) {
                    OnboardingStatus.COMPLETED
                } else {
                    OnboardingStatus.REQUIRED
                }
            } catch (_: IOException) {
                OnboardingStatus.READ_FAILED
            }
            mutableState.value = OnboardingState(status)
        }
    }

    fun complete(type: PersonalityType) {
        val current = state.value
        if (current.status != OnboardingStatus.REQUIRED || current.saving) return
        mutableState.value = current.copy(saving = true, saveFailed = false)
        viewModelScope.launch {
            try {
                preferences.completeOnboarding(type)
                mutableState.value = OnboardingState(OnboardingStatus.COMPLETED)
            } catch (_: IOException) {
                mutableState.update { it.copy(saving = false, saveFailed = true) }
            }
        }
    }
}
