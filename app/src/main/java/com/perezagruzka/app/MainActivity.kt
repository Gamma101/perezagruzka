package com.perezagruzka.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.ui.graphics.toArgb
import androidx.lifecycle.viewmodel.compose.viewModel
import com.perezagruzka.app.ui.navigation.PerezagruzkaNavHost
import com.perezagruzka.app.ui.onboarding.OnboardingViewModel
import com.perezagruzka.app.ui.overview.MeetingsViewModel
import com.perezagruzka.app.ui.theme.Cream
import com.perezagruzka.app.ui.theme.PerezagruzkaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val systemBarStyle = SystemBarStyle.light(Cream.toArgb(), 0x66000000)
        enableEdgeToEdge(statusBarStyle = systemBarStyle, navigationBarStyle = systemBarStyle)
        setContent {
            PerezagruzkaTheme {
                val app = application as PerezagruzkaApplication
                val onboardingViewModel = viewModel {
                    OnboardingViewModel(app.userPreferences)
                }
                val meetingsViewModel = viewModel { MeetingsViewModel(app.meetingRepository) }
                PerezagruzkaNavHost(onboardingViewModel, meetingsViewModel, app.meetingRepository)
            }
        }
    }
}
