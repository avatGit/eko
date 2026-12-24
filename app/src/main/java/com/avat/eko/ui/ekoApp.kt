package com.avat.eko.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.avat.eko.ui.history.HistoryScreen
import com.avat.eko.ui.history.LocationHistoryItem
import com.avat.eko.ui.home.HomeScreen
import com.avat.eko.ui.permissions.PermissionsScreen

private enum class EkoScreen {
    HOME,
    HISTORY,
    PERMISSIONS
}

@Composable
fun EkoApp() {
    val context = LocalContext.current

    var currentScreen by remember {
        mutableStateOf(EkoScreen.HOME)
    }

    var protectionActive by remember {
        mutableStateOf(false)
    }

    // Les états sont lus au démarrage puis actualisés après chaque demande.
    var permissionStates by remember {
        mutableStateOf(readPermissionStates(context))
    }

    fun refreshPermissionStates() {
        permissionStates = readPermissionStates(context)
    }

    val permissionRequestLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestMultiplePermissions()
        ) {
            refreshPermissionStates()
        }

    // Le callback est appelé quand l'utilisateur revient des réglages Android.
    val settingsLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.StartActivityForResult()
        ) {
            refreshPermissionStates()
        }

    val sampleLocations = remember {
        listOf(
            LocationHistoryItem(
                "16 déc. 2026 à 14:32",
                "48,8566° N · 2,3522° E",
                "8 m"
            ),
            LocationHistoryItem(
                "16 déc. 2026 à 13:48",
                "48,8591° N · 2,3470° E",
                "12 m"
            ),
            LocationHistoryItem(
                "16 déc. 2026 à 12:16",
                "48,8610° N · 2,3361° E",
                "15 m"
            ),
            LocationHistoryItem(
                "15 déc. 2026 à 19:05",
                "48,8528° N · 2,3498° E",
                "9 m"
            ),
            LocationHistoryItem(
                "15 déc. 2026 à 17:41",
                "48,8486° N · 2,3553° E",
                null
            )
        )
    }

    val essentialPermissionIds = listOf(
        "location_precise",
        "location_background",
        "sms_receive",
        "sms_send"
    )

    val essentialPermissionsGranted =
        essentialPermissionIds.all { permissionStates[it] == true }

    when (currentScreen) {
        EkoScreen.HOME -> {
            HomeScreen(
                protectionActive = protectionActive,
                reactivationMessage = if (!protectionActive) {
                    "Réactivation prévue à 18:30"
                } else {
                    null
                },
                lastPositionMessage = if (protectionActive) {
                    "16 déc. 2026 à 14:32\n" +
                            "48,8566° N · 2,3522° E\n" +
                            "Précision estimée : ± 8 m"
                } else {
                    null
                },
                onToggleProtection = {
                    protectionActive = !protectionActive
                },
                onOpenHistory = {
                    currentScreen = EkoScreen.HISTORY
                },
                permissionsGranted = essentialPermissionsGranted,
                onOpenPermissions = {
                    currentScreen = EkoScreen.PERMISSIONS
                }
            )
        }

        EkoScreen.HISTORY -> {
            BackHandler {
                currentScreen = EkoScreen.HOME
            }

            HistoryScreen(
                locations = sampleLocations,
                onBack = {
                    currentScreen = EkoScreen.HOME
                }
            )
        }

        EkoScreen.PERMISSIONS -> {
            BackHandler {
                currentScreen = EkoScreen.HOME
            }

            PermissionsScreen(
                onBack = {
                    currentScreen = EkoScreen.HOME
                },
                permissionStates = permissionStates,
                onPermissionAction = { permissionId ->
                    when (permissionId) {
                        "location_precise" -> {
                            permissionRequestLauncher.launch(
                                arrayOf(
                                    Manifest.permission.ACCESS_COARSE_LOCATION,
                                    Manifest.permission.ACCESS_FINE_LOCATION
                                )
                            )
                        }

                        "location_background" -> {
                            val intent = Intent(
                                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                Uri.fromParts("package", context.packageName, null)
                            )
                            settingsLauncher.launch(intent)
                        }

                        "sms_receive" -> {
                            permissionRequestLauncher.launch(
                                arrayOf(Manifest.permission.RECEIVE_SMS)
                            )
                        }

                        "sms_send" -> {
                            permissionRequestLauncher.launch(
                                arrayOf(Manifest.permission.SEND_SMS)
                            )
                        }

                        "notifications" -> {
                            if (Build.VERSION.SDK_INT >= 33) {
                                permissionRequestLauncher.launch(
                                    arrayOf(Manifest.permission.POST_NOTIFICATIONS)
                                )
                            }
                        }
                    }
                }
            )
        }
    }
}

private fun readPermissionStates(
    context: android.content.Context
): Map<String, Boolean> {
    fun isGranted(permission: String): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            permission
        ) == PackageManager.PERMISSION_GRANTED
    }

    return mapOf(
        "location_precise" to
                isGranted(Manifest.permission.ACCESS_FINE_LOCATION),

        "location_background" to
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    isGranted(Manifest.permission.ACCESS_BACKGROUND_LOCATION)
                } else {
                    true
                },

        "sms_receive" to
                isGranted(Manifest.permission.RECEIVE_SMS),

        "sms_send" to
                isGranted(Manifest.permission.SEND_SMS),

        "notifications" to
                if (Build.VERSION.SDK_INT >= 33) {
                    isGranted(Manifest.permission.POST_NOTIFICATIONS)
                } else {
                    true
                }
    )
}