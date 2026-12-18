
package com.example.laba_omr_3.data.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "fuel_stations")
data class FuelStationEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val distance: Double,
    val price92: Double,
    val price95: Double,
    val priceDiesel: Double
)
