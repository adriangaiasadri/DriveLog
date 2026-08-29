package com.example.drivelog.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [VehiculoEntity::class, GastoEntity::class],
    version = 8,
    exportSchema = false
)
abstract class DriveLogDatabase : RoomDatabase() {

    abstract fun vehiculoDao(): VehiculoDao
    abstract fun gastoDao(): GastoDao

    companion object {
        @Volatile
        private var INSTANCE: DriveLogDatabase? = null

        fun getDatabase(context: Context): DriveLogDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    DriveLogDatabase::class.java,
                    "drivelog_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}