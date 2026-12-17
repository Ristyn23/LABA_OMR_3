
package com.example.laba_omr_3.data.model

data class FuelStation(
    val name: String,
    val distance: String,
    val price92: Double,
    val price95: Double,
    val priceDiesel: Double
) {
    fun priceFor(fuelType: FuelType): Double {
        return when (fuelType) {
            FuelType.AI92 -> price92
            FuelType.AI95 -> price95
            FuelType.DIESEL -> priceDiesel
        }
    }
}
