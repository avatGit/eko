package com.avat.eko.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [LocationSampleEntity::class],
    version = 1,
    exportSchema = false
)
abstract class EkoDatabase : RoomDatabase() {
    abstract fun locationDao(): LocationDao

    companion object{
        @Volatile
        private var INSTANCE: EkoDatabase? = null

        fun getDatabase(context: Context): EkoDatabase{
            // Reutilise la base si elle est deja cree
            return INSTANCE ?: synchronized(this){
                // Verifie une seconde fois apres avoir obtenu le verrou
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    EkoDatabase::class.java,
                    "eko_database"
                ).build().also { database ->
                    INSTANCE = database
                }
            }
        }
    }
}