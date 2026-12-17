
package com.example.laba_omr_3

import com.example.laba_omr_3.data.model.FuelType
import com.example.laba_omr_3.data.repository.FuelStationRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FuelStationTest {

    private val stations = FuelStationRepository.getStations()

    @Test
    fun stationsCountTest() {
        assertEquals(10, stations.size)
    }

    @Test
    fun stationNamesNotEmptyTest() {
        stations.forEach {
            assertTrue(it.name.isNotBlank())
        }
    }

    @Test
    fun stationDistancesNotEmptyTest() {
        stations.forEach {
            assertTrue(it.distance.isNotBlank())
        }
    }

    @Test
    fun fuelPricesPositiveTest() {
        stations.forEach {
            assertTrue(it.price92 > 0)
            assertTrue(it.price95 > 0)
            assertTrue(it.priceDiesel > 0)
        }
    }

    @Test
    fun ai92PriceSelectionTest() {
        val station = stations.first()
        assertEquals(58.90, station.priceFor(FuelType.AI92), 0.001)
    }

    @Test
    fun ai95PriceSelectionTest() {
        val station = stations.first()
        assertEquals(60.20, station.priceFor(FuelType.AI95), 0.001)
    }

    @Test
    fun dieselPriceSelectionTest() {
        val station = stations.first()
        assertEquals(59.50, station.priceFor(FuelType.DIESEL), 0.001)
    }
}
