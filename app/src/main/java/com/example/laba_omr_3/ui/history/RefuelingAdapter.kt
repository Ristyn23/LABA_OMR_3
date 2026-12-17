
package com.example.laba_omr_3.ui.history

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.RecyclerView
import com.example.laba_omr_3.R
import com.example.laba_omr_3.data.model.FuelType
import com.example.laba_omr_3.data.model.RefuelingRecord
import com.example.laba_omr_3.data.repository.RefuelingRepository

class RefuelingAdapter(
    private val records: MutableList<RefuelingRecord>,
    private val onRecordsChanged: () -> Unit
) : RecyclerView.Adapter<RefuelingAdapter.RefuelingViewHolder>() {

    class RefuelingViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {

        val tvStationName: TextView =
            itemView.findViewById(R.id.tvStationName)

        val tvFuelType: TextView =
            itemView.findViewById(R.id.tvFuelType)

        val tvLiters: TextView =
            itemView.findViewById(R.id.tvLiters)

        val tvPrice: TextView =
            itemView.findViewById(R.id.tvPrice)

        val tvTotalCost: TextView =
            itemView.findViewById(R.id.tvTotalCost)

        val btnEdit: Button =
            itemView.findViewById(R.id.btnEdit)

        val btnDelete: Button =
            itemView.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): RefuelingViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_refueling, parent, false)

        return RefuelingViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: RefuelingViewHolder,
        position: Int
    ) {
        val record = records[position]

        holder.tvStationName.text = record.stationName

        holder.tvFuelType.text = when (record.fuelType) {
            FuelType.AI92 -> "АИ-92"
            FuelType.AI95 -> "АИ-95"
            FuelType.DIESEL -> "Дизель"
        }

        holder.tvLiters.text =
            "Количество: %.2f л".format(record.liters)

        holder.tvPrice.text =
            "Цена: %.2f ₽/л".format(record.pricePerLiter)

        holder.tvTotalCost.text =
            "%.2f ₽".format(record.totalCost)

        holder.btnEdit.setOnClickListener {
            val currentPosition = holder.bindingAdapterPosition

            if (currentPosition != RecyclerView.NO_POSITION) {
                val selectedRecord = records[currentPosition]

                val intent = Intent(
                    holder.itemView.context,
                    RefuelingFormActivity::class.java
                ).apply {
                    putExtra(
                        RefuelingFormActivity.EXTRA_RECORD_ID,
                        selectedRecord.id
                    )
                    putExtra(
                        RefuelingFormActivity.EXTRA_STATION_NAME,
                        selectedRecord.stationName
                    )
                    putExtra(
                        RefuelingFormActivity.EXTRA_FUEL_TYPE,
                        selectedRecord.fuelType.name
                    )
                    putExtra(
                        RefuelingFormActivity.EXTRA_LITERS,
                        selectedRecord.liters
                    )
                }

                holder.itemView.context.startActivity(intent)
            }
        }

        holder.btnDelete.setOnClickListener {
            val currentPosition = holder.bindingAdapterPosition

            if (currentPosition != RecyclerView.NO_POSITION) {
                val selectedRecord = records[currentPosition]

                AlertDialog.Builder(holder.itemView.context)
                    .setTitle("Удаление заправки")
                    .setMessage(
                        "Вы действительно хотите удалить запись о заправке на станции ${selectedRecord.stationName}?"
                    )
                    .setNegativeButton("Отмена", null)
                    .setPositiveButton("Удалить") { _, _ ->

                        val deleted = RefuelingRepository.delete(
                            selectedRecord.id
                        )

                        if (deleted) {
                            val index = records.indexOfFirst {
                                it.id == selectedRecord.id
                            }

                            if (index != -1) {
                                records.removeAt(index)
                                notifyItemRemoved(index)
                                notifyItemRangeChanged(
                                    index,
                                    records.size - index
                                )
                            }

                            onRecordsChanged()

                            Toast.makeText(
                                holder.itemView.context,
                                "Заправка удалена",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                    .show()
            }
        }
    }

    override fun getItemCount(): Int {
        return records.size
    }

    fun updateRecords(newRecords: List<RefuelingRecord>) {
        records.clear()
        records.addAll(newRecords)
        notifyDataSetChanged()
    }
}
