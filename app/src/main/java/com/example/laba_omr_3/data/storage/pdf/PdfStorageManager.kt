
package com.example.laba_omr_3.data.storage.pdf

import android.content.ContentResolver
import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.provider.DocumentsContract
import com.example.laba_omr_3.data.model.FuelType
import com.example.laba_omr_3.data.model.RefuelingRecord
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream

object PdfStorageManager {

    private const val FILE_NAME = "История_заправок.pdf"

    fun create(
        context: Context,
        records: List<RefuelingRecord>
    ): File {
        val file = File(context.filesDir, FILE_NAME)

        FileOutputStream(file).use { output ->
            writePdf(output, records)
        }

        return file
    }

    fun read(context: Context): File? {
        val file = File(context.filesDir, FILE_NAME)
        return if (file.exists()) file else null
    }

    fun update(
        context: Context,
        records: List<RefuelingRecord>
    ): File {
        val file = File(context.filesDir, FILE_NAME)

        if (!file.exists()) {
            throw IllegalStateException("PDF-файл не найден")
        }

        FileOutputStream(file).use { output ->
            writePdf(output, records)
        }

        return file
    }

    fun delete(context: Context): Boolean {
        val file = File(context.filesDir, FILE_NAME)
        return file.exists() && file.delete()
    }

    fun createShared(
        resolver: ContentResolver,
        uri: Uri,
        records: List<RefuelingRecord>
    ) {
        val output = resolver.openOutputStream(uri)
            ?: throw IllegalStateException("Не удалось создать PDF-файл")

        output.use {
            writePdf(it, records)
        }
    }

    fun readShared(
        resolver: ContentResolver,
        uri: Uri
    ): java.io.InputStream {
        return resolver.openInputStream(uri)
            ?: throw IllegalStateException("Не удалось открыть PDF-файл")
    }

    fun updateShared(
        resolver: ContentResolver,
        uri: Uri,
        records: List<RefuelingRecord>
    ) {
        val output = resolver.openOutputStream(uri, "wt")
            ?: throw IllegalStateException("Не удалось изменить PDF-файл")

        output.use {
            writePdf(it, records)
        }
    }

    fun deleteShared(
        resolver: ContentResolver,
        uri: Uri
    ): Boolean {
        return DocumentsContract.deleteDocument(resolver, uri)
    }

    private fun writePdf(
        output: OutputStream,
        records: List<RefuelingRecord>
    ) {
        val document = PdfDocument()

        val paint = Paint().apply {
            isAntiAlias = true
            textSize = 12f
            color = Color.BLACK
        }

        val titlePaint = Paint(paint).apply {
            textSize = 20f
            isFakeBoldText = true
        }

        val pageWidth = 595
        val pageHeight = 842
        val margin = 40f
        val lineHeight = 24f

        var pageNumber = 1
        var page = createPage(
            document,
            pageNumber,
            pageWidth,
            pageHeight
        )

        var canvas = page.canvas
        var y = 55f

        canvas.drawText(
            "История заправок",
            margin,
            y,
            titlePaint
        )

        y += 35f

        if (records.isEmpty()) {
            canvas.drawText(
                "Записей о заправках нет",
                margin,
                y,
                paint
            )
        } else {
            records.forEachIndexed { index, record ->
                if (y + lineHeight * 4 > pageHeight - margin) {
                    document.finishPage(page)

                    pageNumber++
                    page = createPage(
                        document,
                        pageNumber,
                        pageWidth,
                        pageHeight
                    )

                    canvas = page.canvas
                    y = 55f
                }

                canvas.drawText(
                    "${index + 1}. ${record.stationName}",
                    margin,
                    y,
                    titlePaint
                )

                y += lineHeight

                canvas.drawText(
                    "Топливо: ${fuelTypeName(record.fuelType)}",
                    margin,
                    y,
                    paint
                )

                y += lineHeight

                canvas.drawText(
                    "Количество: ${record.liters} л",
                    margin,
                    y,
                    paint
                )

                y += lineHeight

                canvas.drawText(
                    "Цена: ${record.pricePerLiter} руб./л",
                    margin,
                    y,
                    paint
                )

                y += lineHeight

                canvas.drawText(
                    "Итого: ${record.totalCost} руб.",
                    margin,
                    y,
                    paint
                )

                y += lineHeight + 12f
            }
        }

        document.finishPage(page)

        try {
            document.writeTo(output)
        } finally {
            document.close()
        }
    }

    private fun createPage(
        document: PdfDocument,
        pageNumber: Int,
        width: Int,
        height: Int
    ): PdfDocument.Page {
        val pageInfo = PdfDocument.PageInfo.Builder(
            width,
            height,
            pageNumber
        ).create()

        return document.startPage(pageInfo)
    }

    private fun fuelTypeName(fuelType: FuelType): String {
        return when (fuelType) {
            FuelType.AI92 -> "АИ-92"
            FuelType.AI95 -> "АИ-95"
            FuelType.DIESEL -> "Дизель"
        }
    }
}
