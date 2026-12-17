
package com.example.laba_omr_3.ui.refueling

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import com.google.android.material.bottomnavigation.BottomNavigationView
import androidx.appcompat.app.AppCompatActivity
import com.example.laba_omr_3.ui.history.HistoryActivity
import com.example.laba_omr_3.ui.storage.StorageActivity
import com.example.laba_omr_3.R
import com.example.laba_omr_3.data.model.FuelType

class FuelDetailsActivity : AppCompatActivity() {

    private lateinit var tvStationName: TextView
    private lateinit var tvStationDistance: TextView
    private lateinit var tvFuelInfo: TextView
    private lateinit var etLiters: EditText
    private lateinit var btnCalculate: Button
    private lateinit var tvCostResult: TextView
    private lateinit var btnReturnResult: Button
    private lateinit var bottomNavigation: BottomNavigationView

    private var stationName: String = ""
    private var stationDistance: String = ""
    private var fuelType: FuelType = FuelType.AI92
    private var fuelPrice: Double = 0.0

    private var calculatedVolume: Double = 0.0
    private var calculatedCost: Double = 0.0

    private var calculationCompleted = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_fuel_details)

        stationName = intent.getStringExtra("station_name") ?: "АЗС"
        stationDistance = intent.getStringExtra("station_distance") ?: ""
        fuelPrice = intent.getDoubleExtra("fuel_price", 0.0)

        val fuelTypeName = intent.getStringExtra("fuel_type")

        fuelType = try {
            FuelType.valueOf(fuelTypeName ?: "AI92")
        } catch (e: Exception) {
            FuelType.AI92
        }

        tvStationName = findViewById(R.id.tvStationName)
        tvStationDistance = findViewById(R.id.tvStationDistance)
        tvFuelInfo = findViewById(R.id.tvFuelInfo)
        etLiters = findViewById(R.id.etLiters)
        btnCalculate = findViewById(R.id.btnCalculate)
        tvCostResult = findViewById(R.id.tvCostResult)
        btnReturnResult = findViewById(R.id.btnReturnResult)
        bottomNavigation = findViewById(R.id.bottomNavigationFuel)

        tvStationName.text = stationName
        tvStationDistance.text = "Расстояние: $stationDistance"

        val fuelTypeText = when (fuelType) {
            FuelType.AI92 -> "АИ-92"
            FuelType.AI95 -> "АИ-95"
            FuelType.DIESEL -> "Дизель"
        }

        tvFuelInfo.text = "$fuelTypeText — %.2f Руб/л".format(fuelPrice)

        btnCalculate.setOnClickListener {
            calculateCost()
        }

        btnReturnResult.setOnClickListener {
            returnResult()
        }

        setupBottomNavigation()
    }

    private fun setupBottomNavigation() {
        bottomNavigation.selectedItemId = R.id.nav_selectedstation

        bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {

                R.id.nav_stations -> {
                    finish()
                    true
                }

                R.id.nav_selectedstation -> {
                    true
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

    private fun calculateCost() {
        val litersText = etLiters.text.toString()
            .trim()
            .replace(',', '.')

        if (litersText.isEmpty()) {
            etLiters.error = "Введите количество литров"
            return
        }

        val liters = litersText.toDoubleOrNull()

        if (liters == null || liters <= 0) {
            etLiters.error = "Введите корректное количество литров"
            return
        }

        calculatedVolume = liters
        calculatedCost = liters * fuelPrice

        calculationCompleted = true
        btnReturnResult.isEnabled = true

        tvCostResult.text = String.format(
            "Объём: %.2f л\nСтоимость: %.2f Руб",
            calculatedVolume,
            calculatedCost
        )
    }

    private fun returnResult() {
        if (!calculationCompleted) {
            Toast.makeText(
                this,
                "Сначала рассчитайте стоимость",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val resultIntent = intent

        resultIntent.putExtra("returned_volume", calculatedVolume)
        resultIntent.putExtra("returned_cost", calculatedCost)
        resultIntent.putExtra("returned_station", stationName)
        resultIntent.putExtra(
            "returned_fuel_type",
            when (fuelType) {
                FuelType.AI92 -> "АИ-92"
                FuelType.AI95 -> "АИ-95"
                FuelType.DIESEL -> "Дизель"
            }
        )

        setResult(RESULT_OK, resultIntent)
        finish()
    }
}
