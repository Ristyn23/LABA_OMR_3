
package com.example.laba_omr_3

import com.example.laba_omr_3.data.database.FuelStationSeeder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FuelStationTest {

    private val stations = FuelStationSeeder.getInitialStations()

    @Test
    fun stationsCountTest() {
        assertEquals(10, stations.size)
    }

    @Test
    fun stationNamesNotEmptyTest() {
        stations.forEach {
            assertFalse(it.name.isBlank())
        }
    }

    @Test
    fun stationNamesUniqueTest() {
        assertEquals(
            stations.size,
            stations.map { it.name }.toSet().size
        )
    }

    @Test
    fun stationDistancesPositiveTest() {
        stations.forEach {
            assertTrue(it.distance > 0)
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
    fun firstStationPricesTest() {
        val station = stations.first()

        assertEquals(58.90, station.price92, 0.001)
        assertEquals(60.20, station.price95, 0.001)
        assertEquals(59.50, station.priceDiesel, 0.001)
    }

    @Test
    fun stationsHaveDifferentDistancesTest() {
        val distances = stations.map { it.distance }.toSet()

        assertEquals(stations.size, distances.size)
    }
}
