
package com.example.laba_omr_3.data.repository

import com.example.laba_omr_3.data.model.FuelStation

object FuelStationRepository {

    fun getStations(): List<FuelStation> {
        return listOf(
            FuelStation("АЗС Север", "1,2 км", 58.90, 60.20, 59.50),
            FuelStation("АЗС Авто", "2,4 км", 59.30, 60.50, 59.90),
            FuelStation("АЗС Премиум", "3,1 км", 60.10, 61.00, 60.40),
            FuelStation("АЗС Экспресс", "3,8 км", 57.90, 59.40, 58.80),
            FuelStation("АЗС Город", "4,5 км", 58.40, 60.00, 59.10),
            FuelStation("АЗС Трасса", "5,2 км", 57.60, 59.10, 58.50),
            FuelStation("АЗС Нефть", "6,0 км", 59.00, 60.60, 59.70),
            FuelStation("АЗС Вектор", "6,7 км", 58.20, 59.80, 58.90),
            FuelStation("АЗС Комфорт", "7,3 км", 60.00, 61.20, 60.50),
            FuelStation("АЗС Плюс", "8,1 км", 57.80, 59.30, 58.60)
        )
    }
}
