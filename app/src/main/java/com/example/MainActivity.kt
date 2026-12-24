package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.preferences.ThemeMode
import com.example.data.preferences.UserPreferencesRepository
import com.example.ui.navigation.AppContent
import com.example.ui.theme.NexusTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val prefsRepository = remember { UserPreferencesRepository(applicationContext) }
            val scope = rememberCoroutineScope()
            val themeMode by prefsRepository.themeModeFlow.collectAsStateWithLifecycle(
                initialValue = ThemeMode.LIGHT
            )
            val darkTheme = when (themeMode) {
                ThemeMode.DARK -> true
                ThemeMode.LIGHT -> false
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
            }

            NexusTheme(darkTheme = darkTheme) {
                AppContent(
                    themeMode = themeMode,
                    onThemeModeChanged = { newMode ->
                        scope.launch {
                            prefsRepository.setThemeMode(newMode)
                        }
                    }
                )
            }
        }
    }
}
