package com.avat.eko.data.scheduling

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.avat.eko.data.preferences.ProtectionMode
import com.avat.eko.data.preferences.ProtectionSettingsStore
import com.avat.eko.location.LocationTrackingService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class ProtectionReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            ACTION_REMINDER -> handleReminder(context)
            ACTION_REACTIVATE -> reactivate(context)
            ACTION_SNOOZE -> snooze(context)
        }
    }

    private fun handleReminder(context: Context) {
        val pendingResult = goAsync()

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val store = ProtectionSettingsStore(context)
                val settings = store.settings.first()

                if (settings.mode !=
                    ProtectionMode.DISABLED_UNTIL_MANUAL_REACTIVATION
                ) {
                    return@launch
                }

                val disabledSince = settings.disabledSinceMillis
                    ?: return@launch

                val now = System.currentTimeMillis()
                val nextReminderAt = settings.lastReminderAtMillis
                    ?.plus(REMINDER_INTERVAL_MILLIS)
                    ?: disabledSince + FIRST_REMINDER_DELAY_MILLIS

                if (now < nextReminderAt) {
                    ProtectionReminderScheduler.schedule(
                        context,
                        nextReminderAt
                    )
                    return@launch
                }

                store.recordReminderSent(now)
                showReminderNotification(context)

                ProtectionReminderScheduler.schedule(
                    context,
                    now + REMINDER_INTERVAL_MILLIS
                )
            } finally {
                pendingResult.finish()
            }
        }
    }

    private fun reactivate(context: Context) {
        val pendingResult = goAsync()

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val store = ProtectionSettingsStore(context)
                val settings = store.settings.first()

                if (settings.mode ==
                    ProtectionMode.DISABLED_UNTIL_MANUAL_REACTIVATION
                ) {
                    ProtectionReminderScheduler.cancel(context)
                    store.activateProtection()
                    NotificationManagerCompat.from(context)
                        .cancel(NOTIFICATION_ID)

                    val serviceIntent =
                        Intent(context, LocationTrackingService::class.java)
                            .setAction(LocationTrackingService.ACTION_START)

                    ContextCompat.startForegroundService(
                        context,
                        serviceIntent
                    )
                }
            } catch (_: SecurityException) {
                // Le système peut refuser le service si une autorisation manque.
            } finally {
                pendingResult.finish()
            }
        }
    }

    private fun snooze(context: Context) {
        val pendingResult = goAsync()

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val settings =
                    ProtectionSettingsStore(context).settings.first()

                if (settings.mode ==
                    ProtectionMode.DISABLED_UNTIL_MANUAL_REACTIVATION
                ) {
                    ProtectionReminderScheduler.schedule(
                        context,
                        System.currentTimeMillis() + REMINDER_INTERVAL_MILLIS
                    )
                    NotificationManagerCompat.from(context)
                        .cancel(NOTIFICATION_ID)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    private fun showReminderNotification(context: Context) {
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        createNotificationChannel(context)

        val reactivateIntent = actionPendingIntent(
            context,
            ACTION_REACTIVATE,
            REACTIVATE_REQUEST_CODE
        )

        val snoozeIntent = actionPendingIntent(
            context,
            ACTION_SNOOZE,
            SNOOZE_REQUEST_CODE
        )

        val notification = NotificationCompat.Builder(
            context,
            CHANNEL_ID
        )
            .setSmallIcon(android.R.drawable.ic_menu_mylocation)
            .setContentTitle("EKO — suivi désactivé")
            .setContentText("Le suivi est toujours désactivé.")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .addAction(
                0,
                "Réactiver",
                reactivateIntent
            )
            .addAction(
                0,
                "Reporter de 24 h",
                snoozeIntent
            )
            .build()

        NotificationManagerCompat.from(context)
            .notify(NOTIFICATION_ID, notification)
    }

    private fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Rappels EKO",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Rappels lorsque le suivi reste désactivé."
            }

            val manager =
                context.getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    private fun actionPendingIntent(
        context: Context,
        action: String,
        requestCode: Int
    ): PendingIntent {
        val intent = Intent(
            context,
            ProtectionReminderReceiver::class.java
        ).setAction(action)

        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    companion object {
        const val ACTION_REMINDER =
            "com.avat.eko.action.PROTECTION_REMINDER"

        const val ACTION_REACTIVATE =
            "com.avat.eko.action.REACTIVATE_FROM_REMINDER"

        const val ACTION_SNOOZE =
            "com.avat.eko.action.SNOOZE_PROTECTION_REMINDER"

        private const val CHANNEL_ID = "eko_protection_reminders"
        private const val NOTIFICATION_ID = 2001
        private const val REACTIVATE_REQUEST_CODE = 7003
        private const val SNOOZE_REQUEST_CODE = 7004
        private const val FIRST_REMINDER_DELAY_MILLIS =
            12 * 60 * 60 * 1000L
        private const val REMINDER_INTERVAL_MILLIS =
            24 * 60 * 60 * 1000L
    }
}