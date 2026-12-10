package com.avat.eko.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Un relever local de position enregistrer par EKO
 *
 * Chaque instance correspond a une ligne dans la table Room
 */

@Entity(tableName = "location_samples")
data class LocationSampleEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    // Heure du releve en milliseconds depuis le 1er Janvier 1970(UTC)
    val timestamp: Long,

    val latitude: Double,
    val longitude: Double,

    // Rayon d'incertitude estime par Android, en metre
    val accuracyMeters: Float?,

    // Nom du fournisseur si disponible : GPS, reseau, fournisseur fusionne, etc.
    val source: String?,

    // Pourcentage de batterie au moment du releve, ou null s'il est indisponible
    val batteryLevelPercent: Int?
)