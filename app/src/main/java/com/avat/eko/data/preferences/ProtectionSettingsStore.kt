package com.avat.eko.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

// Déclaré une seule fois au niveau du fichier :
// tous les appels pour ce nom partagent la même instance.
private val Context.protectionDataStore: DataStore<Preferences> by
preferencesDataStore(name = "eko_protection_settings")

enum class ProtectionMode {
    ACTIVE,
    DISABLED_UNTIL_TIME,
    DISABLED_UNTIL_MANUAL_REACTIVATION
}

data class ProtectionSettings(
    val mode: ProtectionMode = ProtectionMode.DISABLED_UNTIL_MANUAL_REACTIVATION,
    val reactivationAtMillis: Long? = null,
    val disabledSinceMillis: Long? = null,
    val lastReminderAtMillis: Long? = null
) {
    val isProtectionActive: Boolean
        get() = mode == ProtectionMode.ACTIVE
}

class ProtectionSettingsStore(
    private val dataStore: DataStore<Preferences>
) {
    constructor(context: Context): this(
        context.applicationContext.protectionDataStore
    )
    val settings: Flow<ProtectionSettings> =
        dataStore.data
            .catch { error ->
                if (error is IOException) {
                    // En cas d'erreur de lecture, expose les valeurs par défaut.
                    emit(emptyPreferences())
                } else {
                    throw error
                }
            }
            .map { preferences ->
                val storedMode = preferences[MODE_KEY]
                val mode = ProtectionMode.entries
                    .firstOrNull { it.name == storedMode }
                // Valeur de repli prudente : protection inactive.
                    ?: ProtectionMode.DISABLED_UNTIL_MANUAL_REACTIVATION

                ProtectionSettings(
                    mode = mode,
                    reactivationAtMillis = preferences[REACTIVATION_AT_KEY],
                    disabledSinceMillis = preferences[DISABLED_SINCE_KEY],
                    lastReminderAtMillis = preferences[LAST_REMINDER_AT_KEY]
                )
            }

    suspend fun activateProtection() {
        dataStore.edit { preferences ->
            preferences[MODE_KEY] = ProtectionMode.ACTIVE.name
            preferences.remove(REACTIVATION_AT_KEY)
            preferences.remove(DISABLED_SINCE_KEY)
            preferences.remove(LAST_REMINDER_AT_KEY)
        }
    }

    suspend fun disableUntilManualReactivation(disabledSinceMillis: Long) {
        dataStore.edit { preferences ->
            preferences[MODE_KEY] =
                ProtectionMode.DISABLED_UNTIL_MANUAL_REACTIVATION.name

            preferences.remove(REACTIVATION_AT_KEY)
            preferences[DISABLED_SINCE_KEY] = disabledSinceMillis
            preferences.remove(LAST_REMINDER_AT_KEY)
        }
    }

    suspend fun disableUntil(
        reactivationAtMillis: Long,
        disabledSinceMillis: Long
    ) {
        dataStore.edit { preferences ->
            preferences[MODE_KEY] = ProtectionMode.DISABLED_UNTIL_TIME.name
            preferences[REACTIVATION_AT_KEY] = reactivationAtMillis
            preferences[DISABLED_SINCE_KEY] = disabledSinceMillis
            preferences.remove(LAST_REMINDER_AT_KEY)
        }
    }

    suspend fun recordReminderSent(reminderAtMillis: Long) {
        dataStore.edit { preferences ->
            preferences[LAST_REMINDER_AT_KEY] = reminderAtMillis
        }
    }

    private companion object {
        val MODE_KEY = stringPreferencesKey("protection_mode")
        val REACTIVATION_AT_KEY = longPreferencesKey("reactivation_at_millis")
        val DISABLED_SINCE_KEY = longPreferencesKey("disabled_since_millis")
        val LAST_REMINDER_AT_KEY = longPreferencesKey("last_reminder_at_millis")
    }
}