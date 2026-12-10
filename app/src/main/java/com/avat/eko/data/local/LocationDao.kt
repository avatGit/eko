package com.avat.eko.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface LocationDao {
    // Insère un relevé. Room génère son identifiant automatiquement
    @Insert
    suspend fun insert(sample: LocationSampleEntity)

    // Room émet une nouvelle liste dès que l'historique change
    @Query("SELECT * FROM location_samples ORDER BY timestamp DESC, id DESC")
    fun observeAll(): Flow<List<LocationSampleEntity>>

    // Renvoie le relevé le plus récent, ou null si l'historique est vide
    @Query("SELECT * FROM location_samples ORDER BY timestamp DESC, id DESC LIMIT 1")
    suspend fun getLatest(): LocationSampleEntity?

    // Supprime tous les relevés
    @Query("DELETE FROM location_samples")
    suspend fun deleteAll()
}
