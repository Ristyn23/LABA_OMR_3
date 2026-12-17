
package com.example.laba_omr_3.ui.storage

import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.os.Bundle
import android.os.ParcelFileDescriptor
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.laba_omr_3.data.storage.pdf.PdfStorageManager
import java.io.File

class PdfPreviewActivity : AppCompatActivity() {

    private var fileDescriptor: ParcelFileDescriptor? = null
    private var pdfRenderer: PdfRenderer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.WHITE)
            setPadding(dp(16), dp(16), dp(16), dp(16))
        }

        val title = TextView(this).apply {
            text = "Просмотр PDF"
            textSize = 24f
            setTextColor(Color.BLACK)
        }

        val backButton = Button(this).apply {
            text = "Вернуться к хранилищу"
            isAllCaps = false
            setOnClickListener {
                finish()
            }
        }

        val scrollView = ScrollView(this)

        val pagesContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        scrollView.addView(pagesContainer)

        root.addView(
            title,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        )

        root.addView(
            scrollView,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        root.addView(
            backButton,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(48)
            )
        )

        setContentView(root)

        val file = PdfStorageManager.read(this)

        if (file == null) {
            Toast.makeText(
                this,
                "PDF-файл не найден",
                Toast.LENGTH_LONG
            ).show()
            finish()
            return
        }

        openPdf(file, pagesContainer)
    }

    private fun openPdf(
        file: File,
        container: LinearLayout
    ) {
        try {
            fileDescriptor = ParcelFileDescriptor.open(
                file,
                ParcelFileDescriptor.MODE_READ_ONLY
            )

            pdfRenderer = PdfRenderer(fileDescriptor!!)

            val renderer = pdfRenderer!!

            if (renderer.pageCount == 0) {
                Toast.makeText(
                    this,
                    "PDF не содержит страниц",
                    Toast.LENGTH_SHORT
                ).show()
                return
            }

            val pageWidth = resources.displayMetrics.widthPixels - dp(32)

            for (index in 0 until renderer.pageCount) {
                val page = renderer.openPage(index)

                val bitmapWidth = pageWidth
                val bitmapHeight = (
                        bitmapWidth.toFloat() *
                                page.height / page.width
                        ).toInt()

                val bitmap = Bitmap.createBitmap(
                    bitmapWidth,
                    bitmapHeight,
                    Bitmap.Config.ARGB_8888
                )

                bitmap.eraseColor(Color.WHITE)

                page.render(
                    bitmap,
                    null,
                    null,
                    PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY
                )

                page.close()

                val pageTitle = TextView(this).apply {
                    text = "Страница ${index + 1}"
                    textSize = 16f
                    setTextColor(Color.BLACK)
                    setPadding(0, dp(12), 0, dp(6))
                }

                val imageView = ImageView(this).apply {
                    setImageBitmap(bitmap)
                    adjustViewBounds = true
                    scaleType = ImageView.ScaleType.FIT_CENTER
                    setBackgroundColor(Color.WHITE)
                }

                container.addView(pageTitle)

                container.addView(
                    imageView,
                    LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    )
                )
            }

        } catch (e: Exception) {
            Toast.makeText(
                this,
                "Ошибка открытия PDF: ${e.message}",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    override fun onDestroy() {
        pdfRenderer?.close()
        fileDescriptor?.close()
        super.onDestroy()
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }
}
