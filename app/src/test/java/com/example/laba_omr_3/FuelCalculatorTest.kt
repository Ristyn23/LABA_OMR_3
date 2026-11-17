package com.example.laba_omr_3

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class FuelCalculatorTest {

    private val sampleRecords = listOf(
        FuelRecord("01.11.2026", "АИ-95", 40.0, 2400.0, 10000),
        FuelRecord("05.11.2026", "АИ-95", 45.0, 2700.0, 10400),
        FuelRecord("10.11.2026", "ДТ", 50.0, 3000.0, 10900)
    )

    @Test
    fun calculateTotalCost_validData() {
        assertEquals(8100.0, calculateTotalCost(sampleRecords), 0.001)
    }

    @Test
    fun calculateTotalCost_emptyList() {
        assertEquals(0.0, calculateTotalCost(emptyList()), 0.001)
    }

    @Test
    fun calculateAverageConsumption_validData() {
        // 135 л / 900 км * 100 = 15.0
        val result = calculateAverageConsumption(sampleRecords)
        assertNotNull(result)
        assertEquals(15.0, result!!, 0.001)
    }

    @Test
    fun calculateAverageConsumption_singleRecord() {
        assertNull(calculateAverageConsumption(
            listOf(FuelRecord("01.11.2026", "АИ-95", 40.0, 2400.0, 10000))
        ))
    }

    @Test
    fun calculateAverageConsumption_zeroDelta() {
        assertNull(calculateAverageConsumption(listOf(
            FuelRecord("01.11.2026", "АИ-95", 40.0, 2400.0, 10000),
            FuelRecord("05.11.2026", "АИ-95", 45.0, 2700.0, 10000)
        )))
    }
}