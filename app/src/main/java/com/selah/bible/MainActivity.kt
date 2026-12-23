package com.selah.bible

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.core.view.WindowCompat
import com.selah.bible.domain.model.AppThemeMode
import com.selah.bible.ui.navigation.SelahApp
import com.selah.bible.ui.theme.SelahTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val container = (application as SelahApplication).container

        setContent {
            val preferences by container.preferencesRepository.preferencesFlow
                .collectAsState(initial = com.selah.bible.domain.model.UserPreferences())

            val useDarkTheme = when (preferences.themeMode) {
                AppThemeMode.DARK -> true
                AppThemeMode.LIGHT -> false
                AppThemeMode.SYSTEM -> isSystemInDarkTheme()
            }

            DisposableEffect(useDarkTheme, preferences.keepScreenOn) {
                val controller = WindowCompat.getInsetsController(window, window.decorView)
                controller.isAppearanceLightStatusBars = !useDarkTheme
                controller.isAppearanceLightNavigationBars = !useDarkTheme

                if (preferences.keepScreenOn) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                } else {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                }
                onDispose {}
            }

            SelahTheme(
                darkTheme = useDarkTheme,
                readingFont = preferences.readingFont
            ) {
                SelahApp(
                    container = container,
                    preferences = preferences
                )
            }
        }
    }
}
