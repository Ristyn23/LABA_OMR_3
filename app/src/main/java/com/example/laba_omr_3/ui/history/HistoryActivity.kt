
package com.example.laba_omr_3.ui.history

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.PopupMenu
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.laba_omr_3.R
import com.example.laba_omr_3.data.repository.RefuelingRepository
import com.example.laba_omr_3.ui.stations.MainActivity
import com.example.laba_omr_3.ui.storage.StorageActivity
import com.google.android.material.bottomnavigation.BottomNavigationView

class HistoryActivity : AppCompatActivity() {

    private lateinit var rvRefuelings: RecyclerView
    private lateinit var tvEmptyHistory: TextView
    private lateinit var bottomNavigation: BottomNavigationView
    private lateinit var btnHistoryMenu: ImageButton

    private lateinit var adapter: RefuelingAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_history)

        rvRefuelings = findViewById(R.id.rvRefuelings)
        tvEmptyHistory = findViewById(R.id.tvEmptyHistory)
        bottomNavigation = findViewById(R.id.bottomNavigation)
        btnHistoryMenu = findViewById(R.id.btnHistoryMenu)

        adapter = RefuelingAdapter(
            RefuelingRepository.getAll().toMutableList(),
            onRecordsChanged = {
                updateEmptyState()
            }
        )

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
            adapter.updateRecords(RefuelingRepository.getAll())
            updateEmptyState()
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
                        Intent(this, RefuelingFormActivity::class.java)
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
                    val intent = Intent(this, MainActivity::class.java)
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

                    val intent = Intent(this, MainActivity::class.java)
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
                    startActivity(intent)
                    finish()
                    true
                }

                R.id.nav_history -> true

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

    private fun updateEmptyState() {
        val isEmpty = adapter.itemCount == 0

        tvEmptyHistory.visibility =
            if (isEmpty) View.VISIBLE else View.GONE

        rvRefuelings.visibility =
            if (isEmpty) View.GONE else View.VISIBLE
    }
}
