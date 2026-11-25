package com.example.laba_omr_3

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class FuelRecord(
    val date: String,
    val fuelType: String,
    val volume: Double,
    val cost: Double,
    val mileage: Int
)

class MainActivity : AppCompatActivity() {

    private lateinit var etMileage: EditText
    private lateinit var etVolume: EditText
    private lateinit var etCost: EditText
    private lateinit var rgFuel: RadioGroup
    private lateinit var btnAdd: Button
    private lateinit var tvSummary: TextView
    private lateinit var tvHistory: TextView
    private lateinit var bottomNav: BottomNavigationView

    private val records = mutableListOf<FuelRecord>()
    private val prefs by lazy { getSharedPreferences("fuel_prefs", MODE_PRIVATE) }
    private var budgetLimit: Double = 10000.0
    private val settingsLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val newLimit = result.data?.getDoubleExtra("BUDGET_LIMIT", 10000.0) ?: 10000.0
            budgetLimit = newLimit
            saveBudgetLimit()
            updateUI()

            Toast.makeText(
                this,
                "Лимит обновлен: $newLimit руб.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun loadBudgetLimit() {
        budgetLimit = prefs.getFloat("budget_limit", 10000.0f).toDouble()
    }

    private fun saveBudgetLimit() {
        prefs.edit()
            .putFloat("budget_limit", budgetLimit.toFloat())
            .apply()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        initViews()
        loadRecords()
        loadBudgetLimit()
        updateUI()

        bottomNav.selectedItemId = R.id.nav_refuel
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_refuel -> true
                R.id.nav_settings -> {
                    val intent = Intent(this, SettingsActivity::class.java)
                    intent.putExtra("TOTAL_COST", calculateTotalCost(records))
                    intent.putExtra("AVG_CONSUMPTION", calculateConsumption() ?: -1.0)
                    intent.putExtra("BUDGET_LIMIT", budgetLimit)
                    settingsLauncher.launch(intent)
                    true
                }
                else -> false
            }
        }

        btnAdd.setOnClickListener { addRecord() }
    }

    override fun onResume() {
        super.onResume()
        bottomNav.selectedItemId = R.id.nav_refuel
    }

    private fun initViews() {
        etMileage = findViewById(R.id.etMileage)
        etVolume = findViewById(R.id.etVolume)
        etCost = findViewById(R.id.etCost)
        rgFuel = findViewById(R.id.rgFuel)
        btnAdd = findViewById(R.id.btnAdd)
        tvSummary = findViewById(R.id.tvSummary)
        tvHistory = findViewById(R.id.tvHistory)
        bottomNav = findViewById(R.id.bottom_navigation)
    }

    private fun addRecord() {
        val mStr = etMileage.text.toString().trim()
        val vStr = etVolume.text.toString().trim()
        val cStr = etCost.text.toString().trim()

        if (mStr.isEmpty() || vStr.isEmpty() || cStr.isEmpty()) {
            Toast.makeText(this, "Заполните все поля", Toast.LENGTH_SHORT).show()
            return
        }

        val mileage = mStr.toIntOrNull()
        val volume = vStr.toDoubleOrNull()
        val cost = cStr.toDoubleOrNull()

        if (mileage == null || mileage <= 0) {
            Toast.makeText(this, "Пробег должен быть больше 0", Toast.LENGTH_SHORT).show()
            return
        }
        if (volume == null || volume <= 0 || volume > 200) {
            Toast.makeText(this, "Объём: 0 < V <= 200 л", Toast.LENGTH_SHORT).show()
            return
        }
        if (cost == null || cost < 0) {
            Toast.makeText(this, "Стоимость не может быть отрицательной", Toast.LENGTH_SHORT).show()
            return
        }

        val fuelType = when (rgFuel.checkedRadioButtonId) {
            R.id.rbAi92 -> "АИ-92"
            R.id.rbAi95 -> "АИ-95"
            R.id.rbDt -> "ДТ"
            else -> "—"
        }

        val date = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(Date())
        records.add(FuelRecord(date, fuelType, volume, cost, mileage))

        saveRecords()
        updateUI()
        clearInputs()
    }

    private fun updateUI() {
        val totalCost = calculateTotalCost(records)
        val consumption = calculateConsumption()

        if (consumption != null) {
            tvSummary.text = String.format(
                "Итого: %.2f руб. (Лимит: %.2f)\nСредний расход: %.2f л/100 км",
                totalCost, budgetLimit, consumption
            )
        } else {
            tvSummary.text = String.format(
                "Итого: %.2f руб. (Лимит: %.2f)\nСредний расход: недостаточно данных",
                totalCost, budgetLimit
            )
        }

        val sb = StringBuilder("История заправок:\n")
        if (records.isEmpty()) {
            sb.append("(пока пусто)")
        } else {
            records.asReversed().forEach {
                sb.append(
                    String.format(
                        "%s | %s | %.1f л | %.0f руб. | пробег %d км\n",
                        it.date, it.fuelType, it.volume, it.cost, it.mileage
                    )
                )
            }
        }
        tvHistory.text = sb.toString()
        checkBudget()
    }

    private fun checkBudget() {
        if (calculateTotalCost(records) > budgetLimit) {
            tvSummary.setTextColor(Color.RED)
        } else {
            tvSummary.setTextColor(Color.BLACK)
        }
    }

    private fun calculateConsumption(): Double? {
        return calculateAverageConsumption(records)
    }

    private fun saveRecords() {
        val array = JSONArray()
        records.forEach { r ->
            val obj = JSONObject()
            obj.put("date", r.date)
            obj.put("fuelType", r.fuelType)
            obj.put("volume", r.volume)
            obj.put("cost", r.cost)
            obj.put("mileage", r.mileage)
            array.put(obj)
        }
        prefs.edit().putString("records", array.toString()).apply()
    }

    private fun loadRecords() {
        records.clear()
        val raw = prefs.getString("records", null) ?: return
        try {
            val array = JSONArray(raw)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                records.add(
                    FuelRecord(
                        obj.getString("date"),
                        obj.getString("fuelType"),
                        obj.getDouble("volume"),
                        obj.getDouble("cost"),
                        obj.getInt("mileage")
                    )
                )
            }
        } catch (e: Exception) {
            records.clear()
        }
    }

    private fun clearInputs() {
        etMileage.text.clear()
        etVolume.text.clear()
        etCost.text.clear()
    }
}

fun calculateTotalCost(records: List<FuelRecord>): Double {
    return records.sumOf { it.cost }
}

fun calculateAverageConsumption(records: List<FuelRecord>): Double? {
    if (records.size < 2) return null
    val delta = records.last().mileage - records.first().mileage
    return if (delta > 0) records.sumOf { it.volume } / delta * 100 else null
}