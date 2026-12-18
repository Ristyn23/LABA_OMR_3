
package com.example.laba_omr_3.ui.history

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.RadioGroup
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.laba_omr_3.R
import com.example.laba_omr_3.data.model.FuelStation
import com.example.laba_omr_3.data.model.FuelType
import com.example.laba_omr_3.data.repository.RoomRefuelingRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class RefuelingFormActivity : AppCompatActivity() {

    private lateinit var tvFormTitle: TextView
    private lateinit var spStation: Spinner
    private lateinit var rgFuelType: RadioGroup
    private lateinit var etLiters: EditText
    private lateinit var tvPrice: TextView
    private lateinit var tvTotalCost: TextView
    private lateinit var btnSave: Button
    private lateinit var btnCancel: Button

    private lateinit var repository: RoomRefuelingRepository

    private var stations = emptyList<FuelStation>()

    private var selectedFuelType = FuelType.AI92
    private var selectedPrice = 0.0
    private var editingRecordId: Long? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_refueling_form)

        tvFormTitle = findViewById(R.id.tvFormTitle)
        spStation = findViewById(R.id.spStation)
        rgFuelType = findViewById(R.id.rgFuelType)
        etLiters = findViewById(R.id.etLiters)
        tvPrice = findViewById(R.id.tvPrice)
        tvTotalCost = findViewById(R.id.tvTotalCost)
        btnSave = findViewById(R.id.btnSave)
        btnCancel = findViewById(R.id.btnCancel)

        repository = RoomRefuelingRepository(applicationContext)

        editingRecordId = intent.getLongExtra(
            EXTRA_RECORD_ID,
            -1L
        ).takeIf { it >= 0L }

        setupFormMode()

        btnSave.setOnClickListener {
            saveRefueling()
        }

        btnCancel.setOnClickListener {
            finish()
        }

        loadStations()
    }

    private fun loadStations() {
        lifecycleScope.launch {
            try {
                stations = withContext(Dispatchers.IO) {
                    repository.getStations()
                }

                if (stations.isEmpty()) {
                    Toast.makeText(
                        this@RefuelingFormActivity,
                        "Список АЗС пуст",
                        Toast.LENGTH_LONG
                    ).show()
                    btnSave.isEnabled = false
                    return@launch
                }

                setupSpinners()
                setupListeners()
                updatePrice()

            } catch (e: Exception) {
                Toast.makeText(
                    this@RefuelingFormActivity,
                    "Ошибка загрузки АЗС: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()

                btnSave.isEnabled = false
            }
        }
    }

    private fun setupSpinners() {
        val stationAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            stations.map { it.name }
        )

        stationAdapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        spStation.adapter = stationAdapter

        val stationName = intent.getStringExtra(EXTRA_STATION_NAME)

        val stationPosition = stations.indexOfFirst {
            it.name == stationName
        }

        if (stationPosition >= 0) {
            spStation.setSelection(stationPosition)
        }

        selectedFuelType = intent.getStringExtra(EXTRA_FUEL_TYPE)
            ?.let {
                runCatching {
                    FuelType.valueOf(it)
                }.getOrNull()
            } ?: FuelType.AI92

        rgFuelType.check(
            when (selectedFuelType) {
                FuelType.AI92 -> R.id.rbAI92
                FuelType.AI95 -> R.id.rbAI95
                FuelType.DIESEL -> R.id.rbDiesel
            }
        )

        if (editingRecordId != null) {
            val liters = intent.getDoubleExtra(
                EXTRA_LITERS,
                0.0
            )

            etLiters.setText(liters.toString())
        }
    }

    private fun setupFormMode() {
        if (editingRecordId != null) {
            tvFormTitle.text = "Редактирование заправки"
            btnSave.text = "Сохранить изменения"
        } else {
            tvFormTitle.text = "Добавление заправки"
            btnSave.text = "Добавить заправку"
        }
    }

    private fun setupListeners() {
        spStation.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {

                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    updatePrice()
                }

                override fun onNothingSelected(
                    parent: AdapterView<*>?
                ) {
                }
            }

        rgFuelType.setOnCheckedChangeListener { _, checkedId ->

            selectedFuelType = when (checkedId) {
                R.id.rbAI92 -> FuelType.AI92
                R.id.rbAI95 -> FuelType.AI95
                R.id.rbDiesel -> FuelType.DIESEL
                else -> FuelType.AI92
            }

            updatePrice()
        }

        etLiters.addTextChangedListener(object : TextWatcher {

            override fun beforeTextChanged(
                s: CharSequence?,
                start: Int,
                count: Int,
                after: Int
            ) {
            }

            override fun onTextChanged(
                s: CharSequence?,
                start: Int,
                before: Int,
                count: Int
            ) {
                updateTotalCost()
            }

            override fun afterTextChanged(s: Editable?) {
            }
        })
    }

    private fun updatePrice() {
        val position = spStation.selectedItemPosition

        if (position !in stations.indices) {
            return
        }

        val station = stations[position]

        selectedPrice = station.priceFor(selectedFuelType)

        tvPrice.text = "Цена за литр: %.2f ₽".format(selectedPrice)

        updateTotalCost()
    }

    private fun updateTotalCost() {
        val liters = etLiters.text.toString()
            .trim()
            .replace(',', '.')
            .toDoubleOrNull()

        if (liters == null || !liters.isFinite() || liters <= 0) {
            tvTotalCost.text = "Итого: 0.00 ₽"
            return
        }

        tvTotalCost.text =
            "Итого: %.2f ₽".format(liters * selectedPrice)
    }

    private fun saveRefueling() {
        val liters = etLiters.text.toString()
            .trim()
            .replace(',', '.')
            .toDoubleOrNull()

        if (liters == null || !liters.isFinite() || liters <= 0) {
            etLiters.error = "Введите корректное количество литров"
            return
        }

        if (selectedPrice <= 0 || !selectedPrice.isFinite()) {
            Toast.makeText(
                this,
                "Некорректная цена топлива",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val stationPosition = spStation.selectedItemPosition

        if (stationPosition !in stations.indices) {
            Toast.makeText(
                this,
                "Выберите заправочную станцию",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val station = stations[stationPosition]
        val recordId = editingRecordId

        btnSave.isEnabled = false

        lifecycleScope.launch {
            try {
                val success = withContext(Dispatchers.IO) {

                    if (recordId == null) {
                        repository.add(
                            stationName = station.name,
                            fuelType = selectedFuelType,
                            liters = liters,
                            pricePerLiter = selectedPrice
                        )
                        true
                    } else {
                        repository.update(
                            id = recordId,
                            stationName = station.name,
                            fuelType = selectedFuelType,
                            liters = liters,
                            pricePerLiter = selectedPrice
                        )
                    }
                }

                if (!success) {
                    Toast.makeText(
                        this@RefuelingFormActivity,
                        "Не удалось сохранить запись",
                        Toast.LENGTH_SHORT
                    ).show()

                    btnSave.isEnabled = true
                    return@launch
                }

                Toast.makeText(
                    this@RefuelingFormActivity,
                    if (recordId == null) {
                        "Заправка добавлена"
                    } else {
                        "Изменения сохранены"
                    },
                    Toast.LENGTH_SHORT
                ).show()

                setResult(RESULT_OK)
                finish()

            } catch (e: Exception) {
                Toast.makeText(
                    this@RefuelingFormActivity,
                    "Ошибка сохранения: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()

                btnSave.isEnabled = true
            }
        }
    }

    companion object {
        const val EXTRA_RECORD_ID = "record_id"
        const val EXTRA_STATION_NAME = "station_name"
        const val EXTRA_FUEL_TYPE = "fuel_type"
        const val EXTRA_LITERS = "liters"
    }
}
