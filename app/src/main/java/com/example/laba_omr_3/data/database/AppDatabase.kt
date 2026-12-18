
package com.example.laba_omr_3.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.laba_omr_3.data.database.dao.FuelStationDao
import com.example.laba_omr_3.data.database.dao.RefuelingDao
import com.example.laba_omr_3.data.database.entity.FuelStationEntity
import com.example.laba_omr_3.data.database.entity.RefuelingEntity

@Database(
    entities = [
        FuelStationEntity::class,
        RefuelingEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun fuelStationDao(): FuelStationDao

    abstract fun refuelingDao(): RefuelingDao

    companion object {

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "smart_refueling_database"
                ).build()

                INSTANCE = instance
                instance
            }
        }
    }
}
