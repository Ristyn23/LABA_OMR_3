
package com.example.laba_omr_3.data.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "refuelings",
    foreignKeys = [
        ForeignKey(
            entity = FuelStationEntity::class,
            parentColumns = ["id"],
            childColumns = ["stationId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["stationId"])
    ]
)
data class RefuelingEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val stationId: Long,
    val fuelType: String,
    val liters: Double,
    val pricePerLiter: Double,
    val totalCost: Double,
    val createdAt: Long = System.currentTimeMillis()
)
