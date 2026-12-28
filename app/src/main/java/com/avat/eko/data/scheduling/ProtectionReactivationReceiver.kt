package com.avat.eko.data.scheduling

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import com.avat.eko.data.preferences.ProtectionMode
import com.avat.eko.data.preferences.ProtectionSettingsStore
import com.avat.eko.location.LocationTrackingService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class ProtectionReactivationReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            ACTION_REACTIVATE -> handleReactivation(context, intent)
            Intent.ACTION_BOOT_COMPLETED -> handleBootCompleted(context)
        }
    }

    private fun handleReactivation(context: Context, intent: Intent) {
        val expectedTime =
            ProtectionReactivationScheduler.requestedTime(intent) ?: return
        val pendingResult = goAsync()

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val store = ProtectionSettingsStore(context)
                val settings = store.settings.first()

                val alarmStillMatches =
                    settings.mode == ProtectionMode.DISABLED_UNTIL_TIME &&
                            settings.reactivationAtMillis == expectedTime

                if (alarmStillMatches &&
                    expectedTime <= System.currentTimeMillis()
                ) {
                    store.activateProtection()
                    startTrackingService(context)
                }
            } catch (_: SecurityException) {
                // Une autorisation a pu être retirée avant le déclenchement.
            } finally {
                pendingResult.finish()
            }
        }
    }

    private fun handleBootCompleted(context: Context) {
        val pendingResult = goAsync()

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val store = ProtectionSettingsStore(context)
                val settings = store.settings.first()

                if (settings.mode == ProtectionMode.DISABLED_UNTIL_TIME) {
                    val reactivationAt = settings.reactivationAtMillis

                    if (reactivationAt != null) {
                        if (reactivationAt <= System.currentTimeMillis()) {
                            store.activateProtection()
                        } else {
                            ProtectionReactivationScheduler.schedule(
                                context,
                                reactivationAt
                            )
                        }
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    private fun startTrackingService(context: Context) {
        val serviceIntent =
            Intent(context, LocationTrackingService::class.java).apply {
                action = LocationTrackingService.ACTION_START
            }

        ContextCompat.startForegroundService(context, serviceIntent)
    }

    companion object {
        const val ACTION_REACTIVATE =
            "com.avat.eko.action.REACTIVATE_PROTECTION"
    }
}