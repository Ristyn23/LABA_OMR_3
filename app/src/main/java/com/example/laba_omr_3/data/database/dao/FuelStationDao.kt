
package com.example.laba_omr_3.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.laba_omr_3.data.database.entity.FuelStationEntity

@Dao
interface FuelStationDao {

    @Query("SELECT * FROM fuel_stations ORDER BY id ASC")
    suspend fun getAll(): List<FuelStationEntity>

    @Query("SELECT * FROM fuel_stations WHERE id = :stationId LIMIT 1")
    suspend fun getById(stationId: Long): FuelStationEntity?

    @Query("SELECT * FROM fuel_stations WHERE name = :stationName LIMIT 1")
    suspend fun getByName(stationName: String): FuelStationEntity?

    @Query("SELECT COUNT(*) FROM fuel_stations")
    suspend fun getCount(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(stations: List<FuelStationEntity>): List<Long>
}
