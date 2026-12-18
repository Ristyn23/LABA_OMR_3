
package com.example.laba_omr_3.ui.storage

import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.laba_omr_3.R
import com.example.laba_omr_3.data.model.FuelType
import com.example.laba_omr_3.data.model.RefuelingRecord
import com.example.laba_omr_3.data.repository.RoomRefuelingRepository
import com.example.laba_omr_3.data.storage.xls.XlsStorageManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class XlsRecordsActivity : AppCompatActivity() {

    private lateinit var fileUri: Uri
    private lateinit var adapter: XlsRecordsAdapter
    private lateinit var rvXlsRecords: RecyclerView
    private lateinit var tvXlsEmpty: TextView
    private lateinit var repository: RoomRefuelingRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_xls_records)

        repository = RoomRefuelingRepository(applicationContext)

        val uriString = intent.getStringExtra(EXTRA_XLS_URI)

        if (uriString.isNullOrEmpty()) {
            Toast.makeText(
                this,
                "Не удалось получить XLS-файл",
                Toast.LENGTH_SHORT
            ).show()
            finish()
            return
        }

        fileUri = Uri.parse(uriString)

        rvXlsRecords = findViewById(R.id.rvXlsRecords)
        tvXlsEmpty = findViewById(R.id.tvXlsEmpty)

        findViewById<TextView>(R.id.tvXlsFileName).text =
            fileUri.lastPathSegment ?: "Открытый XLS-файл"

        findViewById<Button>(R.id.btnBackToStorage).setOnClickListener {
            finish()
        }

        loadRecords()
    }

    private fun loadRecords() {
        try {
            val records = XlsStorageManager.read(
                contentResolver,
                fileUri
            )

            adapter = XlsRecordsAdapter(
                records.toMutableList(),
                onEdit = { record ->
                    showEditDialog(record)
                },
                onDelete = { record ->
                    deleteRecord(record)
                }
            )

            rvXlsRecords.layoutManager =
                GridLayoutManager(
                    this,
                    3,
                    RecyclerView.HORIZONTAL,
                    false
                )

            rvXlsRecords.adapter = adapter

            updateEmptyState()

        } catch (e: Exception) {
            Toast.makeText(
                this,
                "Ошибка чтения XLS: ${e.message}",
                Toast.LENGTH_LONG
            ).show()
            finish()
        }
    }

    private fun deleteRecord(record: RefuelingRecord) {
        try {
            XlsStorageManager.delete(
                contentResolver,
                fileUri,
                record.id
            )

            val updatedRecords = XlsStorageManager.read(
                contentResolver,
                fileUri
            )

            adapter.updateRecords(updatedRecords)
            updateEmptyState()

            Toast.makeText(
                this,
                "Запись удалена из XLS-файла",
                Toast.LENGTH_SHORT
            ).show()

        } catch (e: Exception) {
            Toast.makeText(
                this,
                "Ошибка удаления XLS: ${e.message}",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun showEditDialog(record: RefuelingRecord) {
        lifecycleScope.launch {
            try {
                val stations = withContext(Dispatchers.IO) {
                    repository.getStations()
                }

                val station = stations.firstOrNull {
                    it.name == record.stationName
                }

                showEditDialogContent(record, station)

            } catch (e: Exception) {
                Toast.makeText(
                    this@XlsRecordsActivity,
                    "Ошибка получения данных АЗС: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun showEditDialogContent(
        record: RefuelingRecord,
        station: com.example.laba_omr_3.data.model.FuelStation?
    ) {
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(
                dp(20),
                dp(8),
                dp(20),
                dp(8)
            )
        }

        val stationTitle = TextView(this).apply {
            text = "АЗС: ${record.stationName}"
            textSize = 16f
        }

        val fuelSpinner = Spinner(this)

        val fuelTypes = arrayOf(
            "АИ-92",
            "АИ-95",
            "Дизель"
        )

        val spinnerAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            fuelTypes
        )

        spinnerAdapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        fuelSpinner.adapter = spinnerAdapter

        fuelSpinner.setSelection(
            when (record.fuelType) {
                FuelType.AI92 -> 0
                FuelType.AI95 -> 1
                FuelType.DIESEL -> 2
            }
        )

        val litersInput = EditText(this).apply {
            hint = "Количество литров"
            inputType =
                android.text.InputType.TYPE_CLASS_NUMBER or
                        android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
            setText(record.liters.toString())
        }

        val priceText = TextView(this).apply {
            textSize = 15f
            setPadding(0, dp(12), 0, dp(12))
        }

        fun selectedFuelType(): FuelType {
            return when (fuelSpinner.selectedItemPosition) {
                1 -> FuelType.AI95
                2 -> FuelType.DIESEL
                else -> FuelType.AI92
            }
        }

        fun selectedPrice(): Double {
            return station?.priceFor(selectedFuelType())
                ?: record.pricePerLiter
        }

        fun updatePriceText() {
            priceText.text =
                "Цена за литр: %.2f ₽".format(selectedPrice())
        }

        fuelSpinner.onItemSelectedListener =
            object : android.widget.AdapterView.OnItemSelectedListener {

                override fun onItemSelected(
                    parent: android.widget.AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    updatePriceText()
                }

                override fun onNothingSelected(
                    parent: android.widget.AdapterView<*>?
                ) {
                    updatePriceText()
                }
            }

        updatePriceText()

        container.addView(stationTitle)
        container.addView(fuelSpinner)
        container.addView(litersInput)
        container.addView(priceText)

        val dialog = AlertDialog.Builder(this)
            .setTitle("Редактирование записи")
            .setView(container)
            .setNegativeButton("Отмена", null)
            .setPositiveButton("Сохранить", null)
            .create()

        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener {
                    val liters = litersInput.text.toString()
                        .trim()
                        .replace(',', '.')
                        .toDoubleOrNull()

                    if (liters == null ||
                        !liters.isFinite() ||
                        liters <= 0
                    ) {
                        Toast.makeText(
                            this,
                            "Введите корректное количество литров",
                            Toast.LENGTH_SHORT
                        ).show()
                        return@setOnClickListener
                    }

                    val fuelType = selectedFuelType()
                    val price = selectedPrice()

                    if (!price.isFinite() || price <= 0) {
                        Toast.makeText(
                            this,
                            "Некорректная цена топлива",
                            Toast.LENGTH_SHORT
                        ).show()
                        return@setOnClickListener
                    }

                    val updatedRecord = record.copy(
                        fuelType = fuelType,
                        liters = liters,
                        pricePerLiter = price,
                        totalCost = liters * price
                    )

                    try {
                        XlsStorageManager.update(
                            contentResolver,
                            fileUri,
                            updatedRecord
                        )

                        val updatedRecords = XlsStorageManager.read(
                            contentResolver,
                            fileUri
                        )

                        adapter.updateRecords(updatedRecords)
                        updateEmptyState()
                        dialog.dismiss()

                        Toast.makeText(
                            this,
                            "Запись изменена",
                            Toast.LENGTH_SHORT
                        ).show()

                    } catch (e: Exception) {
                        Toast.makeText(
                            this,
                            "Ошибка изменения XLS: ${e.message}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
        }

        dialog.show()
    }

    private fun updateEmptyState() {
        val isEmpty = adapter.itemCount == 0

        rvXlsRecords.visibility =
            if (isEmpty) View.GONE else View.VISIBLE

        tvXlsEmpty.visibility =
            if (isEmpty) View.VISIBLE else View.GONE
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }

    companion object {
        const val EXTRA_XLS_URI = "xls_uri"
    }
}
