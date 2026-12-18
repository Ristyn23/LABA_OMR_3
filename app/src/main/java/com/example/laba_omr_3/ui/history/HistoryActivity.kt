
package com.example.laba_omr_3.ui.history

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.PopupMenu
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.laba_omr_3.R
import com.example.laba_omr_3.data.model.RefuelingRecord
import com.example.laba_omr_3.data.repository.RoomRefuelingRepository
import com.example.laba_omr_3.ui.stations.MainActivity
import com.example.laba_omr_3.ui.storage.StorageActivity
import com.google.android.material.bottomnavigation.BottomNavigationView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class HistoryActivity : AppCompatActivity() {

    private lateinit var rvRefuelings: RecyclerView
    private lateinit var tvEmptyHistory: TextView
    private lateinit var bottomNavigation: BottomNavigationView
    private lateinit var btnHistoryMenu: ImageButton

    private lateinit var adapter: RefuelingAdapter
    private lateinit var repository: RoomRefuelingRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_history)

        rvRefuelings = findViewById(R.id.rvRefuelings)
        tvEmptyHistory = findViewById(R.id.tvEmptyHistory)
        bottomNavigation = findViewById(R.id.bottomNavigation)
        btnHistoryMenu = findViewById(R.id.btnHistoryMenu)

        repository = RoomRefuelingRepository(applicationContext)

        adapter = RefuelingAdapter(mutableListOf()) { record ->
            deleteRefueling(record)
        }

        rvRefuelings.layoutManager = GridLayoutManager(
            this,
            3,
            RecyclerView.HORIZONTAL,
            false
        )

        rvRefuelings.adapter = adapter

        btnHistoryMenu.setOnClickListener {
            showContextMenu(it)
        }

        setupBottomNavigation()
        updateEmptyState()
    }

    override fun onResume() {
        super.onResume()

        if (::adapter.isInitialized) {
            loadRefuelings()
        }
    }

    private fun loadRefuelings() {
        lifecycleScope.launch {
            try {
                val records = withContext(Dispatchers.IO) {
                    repository.initializeStations()
                    repository.getAll()
                }

                adapter.updateRecords(records)
                updateEmptyState()

            } catch (e: Exception) {
                Toast.makeText(
                    this@HistoryActivity,
                    "Ошибка загрузки истории: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun deleteRefueling(record: RefuelingRecord) {
        lifecycleScope.launch {
            try {
                val deleted = withContext(Dispatchers.IO) {
                    repository.delete(record.id)
                }

                if (deleted) {
                    val records = withContext(Dispatchers.IO) {
                        repository.getAll()
                    }

                    adapter.updateRecords(records)

                    Toast.makeText(
                        this@HistoryActivity,
                        "Заправка удалена",
                        Toast.LENGTH_SHORT
                    ).show()
                }

                updateEmptyState()

            } catch (e: Exception) {
                Toast.makeText(
                    this@HistoryActivity,
                    "Ошибка удаления: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun showContextMenu(view: View) {
        val popupMenu = PopupMenu(this, view)

        popupMenu.menuInflater.inflate(
            R.menu.history_context_menu,
            popupMenu.menu
        )

        popupMenu.setOnMenuItemClickListener { item ->

            when (item.itemId) {
                R.id.action_add_refueling -> {
                    startActivity(
                        Intent(
                            this,
                            RefuelingFormActivity::class.java
                        )
                    )
                    true
                }

                else -> false
            }
        }

        popupMenu.show()
    }

    private fun setupBottomNavigation() {
        bottomNavigation.selectedItemId = R.id.nav_history

        bottomNavigation.setOnItemSelectedListener { item ->

            when (item.itemId) {

                R.id.nav_stations -> {
                    val intent = Intent(
                        this,
                        MainActivity::class.java
                    )

                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
                    startActivity(intent)
                    finish()
                    true
                }

                R.id.nav_selectedstation -> {
                    Toast.makeText(
                        this,
                        "Сначала выберите АЗС",
                        Toast.LENGTH_SHORT
                    ).show()

                    val intent = Intent(
                        this,
                        MainActivity::class.java
                    )

                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
                    startActivity(intent)
                    finish()
                    true
                }

                R.id.nav_history -> true

                R.id.nav_storage -> {
                    startActivity(
                        Intent(
                            this,
                            StorageActivity::class.java
                        )
                    )
                    true
                }

                else -> false
            }
        }
    }

    private fun updateEmptyState() {
        val isEmpty = adapter.itemCount == 0

        tvEmptyHistory.visibility =
            if (isEmpty) View.VISIBLE else View.GONE

        rvRefuelings.visibility =
            if (isEmpty) View.GONE else View.VISIBLE
    }
}
