
package com.example.laba_omr_3.data.model

data class RefuelingRecord(
    val id: Long,
    val stationName: String,
    val fuelType: FuelType,
    val liters: Double,
    val pricePerLiter: Double,
    val totalCost: Double
)
