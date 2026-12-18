
package com.example.laba_omr_3.data.repository

import android.content.Context
import com.example.laba_omr_3.data.database.AppDatabase
import com.example.laba_omr_3.data.database.FuelStationSeeder
import com.example.laba_omr_3.data.database.entity.RefuelingEntity
import com.example.laba_omr_3.data.model.FuelStation
import com.example.laba_omr_3.data.model.FuelType
import com.example.laba_omr_3.data.model.RefuelingRecord
import java.util.Locale

class RoomRefuelingRepository(context: Context) {

    private val database = AppDatabase.getDatabase(context)

    private val stationDao = database.fuelStationDao()
    private val refuelingDao = database.refuelingDao()

    suspend fun initializeStations() {
        if (stationDao.getCount() > 0) return

        stationDao.insertAll(
            FuelStationSeeder.getInitialStations()
        )
    }

    suspend fun getStations(): List<FuelStation> {
        initializeStations()

        return stationDao.getAll().map { station ->
            FuelStation(
                name = station.name,
                distance = String.format(
                    Locale.getDefault(),
                    "%.1f км",
                    station.distance
                ),
                price92 = station.price92,
                price95 = station.price95,
                priceDiesel = station.priceDiesel
            )
        }
    }

    suspend fun getAll(): List<RefuelingRecord> {
        val entities = refuelingDao.getAll()

        return entities.mapNotNull { entity ->
            val station = stationDao.getById(entity.stationId)
                ?: return@mapNotNull null

            RefuelingRecord(
                id = entity.id,
                stationName = station.name,
                fuelType = FuelType.valueOf(entity.fuelType),
                liters = entity.liters,
                pricePerLiter = entity.pricePerLiter,
                totalCost = entity.totalCost
            )
        }
    }

    suspend fun add(
        stationName: String,
        fuelType: FuelType,
        liters: Double,
        pricePerLiter: Double
    ): RefuelingRecord {
        val station = stationDao.getByName(stationName)
            ?: throw IllegalArgumentException("АЗС не найдена")

        val entity = RefuelingEntity(
            stationId = station.id,
            fuelType = fuelType.name,
            liters = liters,
            pricePerLiter = pricePerLiter,
            totalCost = liters * pricePerLiter
        )

        val id = refuelingDao.insert(entity)

        return RefuelingRecord(
            id = id,
            stationName = station.name,
            fuelType = fuelType,
            liters = liters,
            pricePerLiter = pricePerLiter,
            totalCost = entity.totalCost
        )
    }

    suspend fun update(
        id: Long,
        stationName: String,
        fuelType: FuelType,
        liters: Double,
        pricePerLiter: Double
    ): Boolean {
        val existing = refuelingDao.getById(id) ?: return false

        val station = stationDao.getByName(stationName)
            ?: return false

        val updated = existing.copy(
            stationId = station.id,
            fuelType = fuelType.name,
            liters = liters,
            pricePerLiter = pricePerLiter,
            totalCost = liters * pricePerLiter
        )

        return refuelingDao.update(updated) > 0
    }

    suspend fun delete(id: Long): Boolean {
        return refuelingDao.deleteById(id) > 0
    }

    suspend fun deleteAll() {
        refuelingDao.deleteAll()
    }
}
