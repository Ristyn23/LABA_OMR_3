package com.example.laba_omr_3

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView

class SettingsActivity : AppCompatActivity() {

    private lateinit var tvTotalCost: TextView
    private lateinit var tvAvgConsumption: TextView
    private lateinit var tvCurrentLimit: TextView
    private lateinit var etBudgetLimit: EditText
    private lateinit var btnSaveLimit: Button
    private lateinit var bottomNav: BottomNavigationView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        tvTotalCost = findViewById(R.id.tvTotalCost)
        tvAvgConsumption = findViewById(R.id.tvAvgConsumption)
        tvCurrentLimit = findViewById(R.id.tvCurrentLimit)
        etBudgetLimit = findViewById(R.id.etBudgetLimit)
        btnSaveLimit = findViewById(R.id.btnSaveLimit)
        bottomNav = findViewById(R.id.bottom_navigation)

        // T3: Получение данных от первого окна
        val totalCost = intent.getDoubleExtra("TOTAL_COST", 0.0)
        val avgConsumption = intent.getDoubleExtra("AVG_CONSUMPTION", -1.0)
        val currentLimit = intent.getDoubleExtra("BUDGET_LIMIT", 10000.0)

        tvTotalCost.text = String.format("Текущие расходы: %.2f руб.", totalCost)
        tvAvgConsumption.text = if (avgConsumption >= 0)
            String.format("Средний расход: %.2f л/100 км", avgConsumption)
        else "Средний расход: недостаточно данных"

        tvCurrentLimit.text = String.format("Текущий лимит: %.2f руб.", currentLimit)

        bottomNav.selectedItemId = R.id.nav_settings
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_settings -> true
                R.id.nav_refuel -> {
                    finish() // Возврат на первый экран
                    true
                }
                else -> false
            }
        }

        btnSaveLimit.setOnClickListener {
            val limitStr = etBudgetLimit.text.toString().trim()
            val limit = limitStr.toDoubleOrNull()
            if (limit != null && limit > 0) {
                // T3: Передача данных обратно в первое окно
                val resultIntent = Intent()
                resultIntent.putExtra("BUDGET_LIMIT", limit)
                setResult(Activity.RESULT_OK, resultIntent)
                finish()
            } else {
                Toast.makeText(this, "Введите корректный лимит (> 0)", Toast.LENGTH_SHORT).show()
            }
        }
    }
}