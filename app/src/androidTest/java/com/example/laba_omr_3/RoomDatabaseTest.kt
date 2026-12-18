
package com.example.laba_omr_3

import android.database.sqlite.SQLiteConstraintException
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.laba_omr_3.data.database.AppDatabase
import com.example.laba_omr_3.data.database.FuelStationSeeder
import com.example.laba_omr_3.data.database.dao.FuelStationDao
import com.example.laba_omr_3.data.database.dao.RefuelingDao
import com.example.laba_omr_3.data.database.entity.FuelStationEntity
import com.example.laba_omr_3.data.database.entity.RefuelingEntity
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RoomDatabaseTest {

    private lateinit var database: AppDatabase

    private lateinit var stationDao:
            FuelStationDao

    private lateinit var refuelingDao:
            RefuelingDao

    @Before
    fun createDatabase() {
        val context = InstrumentationRegistry
            .getInstrumentation()
            .targetContext

        database = Room.inMemoryDatabaseBuilder(
            context,
            AppDatabase::class.java
        )
            .allowMainThreadQueries()
            .build()

        stationDao = database.fuelStationDao()
        refuelingDao = database.refuelingDao()
    }

    @After
    fun closeDatabase() {
        database.close()
    }

    @Test
    fun seedStationsTest() = runBlocking {
        val stations = FuelStationSeeder.getInitialStations()

        stationDao.insertAll(stations)

        assertEquals(10, stationDao.getCount())
    }

    @Test
    fun findStationByNameTest() = runBlocking {
        stationDao.insertAll(
            listOf(createStation())
        )

        val station = stationDao.getByName("АЗС Север")

        assertNotNull(station)
        assertEquals("АЗС Север", station?.name)
        assertEquals(1.2, station?.distance ?: 0.0, 0.001)
    }

    @Test
    fun insertAndReadRefuelingTest() = runBlocking {
        val stationId = insertStation()

        val id = refuelingDao.insert(
            RefuelingEntity(
                stationId = stationId,
                fuelType = "AI92",
                liters = 30.0,
                pricePerLiter = 58.90,
                totalCost = 1767.0
            )
        )

        val record = refuelingDao.getById(id)

        assertNotNull(record)
        assertEquals(30.0, record?.liters ?: 0.0, 0.001)
        assertEquals(1767.0, record?.totalCost ?: 0.0, 0.001)
        assertEquals("AI92", record?.fuelType)
    }

    @Test
    fun updateRefuelingTest() = runBlocking {
        val stationId = insertStation()

        val id = refuelingDao.insert(
            RefuelingEntity(
                stationId = stationId,
                fuelType = "AI92",
                liters = 30.0,
                pricePerLiter = 58.90,
                totalCost = 1767.0
            )
        )

        val record = refuelingDao.getById(id)

        assertNotNull(record)

        val updated = record!!.copy(
            fuelType = "AI95",
            liters = 40.0,
            pricePerLiter = 60.20,
            totalCost = 2408.0
        )

        val affectedRows = refuelingDao.update(updated)
        val result = refuelingDao.getById(id)

        assertEquals(1, affectedRows)
        assertEquals("AI95", result?.fuelType)
        assertEquals(40.0, result?.liters ?: 0.0, 0.001)
        assertEquals(2408.0, result?.totalCost ?: 0.0, 0.001)
    }

    @Test
    fun deleteRefuelingTest() = runBlocking {
        val stationId = insertStation()

        val id = refuelingDao.insert(
            RefuelingEntity(
                stationId = stationId,
                fuelType = "AI92",
                liters = 20.0,
                pricePerLiter = 58.90,
                totalCost = 1178.0
            )
        )

        val deletedRows = refuelingDao.deleteById(id)
        val result = refuelingDao.getById(id)

        assertEquals(1, deletedRows)
        assertNull(result)
        assertEquals(0, refuelingDao.getCount())
    }

    @Test
    fun deleteAllRefuelingsTest() = runBlocking {
        val stationId = insertStation()

        refuelingDao.insert(
            RefuelingEntity(
                stationId = stationId,
                fuelType = "AI92",
                liters = 20.0,
                pricePerLiter = 58.90,
                totalCost = 1178.0
            )
        )

        refuelingDao.insert(
            RefuelingEntity(
                stationId = stationId,
                fuelType = "AI95",
                liters = 30.0,
                pricePerLiter = 60.20,
                totalCost = 1806.0
            )
        )

        refuelingDao.deleteAll()

        assertEquals(0, refuelingDao.getCount())
    }

    @Test
    fun foreignKeyConstraintTest() = runBlocking {
        try {
            refuelingDao.insert(
                RefuelingEntity(
                    stationId = 9999L,
                    fuelType = "AI92",
                    liters = 20.0,
                    pricePerLiter = 58.90,
                    totalCost = 1178.0
                )
            )

            throw AssertionError(
                "Запись без существующей АЗС не должна добавляться"
            )

        } catch (_: SQLiteConstraintException) {
        }

        assertEquals(0, refuelingDao.getCount())
    }

    private suspend fun insertStation(): Long {
        return stationDao.insertAll(
            listOf(createStation())
        ).first()
    }

    private fun createStation(): FuelStationEntity {
        return FuelStationEntity(
            name = "АЗС Север",
            distance = 1.2,
            price92 = 58.90,
            price95 = 60.20,
            priceDiesel = 59.50
        )
    }
}
