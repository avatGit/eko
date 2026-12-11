package com.avat.eko.data.local

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import android.content.Context
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LocationDaoTest {

    private lateinit var database: EkoDatabase
    private lateinit var dao: LocationDao

    @Before
    fun createDatabase() {
        val context = ApplicationProvider.getApplicationContext<Context>()

        // Base en mémoire : elle est supprimée à la fin du test.
        database = Room.inMemoryDatabaseBuilder(
            context,
            EkoDatabase::class.java
        )
            .allowMainThreadQueries()
            .build()

        dao = database.locationDao()
    }

    @After
    fun closeDatabase() {
        database.close()
    }

    @Test
    fun insertAndReadLocation() = runBlocking {
        val sample = sampleAt(timestamp = 1_000L)

        dao.insert(sample)

        val locations = dao.observeAll().first()

        assertEquals(1, locations.size)
        assertEquals(1_000L, locations.first().timestamp)
        assertEquals(48.8566, locations.first().latitude, 0.0001)
    }

    @Test
    fun observeAllReturnsNewestLocationFirst() = runBlocking {
        dao.insert(sampleAt(timestamp = 1_000L))
        dao.insert(sampleAt(timestamp = 3_000L))
        dao.insert(sampleAt(timestamp = 2_000L))

        val locations = dao.observeAll().first()

        assertEquals(
            listOf(3_000L, 2_000L, 1_000L),
            locations.map { it.timestamp }
        )
    }

    @Test
    fun getLatestReturnsNewestLocation() = runBlocking {
        dao.insert(sampleAt(timestamp = 1_000L))
        dao.insert(sampleAt(timestamp = 4_000L))

        val latest = dao.getLatest()

        assertEquals(4_000L, latest?.timestamp)
    }

    @Test
    fun getLatestReturnsNullWhenDatabaseIsEmpty() = runBlocking {
        assertNull(dao.getLatest())
    }

    @Test
    fun deleteAllRemovesEveryLocation() = runBlocking {
        dao.insert(sampleAt(timestamp = 1_000L))
        dao.insert(sampleAt(timestamp = 2_000L))

        dao.deleteAll()

        assertEquals(0, dao.observeAll().first().size)
        assertNull(dao.getLatest())
    }

    private fun sampleAt(timestamp: Long) =
        LocationSampleEntity(
            timestamp = timestamp,
            latitude = 48.8566,
            longitude = 2.3522,
            accuracyMeters = 12f,
            source = "test",
            batteryLevelPercent = 85
        )
}