package com.group2.exploresiemreap.ui.settings

import android.app.Application
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import java.util.Locale

enum class AppLanguage(val code: String, val label: String) {
    ENGLISH("en", "English"),
    KHMER("km", "ខ្មែរ (Khmer)")
}

enum class DistanceUnit(val label: String) {
    KM("km"),
    MILES("miles")
}

enum class AppThemeMode(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark")
}

class SettingsViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = application.getSharedPreferences("app_settings_prefs", Context.MODE_PRIVATE)

    var language by mutableStateOf(
        AppLanguage.entries.find { it.code == prefs.getString("language", "en") } ?: AppLanguage.ENGLISH
    )
        private set

    var distanceUnit by mutableStateOf(
        DistanceUnit.entries.find { it.name == prefs.getString("distance_unit", "KM") } ?: DistanceUnit.KM
    )
        private set

    var themeMode by mutableStateOf(
        AppThemeMode.entries.find { it.name == prefs.getString("theme_mode", "SYSTEM") } ?: AppThemeMode.SYSTEM
    )
        private set

    fun updateLanguage(newLang: AppLanguage) {
        language = newLang
        prefs.edit().putString("language", newLang.code).apply()
    }

    fun updateDistanceUnit(newUnit: DistanceUnit) {
        distanceUnit = newUnit
        prefs.edit().putString("distance_unit", newUnit.name).apply()
    }

    fun updateThemeMode(newMode: AppThemeMode) {
        themeMode = newMode
        prefs.edit().putString("theme_mode", newMode.name).apply()
    }

    fun formatDistance(distanceKm: Double): String {
        return if (distanceUnit == DistanceUnit.KM) {
            String.format(Locale.US, "%.1f km", distanceKm)
        } else {
            val miles = distanceKm * 0.621371
            String.format(Locale.US, "%.1f mi", miles)
        }
    }
}
