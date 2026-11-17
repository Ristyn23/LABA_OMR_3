package com.example.laba_omr_3

import android.content.Context
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.*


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

    private val records = mutableListOf<FuelRecord>()
    private val prefs by lazy { getSharedPreferences("fuel_prefs", Context.MODE_PRIVATE) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        etMileage = findViewById(R.id.etMileage)
        etVolume = findViewById(R.id.etVolume)
        etCost = findViewById(R.id.etCost)
        rgFuel = findViewById(R.id.rgFuel)
        btnAdd = findViewById(R.id.btnAdd)
        tvSummary = findViewById(R.id.tvSummary)
        tvHistory = findViewById(R.id.tvHistory)

        loadRecords()
        updateUI()

        btnAdd.setOnClickListener { addRecord() }
    }

    private fun addRecord() {
        val mileageStr = etMileage.text.toString().trim()
        val volumeStr = etVolume.text.toString().trim()
        val costStr = etCost.text.toString().trim()

        if (mileageStr.isEmpty() || volumeStr.isEmpty() || costStr.isEmpty()) {
            Toast.makeText(this, "Заполните все поля", Toast.LENGTH_SHORT).show()
            return
        }

        val mileage = mileageStr.toIntOrNull()
        val volume = volumeStr.toDoubleOrNull()
        val cost = costStr.toDoubleOrNull()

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

    private fun saveRecords() {
        val array = JSONArray()
        records.forEach { r ->
            val obj = JSONObject().apply {
                put("date", r.date)
                put("fuelType", r.fuelType)
                put("volume", r.volume)
                put("cost", r.cost)
                put("mileage", r.mileage)
            }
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
                        date = obj.getString("date"),
                        fuelType = obj.getString("fuelType"),
                        volume = obj.getDouble("volume"),
                        cost = obj.getDouble("cost"),
                        mileage = obj.getInt("mileage")
                    )
                )
            }
        } catch (e: Exception) {
            records.clear()
        }
    }

    private fun updateUI() {
        val totalCost = records.sumOf { it.cost }
        val totalVolume = records.sumOf { it.volume }

        val consumption = if (records.size >= 2) {
            val deltaMileage = records.last().mileage - records.first().mileage
            if (deltaMileage > 0) totalVolume / deltaMileage * 100 else null
        } else null

        if (consumption != null) {
            tvSummary.text = String.format("Итого: %.2f руб.\nСредний расход: %.2f л/100 км", totalCost, consumption)
        } else {
            tvSummary.text = String.format("Итого: %.2f руб.\nСредний расход: недостаточно данных", totalCost)
        }

        val historyBuilder = StringBuilder()
        historyBuilder.append("История заправок:\n")
        if (records.isEmpty()) {
            historyBuilder.append("(пока пусто)")
        } else {
            records.asReversed().forEach {
                historyBuilder.append(String.format("%s | %s | %.1f л | %.0f руб. | пробег %d км\n",
                    it.date, it.fuelType, it.volume, it.cost, it.mileage))
            }
        }
        tvHistory.text = historyBuilder.toString()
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