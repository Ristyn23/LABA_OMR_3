
package com.example.laba_omr_3.ui.storage

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.laba_omr_3.R
import com.example.laba_omr_3.data.repository.RefuelingRepository
import com.example.laba_omr_3.data.storage.pdf.PdfStorageManager
import com.example.laba_omr_3.data.storage.xls.XlsStorageManager
import com.example.laba_omr_3.ui.history.HistoryActivity
import com.example.laba_omr_3.ui.stations.MainActivity
import com.google.android.material.bottomnavigation.BottomNavigationView

class StorageActivity : AppCompatActivity() {

    private lateinit var bottomNavigation: BottomNavigationView
    private lateinit var btnXls: Button
    private lateinit var btnPdfPrivate: Button
    private lateinit var btnPdfShared: Button

    private var selectedXlsUri: Uri? = null
    private var selectedSharedPdfUri: Uri? = null

    private val createXlsLauncher =
        registerForActivityResult(
            ActivityResultContracts.CreateDocument("application/vnd.ms-excel")
        ) { uri ->
            if (uri != null) {
                createXlsFile(uri)
            }
        }


    private val openXlsLauncher =
        registerForActivityResult(
            ActivityResultContracts.OpenDocument()
        ) { uri ->
            if (uri != null) {
                selectedXlsUri = uri

                try {
                    contentResolver.takePersistableUriPermission(
                        uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION or
                                Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                    )
                } catch (_: SecurityException) {
                }

                readXlsFile(uri)
            }
        }


    private val createSharedPdfLauncher =
        registerForActivityResult(
            ActivityResultContracts.CreateDocument("application/pdf")
        ) { uri ->
            if (uri != null) {
                selectedSharedPdfUri = uri
                createSharedPdf(uri)
            }
        }

    private val openSharedPdfLauncher =
        registerForActivityResult(
            ActivityResultContracts.OpenDocument()
        ) { uri ->
            if (uri != null) {
                selectedSharedPdfUri = uri

                try {
                    contentResolver.takePersistableUriPermission(
                        uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION or
                                Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                    )
                } catch (_: SecurityException) {
                }

                openSharedPdf(uri)
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_storage)

        bottomNavigation = findViewById(R.id.bottomNavigation)
        btnXls = findViewById(R.id.btnXls)
        btnPdfPrivate = findViewById(R.id.btnPdfPrivate)
        btnPdfShared = findViewById(R.id.btnPdfShared)

        btnXls.setOnClickListener {
            showXlsMenu()
        }

        btnPdfPrivate.setOnClickListener {
            showPrivatePdfMenu()
        }

        btnPdfShared.setOnClickListener {
            showSharedPdfMenu()
        }

        setupBottomNavigation()
    }

    private fun showXlsMenu() {
        val options = arrayOf(
            "Создать XLS-файл",
            "Открыть XLS-файл"
        )

        AlertDialog.Builder(this)
            .setTitle("Работа с XLS")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> createXlsLauncher.launch("История_заправок.xls")
                    1 -> openXlsLauncher.launch(
                        arrayOf(
                            "application/vnd.ms-excel",
                            "application/octet-stream"
                        )
                    )
                }
            }
            .show()
    }

    private fun createXlsFile(uri: Uri) {
        try {
            XlsStorageManager.create(
                contentResolver,
                uri,
                RefuelingRepository.getAll()
            )

            selectedXlsUri = uri

            Toast.makeText(
                this,
                "XLS-файл успешно создан",
                Toast.LENGTH_SHORT
            ).show()

        } catch (e: Exception) {
            Toast.makeText(
                this,
                "Ошибка создания XLS: ${e.message}",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun readXlsFile(uri: Uri) {
        try {
            val records = XlsStorageManager.read(
                contentResolver,
                uri
            )

            Toast.makeText(
                this,
                "Прочитано записей: ${records.size}",
                Toast.LENGTH_SHORT
            ).show()

            val intent = Intent(
                this,
                XlsRecordsActivity::class.java
            ).apply {
                putExtra(
                    XlsRecordsActivity.EXTRA_XLS_URI,
                    uri.toString()
                )
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
            }

            startActivity(intent)

        } catch (e: Exception) {
            Toast.makeText(
                this,
                "Ошибка чтения XLS: ${e.message}",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun showPrivatePdfMenu() {
        val options = arrayOf(
            "Создать PDF",
            "Обновить PDF",
            "Удалить PDF",
            "Открыть PDF"
        )

        AlertDialog.Builder(this)
            .setTitle("PDF во внутреннем хранилище")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> createPrivatePdf()
                    1 -> updatePrivatePdf()
                    2 -> deletePrivatePdf()
                    3 -> openPrivatePdf()
                }
            }
            .show()
    }

    private fun createPrivatePdf() {
        try {
            val file = PdfStorageManager.create(
                this,
                RefuelingRepository.getAll()
            )

            Toast.makeText(
                this,
                "PDF создан: ${file.name}",
                Toast.LENGTH_SHORT
            ).show()

        } catch (e: Exception) {
            Toast.makeText(
                this,
                "Ошибка создания PDF: ${e.message}",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun updatePrivatePdf() {
        try {
            val file = PdfStorageManager.update(
                this,
                RefuelingRepository.getAll()
            )

            Toast.makeText(
                this,
                "PDF обновлён: ${file.name}",
                Toast.LENGTH_SHORT
            ).show()

        } catch (e: Exception) {
            Toast.makeText(
                this,
                "Ошибка обновления PDF: ${e.message}",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun deletePrivatePdf() {
        try {
            val deleted = PdfStorageManager.delete(this)

            val message = if (deleted) {
                "PDF-файл удалён"
            } else {
                "PDF-файл не найден"
            }

            Toast.makeText(
                this,
                message,
                Toast.LENGTH_SHORT
            ).show()

        } catch (e: Exception) {
            Toast.makeText(
                this,
                "Ошибка удаления PDF: ${e.message}",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun openPrivatePdf() {
        val file = PdfStorageManager.read(this)

        if (file == null) {
            Toast.makeText(
                this,
                "Сначала создайте PDF-файл",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        startActivity(
            Intent(this, PdfPreviewActivity::class.java)
        )
    }

    private fun showSharedPdfMenu() {
        val options = arrayOf(
            "Создать PDF",
            "Открыть PDF",
            "Обновить выбранный PDF",
            "Удалить выбранный PDF"
        )

        AlertDialog.Builder(this)
            .setTitle("PDF в общем хранилище")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> createSharedPdfLauncher.launch(
                        "История_заправок.pdf"
                    )

                    1 -> openSharedPdfLauncher.launch(
                        arrayOf("application/pdf")
                    )

                    2 -> updateSelectedSharedPdf()

                    3 -> deleteSelectedSharedPdf()
                }
            }
            .show()
    }

    private fun createSharedPdf(uri: Uri) {
        try {
            PdfStorageManager.createShared(
                contentResolver,
                uri,
                RefuelingRepository.getAll()
            )

            Toast.makeText(
                this,
                "PDF успешно сохранён",
                Toast.LENGTH_SHORT
            ).show()

        } catch (e: Exception) {
            Toast.makeText(
                this,
                "Ошибка создания PDF: ${e.message}",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun openSharedPdf(uri: Uri) {
        try {
            PdfStorageManager.readShared(
                contentResolver,
                uri
            ).use { input ->
                if (input.read() == -1) {
                    throw IllegalStateException("PDF-файл пуст")
                }
            }

            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/pdf")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            try {
                startActivity(
                    Intent.createChooser(
                        intent,
                        "Открыть PDF"
                    )
                )
            } catch (e: Exception) {
                Toast.makeText(
                    this,
                    "Не найдено приложение для просмотра PDF",
                    Toast.LENGTH_LONG
                ).show()
            }

        } catch (e: Exception) {
            Toast.makeText(
                this,
                "Ошибка открытия PDF: ${e.message}",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun updateSelectedSharedPdf() {
        val uri = selectedSharedPdfUri

        if (uri == null) {
            Toast.makeText(
                this,
                "Сначала выберите PDF-файл",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        try {
            PdfStorageManager.updateShared(
                contentResolver,
                uri,
                RefuelingRepository.getAll()
            )

            Toast.makeText(
                this,
                "PDF успешно обновлён",
                Toast.LENGTH_SHORT
            ).show()

        } catch (e: Exception) {
            Toast.makeText(
                this,
                "Ошибка обновления PDF: ${e.message}",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun deleteSelectedSharedPdf() {
        val uri = selectedSharedPdfUri

        if (uri == null) {
            Toast.makeText(
                this,
                "Сначала выберите PDF-файл",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        try {
            val deleted = PdfStorageManager.deleteShared(
                contentResolver,
                uri
            )

            if (deleted) {
                selectedSharedPdfUri = null
            }

            Toast.makeText(
                this,
                if (deleted) {
                    "PDF-файл удалён"
                } else {
                    "Не удалось удалить PDF-файл"
                },
                Toast.LENGTH_SHORT
            ).show()

        } catch (e: Exception) {
            Toast.makeText(
                this,
                "Ошибка удаления PDF: ${e.message}",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun setupBottomNavigation() {
        bottomNavigation.selectedItemId = R.id.nav_storage

        bottomNavigation.setOnItemSelectedListener { item ->

            when (item.itemId) {
                R.id.nav_stations -> {
                    startActivity(
                        Intent(this, MainActivity::class.java).apply {
                            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
                        }
                    )
                    finish()
                    true
                }

                R.id.nav_selectedstation -> {
                    Toast.makeText(
                        this,
                        "Сначала выберите АЗС",
                        Toast.LENGTH_SHORT
                    ).show()

                    startActivity(
                        Intent(this, MainActivity::class.java).apply {
                            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
                        }
                    )
                    finish()
                    true
                }

                R.id.nav_history -> {
                    startActivity(
                        Intent(this, HistoryActivity::class.java)
                    )
                    finish()
                    true
                }

                R.id.nav_storage -> true

                else -> false
            }
        }
    }
}
