
package com.example.laba_omr_3

import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.RadioGroup
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var rgFuelType: RadioGroup
    private lateinit var stationsContainer: LinearLayout

    private val stations = FuelStationRepository.getStations()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        rgFuelType = findViewById(R.id.rgFuelType)
        stationsContainer = findViewById(R.id.stationsContainer)

        showStations(FuelType.AI92)

        rgFuelType.setOnCheckedChangeListener { _, checkedId ->
            val fuelType = when (checkedId) {
                R.id.rbAI92 -> FuelType.AI92
                R.id.rbAI95 -> FuelType.AI95
                R.id.rbDiesel -> FuelType.DIESEL
                else -> FuelType.AI92
            }

            showStations(fuelType)
        }
    }

    private fun showStations(fuelType: FuelType) {
        stationsContainer.removeAllViews()

        stations.forEach { station ->
            stationsContainer.addView(createStationCard(station, fuelType))
        }
    }

    private fun createStationCard(
        station: FuelStation,
        fuelType: FuelType
    ): View {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(14), dp(16), dp(14))
            setBackgroundColor(Color.rgb(245, 245, 245))
        }

        val name = TextView(this).apply {
            text = station.name
            textSize = 18f
            setTextColor(Color.BLACK)
            typeface = Typeface.DEFAULT_BOLD
        }

        val distance = TextView(this).apply {
            text = station.distance
            textSize = 14f
            setTextColor(Color.DKGRAY)
        }

        val price = TextView(this).apply {
            text = formatPrice(station.priceFor(fuelType))
            textSize = 20f
            setTextColor(Color.rgb(35, 120, 65))
            typeface = Typeface.DEFAULT_BOLD
        }

        card.addView(name)
        card.addView(distance)
        card.addView(price)

        val params = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        params.setMargins(0, 0, 0, dp(12))

        card.layoutParams = params

        return card
    }

    private fun formatPrice(price: Double): String {
        return String.format(Locale("ru", "RU"), "%.2f руб./л", price)
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }
}

enum class FuelType {
    AI92,
    AI95,
    DIESEL
}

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
