package com.avat.eko.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import java.io.File
import java.util.UUID
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ProtectionSettingsStoreTest {

    @Test
    fun newStoreStartsWithProtectionDisabled() = runBlocking {
        val store = createStore(this)

        val settings = store.settings.first()

        assertFalse(settings.isProtectionActive)
        assertEquals(
            ProtectionMode.DISABLED_UNTIL_MANUAL_REACTIVATION,
            settings.mode
        )
        assertNull(settings.reactivationAtMillis)
    }

    @Test
    fun activateProtectionClearsDeactivationState() = runBlocking {
        val store = createStore(this)

        store.disableUntil(
            reactivationAtMillis = 20_000L,
            disabledSinceMillis = 10_000L
        )
        store.activateProtection()

        val settings = store.settings.first()

        assertTrue(settings.isProtectionActive)
        assertNull(settings.reactivationAtMillis)
        assertNull(settings.disabledSinceMillis)
        assertNull(settings.lastReminderAtMillis)
    }

    @Test
    fun disableUntilStoresReactivationAndStartTimes() = runBlocking {
        val store = createStore(this)

        store.disableUntil(
            reactivationAtMillis = 20_000L,
            disabledSinceMillis = 10_000L
        )

        val settings = store.settings.first()

        assertEquals(ProtectionMode.DISABLED_UNTIL_TIME, settings.mode)
        assertEquals(20_000L, settings.reactivationAtMillis)
        assertEquals(10_000L, settings.disabledSinceMillis)
    }

    @Test
    fun disableUntilManualClearsReactivationTime() = runBlocking {
        val store = createStore(this)

        store.disableUntil(
            reactivationAtMillis = 20_000L,
            disabledSinceMillis = 10_000L
        )
        store.disableUntilManualReactivation(disabledSinceMillis = 30_000L)

        val settings = store.settings.first()

        assertEquals(
            ProtectionMode.DISABLED_UNTIL_MANUAL_REACTIVATION,
            settings.mode
        )
        assertNull(settings.reactivationAtMillis)
        assertEquals(30_000L, settings.disabledSinceMillis)
    }

    @Test
    fun recordReminderSentStoresReminderTime() = runBlocking {
        val store = createStore(this)

        store.disableUntilManualReactivation(disabledSinceMillis = 10_000L)
        store.recordReminderSent(reminderAtMillis = 50_000L)

        val settings = store.settings.first()

        assertEquals(50_000L, settings.lastReminderAtMillis)
    }

    private fun createStore(
        scope: kotlinx.coroutines.CoroutineScope
    ): ProtectionSettingsStore {
        val context = ApplicationProvider.getApplicationContext<Context>()

        // Chaque test reçoit son propre fichier temporaire.
        val testFile = File(
            context.cacheDir,
            "eko-test-${UUID.randomUUID()}.preferences_pb"
        )

        val dataStore: DataStore<Preferences> =
            PreferenceDataStoreFactory.create(
                scope = scope,
                produceFile = { testFile }
            )

        return ProtectionSettingsStore(dataStore)
    }
}