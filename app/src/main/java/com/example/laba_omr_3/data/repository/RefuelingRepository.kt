
package com.example.laba_omr_3.data.repository

import com.example.laba_omr_3.data.model.FuelType
import com.example.laba_omr_3.data.model.RefuelingRecord

object RefuelingRepository {

    private val records = mutableListOf<RefuelingRecord>()
    private var nextId = 1L

    fun getAll(): List<RefuelingRecord> {
        return records.toList()
    }

    fun add(
        stationName: String,
        fuelType: FuelType,
        liters: Double,
        pricePerLiter: Double
    ): RefuelingRecord {
        val record = RefuelingRecord(
            id = nextId++,
            stationName = stationName,
            fuelType = fuelType,
            liters = liters,
            pricePerLiter = pricePerLiter,
            totalCost = liters * pricePerLiter
        )

        records.add(record)
        return record
    }

    fun update(
        id: Long,
        stationName: String,
        fuelType: FuelType,
        liters: Double,
        pricePerLiter: Double
    ): Boolean {
        val index = records.indexOfFirst { it.id == id }

        if (index == -1) {
            return false
        }

        records[index] = RefuelingRecord(
            id = id,
            stationName = stationName,
            fuelType = fuelType,
            liters = liters,
            pricePerLiter = pricePerLiter,
            totalCost = liters * pricePerLiter
        )

        return true
    }

    fun delete(id: Long): Boolean {
        return records.removeAll { it.id == id }
    }
}
