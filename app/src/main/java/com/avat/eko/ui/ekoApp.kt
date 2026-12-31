package com.avat.eko.ui

import com.avat.eko.data.scheduling.ProtectionReminderScheduler
import androidx.compose.runtime.LaunchedEffect
import android.content.Context
import com.avat.eko.ui.home.DisableProtectionContent
import android.app.AlarmManager
import android.widget.Toast
import com.avat.eko.data.scheduling.ProtectionReactivationScheduler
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.avat.eko.data.local.EkoDatabase
import com.avat.eko.data.local.LocationSampleEntity
import com.avat.eko.data.preferences.ProtectionMode
import com.avat.eko.data.preferences.ProtectionSettings
import com.avat.eko.data.preferences.ProtectionSettingsStore
import com.avat.eko.data.repository.EkoRepository
import com.avat.eko.location.LocationTrackingService
import com.avat.eko.ui.history.HistoryScreen
import com.avat.eko.ui.history.HistoryViewModel
import com.avat.eko.ui.history.LocationHistoryItem
import com.avat.eko.ui.home.HomeScreen
import com.avat.eko.ui.home.HomeViewModel
import com.avat.eko.ui.permissions.PermissionsScreen
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private enum class EkoScreen {
    HOME,
    HISTORY,
    PERMISSIONS,
    DISABLE_PROTECTION
}

@Composable
fun EkoApp() {
    val context = LocalContext.current

    val repository = remember(context) {
        EkoRepository(
            EkoDatabase.getDatabase(context).locationDao()
        )
    }

    val homeViewModel = remember(repository) {
        HomeViewModel(repository)
    }

    val historyViewModel = remember(repository) {
        HistoryViewModel(repository)
    }

    val latestLocation by homeViewModel.latestLocation.collectAsState(initial = null)
    val savedLocations by historyViewModel.locations.collectAsState(initial = emptyList())

    var currentScreen by remember {
        mutableStateOf(EkoScreen.HOME)
    }

    val settingsStore = remember {
        ProtectionSettingsStore(context)
    }

    val settings by settingsStore.settings.collectAsState(
        initial = ProtectionSettings()
    )

    val coroutineScope = rememberCoroutineScope()

    val protectionActive = settings.isProtectionActive

    var permissionStates by remember {
        mutableStateOf(readPermissionStates(context))
    }

    val locationPermissionsGranted = permissionStates["location_precise"] == true && permissionStates["location_background"] == true

    LaunchedEffect(protectionActive, locationPermissionsGranted) {
        if (protectionActive && locationPermissionsGranted) {
            val serviceIntent =
                Intent(context, LocationTrackingService::class.java).apply {
                    action = LocationTrackingService.ACTION_START
                }

            try {
                ContextCompat.startForegroundService(context, serviceIntent)
            } catch (_: SecurityException) {
                // Le suivi reste signalé comme actif, mais Android a refusé le service.
            }
        }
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

    val settingsLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.StartActivityForResult()
        ) {
            refreshPermissionStates()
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
                reactivationMessage = when (settings.mode) {
                    ProtectionMode.DISABLED_UNTIL_TIME ->
                        settings.reactivationAtMillis?.let { timestamp ->
                            "Réactivation prévue à ${formatClockTime(timestamp)}"
                        } ?: "Réactivation programmée"

                    ProtectionMode.DISABLED_UNTIL_MANUAL_REACTIVATION ->
                        "En attente de réactivation manuelle"

                    ProtectionMode.ACTIVE -> null
                },
                lastPositionMessage = latestLocation?.let { location ->
                    formatLocation(location)
                },
                lastPositionRawCoordinates = latestLocation?.let { location ->
                    formatRawCoordinates(location.latitude, location.longitude)
                },
                onToggleProtection = {
                    if (protectionActive) {
                        currentScreen = EkoScreen.DISABLE_PROTECTION
                    } else if (locationPermissionsGranted) {
                        coroutineScope.launch {
                            ProtectionReactivationScheduler.cancel(context)
                            ProtectionReminderScheduler.cancel(context)
                            settingsStore.activateProtection()
                        }
                    } else {
                        currentScreen = EkoScreen.PERMISSIONS
                    }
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
                locations = savedLocations.map { location ->
                    LocationHistoryItem(
                        date = formatTimestamp(location.timestamp),
                        coordinates = formatCoordinates(location.latitude, location.longitude),
                        accuracy = location.accuracyMeters?.let { "${it.toInt()} m" },
                        rawCoordinates = formatRawCoordinates(location.latitude, location.longitude)
                    )
                },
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

        EkoScreen.DISABLE_PROTECTION -> {
            BackHandler {
                currentScreen = EkoScreen.HOME
            }

            DisableProtectionContent(
                onConfirm = { durationMinutes ->
                    val alarmManager =
                        context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

                    val exactAlarmsAllowed =
                        Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
                                alarmManager.canScheduleExactAlarms()

                    if (durationMinutes != null && !exactAlarmsAllowed) {
                        Toast.makeText(
                            context,
                            "Autorise « Alarmes et rappels », puis confirme à nouveau.",
                            Toast.LENGTH_LONG
                        ).show()

                        val intent = Intent(
                            Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                            Uri.fromParts("package", context.packageName, null)
                        )
                        settingsLauncher.launch(intent)
                    } else {
                        coroutineScope.launch {
                            val now = System.currentTimeMillis()

                            if (durationMinutes == null) {
                                ProtectionReactivationScheduler.cancel(context)
                                settingsStore.disableUntilManualReactivation(now)
                                ProtectionReminderScheduler.schedule(
                                    context,
                                    now + 12 * 60 * 60 * 1000L
                                )
                            } else {
                                ProtectionReminderScheduler.cancel(context)
                                val reactivationAt =
                                    now + durationMinutes * 60_000L

                                try {
                                    val scheduled =
                                        ProtectionReactivationScheduler.schedule(
                                            context,
                                            reactivationAt
                                        )

                                    if (!scheduled) return@launch

                                    settingsStore.disableUntil(
                                        reactivationAtMillis = reactivationAt,
                                        disabledSinceMillis = now
                                    )
                                } catch (_: SecurityException) {
                                    Toast.makeText(
                                        context,
                                        "EKO n’a pas pu programmer la réactivation.",
                                        Toast.LENGTH_LONG
                                    ).show()
                                    return@launch
                                }
                            }

                            context.stopService(
                                Intent(context, LocationTrackingService::class.java)
                            )
                            currentScreen = EkoScreen.HOME
                        }
                    }
                },
                onCancel = {
                    currentScreen = EkoScreen.HOME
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

private fun formatLocation(location: LocationSampleEntity): String {
    val coordinates = formatCoordinates(
        location.latitude,
        location.longitude
    )

    val accuracy = location.accuracyMeters
        ?.let { "\nPrécision estimée : ± ${it.toInt()} m" }
        ?: ""

    val battery = location.batteryLevelPercent
        ?.let { "\nBatterie : $it %" }
        ?: ""

    return "${formatTimestamp(location.timestamp)}\n$coordinates$accuracy$battery"
}

private fun formatRawCoordinates(
    latitude: Double,
    longitude: Double
): String {
    return String.format(Locale.US, "%.6f, %.6f", latitude, longitude)
}

private fun formatCoordinates(
    latitude: Double,
    longitude: Double
): String {
    val latitudeDirection = if (latitude >= 0) "N" else "S"
    val longitudeDirection = if (longitude >= 0) "E" else "O"

    return String.format(
        Locale.FRANCE,
        "%.4f° %s · %.4f° %s",
        kotlin.math.abs(latitude),
        latitudeDirection,
        kotlin.math.abs(longitude),
        longitudeDirection
    )
}

private fun formatTimestamp(timestamp: Long): String {
    val formatter = DateTimeFormatter
        .ofPattern("dd MMM yyyy 'à' HH:mm", Locale.FRENCH)

    return Instant.ofEpochMilli(timestamp)
        .atZone(ZoneId.systemDefault())
        .format(formatter)
}

private fun formatClockTime(timestamp: Long): String {
    val formatter = DateTimeFormatter.ofPattern("HH:mm", Locale.FRENCH)

    return Instant.ofEpochMilli(timestamp)
        .atZone(ZoneId.systemDefault())
        .format(formatter)
}
