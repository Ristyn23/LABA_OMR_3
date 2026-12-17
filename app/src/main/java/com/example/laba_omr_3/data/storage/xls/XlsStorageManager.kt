
package com.example.laba_omr_3.data.storage.xls

import android.content.ContentResolver
import android.net.Uri
import com.example.laba_omr_3.data.model.FuelType
import com.example.laba_omr_3.data.model.RefuelingRecord
import jxl.Workbook
import jxl.write.Label
import jxl.write.Number
import jxl.write.WritableSheet
import java.io.OutputStream

object XlsStorageManager {

    private const val SHEET_NAME = "История заправок"

    private val headers = listOf(
        "ID",
        "АЗС",
        "Тип топлива",
        "Количество литров",
        "Цена за литр",
        "Итоговая стоимость"
    )

    fun create(
        resolver: ContentResolver,
        uri: Uri,
        records: List<RefuelingRecord>
    ) {
        writeWorkbook(resolver, uri, records)
    }

    fun read(
        resolver: ContentResolver,
        uri: Uri
    ): List<RefuelingRecord> {
        val input = resolver.openInputStream(uri)
            ?: throw IllegalStateException("Не удалось открыть XLS-файл")

        input.use {
            val workbook = Workbook.getWorkbook(it)

            try {
                val sheet = workbook.getSheet(SHEET_NAME)
                    ?: workbook.getSheet(0)
                    ?: throw IllegalStateException("Лист не найден")

                val records = mutableListOf<RefuelingRecord>()

                for (row in 1 until sheet.rows) {
                    val id = parseId(
                        sheet.getCell(0, row).contents
                    ) ?: continue

                    val stationName =
                        sheet.getCell(1, row).contents

                    val fuelType = parseFuelType(
                        sheet.getCell(2, row).contents
                    )

                    val liters = parseNumber(
                        sheet.getCell(3, row).contents
                    ) ?: continue

                    val price = parseNumber(
                        sheet.getCell(4, row).contents
                    ) ?: continue

                    val totalCost = parseNumber(
                        sheet.getCell(5, row).contents
                    ) ?: liters * price

                    records.add(
                        RefuelingRecord(
                            id = id,
                            stationName = stationName,
                            fuelType = fuelType,
                            liters = liters,
                            pricePerLiter = price,
                            totalCost = totalCost
                        )
                    )
                }

                return records

            } finally {
                workbook.close()
            }
        }
    }

    fun update(
        resolver: ContentResolver,
        uri: Uri,
        record: RefuelingRecord
    ) {
        val records = read(resolver, uri).toMutableList()

        val index = records.indexOfFirst {
            it.id == record.id
        }

        if (index == -1) {
            throw IllegalArgumentException("Запись не найдена")
        }

        records[index] = record

        writeWorkbook(
            resolver,
            uri,
            records
        )
    }

    fun delete(
        resolver: ContentResolver,
        uri: Uri,
        recordId: Long
    ) {
        val records = read(resolver, uri).toMutableList()

        val index = records.indexOfFirst {
            it.id == recordId
        }

        if (index == -1) {
            throw IllegalArgumentException("Запись не найдена")
        }

        records.removeAt(index)

        writeWorkbook(
            resolver,
            uri,
            records
        )
    }

    private fun writeWorkbook(
        resolver: ContentResolver,
        uri: Uri,
        records: List<RefuelingRecord>
    ) {
        val output = openOutputStream(resolver, uri)

        output.use {
            val workbook = Workbook.createWorkbook(it)

            try {
                val sheet = workbook.createSheet(SHEET_NAME, 0)

                headers.forEachIndexed { column, header ->
                    sheet.addCell(
                        Label(column, 0, header)
                    )
                }

                records.forEachIndexed { index, record ->
                    writeRecord(
                        sheet,
                        index + 1,
                        record
                    )
                }

                workbook.write()

            } finally {
                workbook.close()
            }
        }
    }

    private fun openOutputStream(
        resolver: ContentResolver,
        uri: Uri
    ): OutputStream {
        return resolver.openOutputStream(uri, "wt")
            ?: throw IllegalStateException(
                "Не удалось открыть XLS-файл для записи"
            )
    }

    private fun writeRecord(
        sheet: WritableSheet,
        row: Int,
        record: RefuelingRecord
    ) {
        sheet.addCell(
            Number(0, row, record.id.toDouble())
        )

        sheet.addCell(
            Label(1, row, record.stationName)
        )

        sheet.addCell(
            Label(2, row, fuelTypeName(record.fuelType))
        )

        sheet.addCell(
            Number(3, row, record.liters)
        )

        sheet.addCell(
            Number(4, row, record.pricePerLiter)
        )

        sheet.addCell(
            Number(5, row, record.totalCost)
        )
    }

    private fun parseId(value: String): Long? {
        val text = value.trim()

        return text.toLongOrNull()
            ?: text.toDoubleOrNull()
                ?.takeIf {
                    it.isFinite() && it % 1.0 == 0.0
                }
                ?.toLong()
    }

    private fun parseNumber(value: String): Double? {
        return value.trim()
            .replace(',', '.')
            .toDoubleOrNull()
    }

    private fun fuelTypeName(fuelType: FuelType): String {
        return when (fuelType) {
            FuelType.AI92 -> "АИ-92"
            FuelType.AI95 -> "АИ-95"
            FuelType.DIESEL -> "Дизель"
        }
    }

    private fun parseFuelType(value: String): FuelType {
        return when (value.trim()) {
            "АИ-95" -> FuelType.AI95
            "Дизель" -> FuelType.DIESEL
            else -> FuelType.AI92
        }
    }
}
