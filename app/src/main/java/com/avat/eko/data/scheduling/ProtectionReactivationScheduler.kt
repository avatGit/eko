package com.avat.eko.data.scheduling

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent

object ProtectionReactivationScheduler {
    private const val REQUEST_CODE = 7001
    private const val EXTRA_REACTIVATION_AT = "reactivation_at_millis"

    fun schedule(context: Context, reactivationAtMillis: Long): Boolean {
        val alarmManager =
            context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        if (android.os.Build.VERSION.SDK_INT >= 31 &&
            !alarmManager.canScheduleExactAlarms()
        ) {
            return false
        }

        val pendingIntent = createPendingIntent(
            context = context,
            reactivationAtMillis = reactivationAtMillis
        )

        alarmManager.setExactAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            reactivationAtMillis,
            pendingIntent
        )

        return true
    }

    fun cancel(context: Context) {
        val alarmManager =
            context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        alarmManager.cancel(
            createPendingIntent(context, reactivationAtMillis = null)
        )
    }

    internal fun createPendingIntent(
        context: Context,
        reactivationAtMillis: Long?
    ): PendingIntent {
        val intent = Intent(context, ProtectionReactivationReceiver::class.java)
            .setAction(ProtectionReactivationReceiver.ACTION_REACTIVATE)

        if (reactivationAtMillis != null) {
            intent.putExtra(EXTRA_REACTIVATION_AT, reactivationAtMillis)
        }

        return PendingIntent.getBroadcast(
            context,
            REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    internal fun requestedTime(intent: Intent): Long? =
        intent.getLongExtra(EXTRA_REACTIVATION_AT, -1L)
            .takeIf { it >= 0L }
}