
package com.example.laba_omr_3.data.database

import com.example.laba_omr_3.data.database.entity.FuelStationEntity

object FuelStationSeeder {

    fun getInitialStations(): List<FuelStationEntity> {
        return listOf(
            FuelStationEntity(
                name = "АЗС Север",
                distance = 1.2,
                price92 = 58.90,
                price95 = 60.20,
                priceDiesel = 59.50
            ),
            FuelStationEntity(
                name = "АЗС Авто",
                distance = 2.4,
                price92 = 59.30,
                price95 = 60.50,
                priceDiesel = 59.90
            ),
            FuelStationEntity(
                name = "АЗС Премиум",
                distance = 3.1,
                price92 = 60.10,
                price95 = 61.00,
                priceDiesel = 60.40
            ),
            FuelStationEntity(
                name = "АЗС Экспресс",
                distance = 3.8,
                price92 = 57.90,
                price95 = 59.40,
                priceDiesel = 58.80
            ),
            FuelStationEntity(
                name = "АЗС Город",
                distance = 4.5,
                price92 = 58.40,
                price95 = 60.00,
                priceDiesel = 59.10
            ),
            FuelStationEntity(
                name = "АЗС Трасса",
                distance = 5.2,
                price92 = 57.60,
                price95 = 59.10,
                priceDiesel = 58.50
            ),
            FuelStationEntity(
                name = "АЗС Нефть",
                distance = 6.0,
                price92 = 59.00,
                price95 = 60.60,
                priceDiesel = 59.70
            ),
            FuelStationEntity(
                name = "АЗС Вектор",
                distance = 6.7,
                price92 = 58.20,
                price95 = 59.80,
                priceDiesel = 58.90
            ),
            FuelStationEntity(
                name = "АЗС Комфорт",
                distance = 7.3,
                price92 = 60.00,
                price95 = 61.20,
                priceDiesel = 60.50
            ),
            FuelStationEntity(
                name = "АЗС Плюс",
                distance = 8.1,
                price92 = 57.80,
                price95 = 59.30,
                priceDiesel = 58.60
            )
        )
    }
}
