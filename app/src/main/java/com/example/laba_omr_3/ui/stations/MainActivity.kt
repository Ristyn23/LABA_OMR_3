
package com.example.laba_omr_3.ui.stations

import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.laba_omr_3.R
import com.example.laba_omr_3.data.model.FuelStation
import com.example.laba_omr_3.data.model.FuelType
import com.example.laba_omr_3.data.repository.RoomRefuelingRepository
import com.example.laba_omr_3.ui.history.HistoryActivity
import com.example.laba_omr_3.ui.refueling.FuelDetailsActivity
import com.example.laba_omr_3.ui.storage.StorageActivity
import com.google.android.material.bottomnavigation.BottomNavigationView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {

    private lateinit var rgFuelType: RadioGroup
    private lateinit var stationsContainer: LinearLayout
    private lateinit var bottomNavigation: BottomNavigationView
    private lateinit var repository: RoomRefuelingRepository

    private var stations = emptyList<FuelStation>()

    private var selectedStation: FuelStation? = null
    private var selectedFuelType = FuelType.AI92

    private val fuelDetailsLauncher =
        registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->

            if (result.resultCode == RESULT_OK) {
                val data = result.data

                val volume = data?.getDoubleExtra(
                    "returned_volume",
                    0.0
                ) ?: 0.0

                val cost = data?.getDoubleExtra(
                    "returned_cost",
                    0.0
                ) ?: 0.0

                val stationName = data?.getStringExtra(
                    "returned_station"
                ) ?: ""

                val fuelTypeName = data?.getStringExtra(
                    "returned_fuel_type"
                ) ?: ""

                if (volume > 0 && cost > 0 && stationName.isNotBlank()) {

                    val fuelType = when (fuelTypeName) {
                        "АИ-92" -> FuelType.AI92
                        "АИ-95" -> FuelType.AI95
                        "Дизель" -> FuelType.DIESEL
                        else -> null
                    }

                    if (fuelType != null) {
                        val pricePerLiter = cost / volume

                        lifecycleScope.launch {
                            try {
                                withContext(Dispatchers.IO) {
                                    repository.add(
                                        stationName = stationName,
                                        fuelType = fuelType,
                                        liters = volume,
                                        pricePerLiter = pricePerLiter
                                    )
                                }

                                Toast.makeText(
                                    this@MainActivity,
                                    "Результат сохранён в историю",
                                    Toast.LENGTH_SHORT
                                ).show()

                            } catch (e: Exception) {
                                Toast.makeText(
                                    this@MainActivity,
                                    "Ошибка сохранения: ${e.message}",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        }
                    }
                }
            }

            selectedStation = null
            showStations()
            bottomNavigation.selectedItemId = R.id.nav_stations
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        repository = RoomRefuelingRepository(applicationContext)

        rgFuelType = findViewById(R.id.rgFuelType)
        stationsContainer = findViewById(R.id.stationsContainer)
        bottomNavigation = findViewById(R.id.bottomNavigation)

        setupFuelSelection()
        setupBottomNavigation()
        loadStations()
    }

    private fun loadStations() {
        lifecycleScope.launch {
            try {
                stations = withContext(Dispatchers.IO) {
                    repository.getStations()
                }

                showStations()

            } catch (e: Exception) {
                Toast.makeText(
                    this@MainActivity,
                    "Ошибка загрузки АЗС: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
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

                R.id.nav_selectedstation -> {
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

                R.id.nav_history -> {
                    startActivity(
                        Intent(this, HistoryActivity::class.java)
                    )
                    true
                }

                R.id.nav_storage -> {
                    startActivity(
                        Intent(this, StorageActivity::class.java)
                    )
                    true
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
                } else {
                    selectedStation = station
                    openFuelDetails(station)
                }

                showStations()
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

        selectedStation = null
        fuelDetailsLauncher.launch(intent)
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }
}
