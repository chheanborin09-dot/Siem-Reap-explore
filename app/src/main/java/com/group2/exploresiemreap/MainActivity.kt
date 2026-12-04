package com.group2.exploresiemreap

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import com.group2.exploresiemreap.data.repository.PlaceRepository
import com.group2.exploresiemreap.ui.navigation.AppNavHost
import com.group2.exploresiemreap.ui.settings.AppThemeMode
import com.group2.exploresiemreap.ui.settings.SettingsViewModel
import com.group2.exploresiemreap.ui.theme.ExploreSiemReapTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val settingsViewModel: SettingsViewModel = viewModel()
            val darkTheme = when (settingsViewModel.themeMode) {
                AppThemeMode.SYSTEM -> isSystemInDarkTheme()
                AppThemeMode.LIGHT -> false
                AppThemeMode.DARK -> true
            }

            ExploreSiemReapTheme(darkTheme = darkTheme) {
                LaunchedEffect(Unit) {
                    try { PlaceRepository().seedIfEmpty() } catch (_: Exception) {}
                }
                AppNavHost(settingsViewModel = settingsViewModel)
            }
        }
    }
}
