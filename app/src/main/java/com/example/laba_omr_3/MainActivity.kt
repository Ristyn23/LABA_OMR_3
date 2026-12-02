
package com.example.laba_omr_3

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {

    private lateinit var rgFuelType: RadioGroup
    private lateinit var stationsContainer: LinearLayout
    private lateinit var tvResult: TextView
    private lateinit var bottomNavigation: BottomNavigationView

    private val stations = FuelStationRepository.getStations()

    private var selectedStation: FuelStation? = null
    private var selectedFuelType = FuelType.AI92

    private val refuelingResults = mutableListOf<String>()

    private val fuelDetailsLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->

            if (result.resultCode == Activity.RESULT_OK) {
                val data = result.data

                val volume = data?.getDoubleExtra("returned_volume", 0.0) ?: 0.0
                val cost = data?.getDoubleExtra("returned_cost", 0.0) ?: 0.0
                val stationName = data?.getStringExtra("returned_station") ?: ""
                val fuelType = data?.getStringExtra("returned_fuel_type") ?: ""

                if (volume > 0 && cost > 0) {
                    val resultText = "$stationName — $fuelType — %.2f л — %.2f ₽".format(
                        volume,
                        cost
                    )

                    refuelingResults.add(resultText)
                    showRefuelingResults()

                    Toast.makeText(
                        this,
                        "Результат добавлен",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            selectedStation = null
            showStations()
            bottomNavigation.selectedItemId = R.id.nav_stations
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        rgFuelType = findViewById(R.id.rgFuelType)
        stationsContainer = findViewById(R.id.stationsContainer)
        tvResult = findViewById(R.id.tvResult)
        bottomNavigation = findViewById(R.id.bottomNavigation)

        setupFuelSelection()
        setupBottomNavigation()
        showStations()
        showRefuelingResults()
    }

    private fun setupFuelSelection() {
        rgFuelType.setOnCheckedChangeListener { _, checkedId ->

            selectedFuelType = when (checkedId) {
                R.id.rbAI92 -> FuelType.AI92
                R.id.rbAI95 -> FuelType.AI95
                R.id.rbDiesel -> FuelType.DIESEL
                else -> FuelType.AI92
            }

            selectedStation = null
            showStations()
        }
    }

    private fun setupBottomNavigation() {
        bottomNavigation.selectedItemId = R.id.nav_stations

        bottomNavigation.setOnItemSelectedListener { item ->

            when (item.itemId) {

                R.id.nav_stations -> {
                    selectedStation = null
                    showStations()
                    true
                }

                R.id.nav_history -> {
                    if (selectedStation != null) {
                        openFuelDetails(selectedStation!!)
                    } else {
                        Toast.makeText(
                            this,
                            "Сначала выберите АЗС",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                    false
                }

                else -> false
            }
        }
    }

    private fun showStations() {
        stationsContainer.removeAllViews()

        for (station in stations) {
            stationsContainer.addView(createStationCard(station))
        }
    }

    private fun createStationCard(station: FuelStation): LinearLayout {

        val isSelected = selectedStation == station

        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(16), dp(16), dp(16))

            background = GradientDrawable().apply {
                cornerRadius = dp(18).toFloat()
                setColor(
                    if (isSelected) Color.rgb(237, 230, 255)
                    else Color.WHITE
                )
                setStroke(
                    dp(2),
                    if (isSelected) Color.rgb(126, 87, 194)
                    else Color.rgb(225, 225, 225)
                )
            }

            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = dp(12)
            }
        }

        val nameText = TextView(this).apply {
            text = station.name
            textSize = 20f
            setTextColor(Color.BLACK)
        }

        val distanceText = TextView(this).apply {
            text = "Расстояние: ${station.distance}"
            textSize = 15f
            setTextColor(Color.DKGRAY)
            setPadding(0, dp(6), 0, dp(8))
        }

        val priceText = TextView(this).apply {
            text = "Цена: %.2f Руб./л".format(
                station.priceFor(selectedFuelType)
            )
            textSize = 17f
            setTextColor(Color.rgb(90, 60, 140))
        }

        val selectButton = Button(this).apply {
            text = if (isSelected) "Выбрана" else "Выбрать"
            setTextColor(Color.WHITE)

            background = GradientDrawable().apply {
                cornerRadius = dp(28).toFloat()
                setColor(Color.rgb(126, 87, 194))
            }

            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(50)
            ).apply {
                topMargin = dp(12)
            }

            setOnClickListener {

                if (selectedStation == station) {
                    selectedStation = null
                    showStations()
                } else {
                    selectedStation = station
                    showStations()
                    openFuelDetails(station)
                }
            }
        }

        card.addView(nameText)
        card.addView(distanceText)
        card.addView(priceText)
        card.addView(selectButton)

        return card
    }

    private fun openFuelDetails(station: FuelStation) {

        val intent = Intent(this, FuelDetailsActivity::class.java).apply {
            putExtra("station_name", station.name)
            putExtra("station_distance", station.distance)
            putExtra("fuel_type", selectedFuelType.name)
            putExtra("fuel_price", station.priceFor(selectedFuelType))
        }

        // Выбор сбрасывается при переходе к экрану заправки
        selectedStation = null

        fuelDetailsLauncher.launch(intent)
    }

    private fun showRefuelingResults() {

        if (refuelingResults.isEmpty()) {
            tvResult.text = "Результаты заправок пока отсутствуют"
            return
        }

        val resultText = StringBuilder()
        resultText.append("История заправок\n\n")

        refuelingResults.forEachIndexed { index, result ->
            resultText.append("${index + 1}. $result\n\n")
        }

        tvResult.text = resultText.toString()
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

