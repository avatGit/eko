package com.avat.eko.data.repository

import com.avat.eko.data.local.LocationDao
import com.avat.eko.data.local.LocationSampleEntity
import kotlinx.coroutines.flow.Flow

class EkoRepository(private val locationDao: LocationDao) {
    // L'historique reste ordonne du releve le plus recent au plus ancien
    fun observeAll(): Flow<List<LocationSampleEntity>> = locationDao.observeAll()

    suspend fun getLatest(): LocationSampleEntity? = locationDao.getLatest()

    suspend fun insert(sample: LocationSampleEntity){
        locationDao.insert(sample)
    }

    suspend fun deleteAll(){
        locationDao.deleteAll()
    }
}