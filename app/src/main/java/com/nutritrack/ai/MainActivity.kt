package com.nutritrack.ai

import android.content.res.Configuration
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.nutritrack.ai.ui.navigation.NutriTrackNavHost
import com.nutritrack.ai.ui.theme.NutriTrackAITheme
import com.nutritrack.ai.ui.theme.ThemeMode
import com.nutritrack.ai.ui.theme.ThemeModeStore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        val initialMode = ThemeModeStore.read(this)
        val systemDark = (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
            Configuration.UI_MODE_NIGHT_YES
        // Match the launch window to the persisted choice before the first frame is drawn.
        setTheme(
            when (initialMode) {
                ThemeMode.SYSTEM -> R.style.Theme_NutriTrackAI
                ThemeMode.LIGHT -> R.style.Theme_NutriTrackAI_Light
                ThemeMode.DARK -> R.style.Theme_NutriTrackAI_Dark
            },
        )
        super.onCreate(savedInstanceState)
        applySystemBars(initialMode.isDark(systemDark))
        setContent {
            var themeMode by remember { mutableStateOf(initialMode) }
            val darkTheme = when (themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }
            SideEffect {
                applySystemBars(darkTheme)
            }
            NutriTrackAITheme(themeMode = themeMode) {
                NutriTrackNavHost(
                    themeMode = themeMode,
                    onThemeModeChange = { selected ->
                        themeMode = selected
                        ThemeModeStore.write(applicationContext, selected)
                    },
                )
            }
        }
    }

    private fun applySystemBars(darkTheme: Boolean) {
        enableEdgeToEdge(
            statusBarStyle = if (darkTheme) {
                SystemBarStyle.dark(Color.TRANSPARENT)
            } else {
                SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
            },
            navigationBarStyle = if (darkTheme) {
                SystemBarStyle.dark(Color.TRANSPARENT)
            } else {
                SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
            },
        )
    }
}
