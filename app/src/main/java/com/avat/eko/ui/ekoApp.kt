package com.avat.eko.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.avat.eko.ui.history.HistoryScreen
import com.avat.eko.ui.history.LocationHistoryItem
import com.avat.eko.ui.home.HomeScreen

private enum class EkoScreen {
    HOME,
    HISTORY
}

@Composable
fun EkoApp() {
    var currentScreen by remember {
        mutableStateOf(EkoScreen.HOME)
    }

    // État temporaire pour vérifier l'interface avant la connexion au DataStore.
    var protectionActive by remember {
        mutableStateOf(false)
    }

    val sampleLocations = remember {
        listOf(
            LocationHistoryItem("16 déc. 2026 à 14:32", "48,8566° N · 2,3522° E", "8 m"),
            LocationHistoryItem("16 déc. 2026 à 13:48", "48,8591° N · 2,3470° E", "12 m"),
            LocationHistoryItem("16 déc. 2026 à 12:16", "48,8610° N · 2,3361° E", "15 m"),
            LocationHistoryItem("15 déc. 2026 à 19:05", "48,8528° N · 2,3498° E", "9 m"),
            LocationHistoryItem("15 déc. 2026 à 17:41", "48,8486° N · 2,3553° E", null)
        )
    }

    when (currentScreen) {
        EkoScreen.HOME -> {
            HomeScreen(
                protectionActive = protectionActive,
                reactivationMessage = if (!protectionActive) "Réactivation prévue à 18:30" else null,
                lastPositionMessage = if (protectionActive) "16 déc. 2026 à 14:32\n48,8566° N · 2,3522° E" else null,
                onToggleProtection = {
                    protectionActive = !protectionActive
                },
                onOpenHistory = {
                    currentScreen = EkoScreen.HISTORY
                }
            )
        }

        EkoScreen.HISTORY -> {
            androidx.activity.compose.BackHandler { currentScreen = EkoScreen.HOME }
            HistoryScreen(
                locations = sampleLocations,
                onBack = {
                    currentScreen = EkoScreen.HOME
                }
            )
        }
    }
}
