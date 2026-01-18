package com.example.crashcourse.utils

import android.content.Context
import android.os.Environment
import com.example.crashcourse.db.CheckInRecord
import com.itextpdf.kernel.pdf.PdfDocument
import com.itextpdf.kernel.pdf.PdfWriter
import com.itextpdf.layout.Document
import com.itextpdf.layout.element.Paragraph
import com.itextpdf.layout.element.Table
import com.opencsv.CSVWriter
import java.io.File
import java.time.format.DateTimeFormatter

object ExportUtils {

    private val dateTimeFormatter =
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")

    fun exportToPdf(
        context: Context,
        records: List<CheckInRecord>
    ): File {
        val fileName = "check_in_records_${System.currentTimeMillis()}.pdf"
        val file = File(
            context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS),
            fileName
        )

        PdfWriter(file).use { writer ->
            val pdf = PdfDocument(writer)
            Document(pdf).use { document ->
                document.add(Paragraph("Check-in Records"))

                // ✅ Only columns that actually exist
                val table = Table(2)
                table.addCell("Name")
                table.addCell("Timestamp")

                records.forEach { record ->
                    table.addCell(record.name)
                    table.addCell(record.timestamp.format(dateTimeFormatter))
                }

                document.add(table)
            }
        }

        return file
    }

    fun exportToCsv(
        context: Context,
        records: List<CheckInRecord>
    ): File {
        val fileName = "check_in_records_${System.currentTimeMillis()}.csv"
        val file = File(
            context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS),
            fileName
        )

        CSVWriter(file.writer()).use { writer ->
            writer.writeNext(arrayOf("Name", "Timestamp"))

            records.forEach { record ->
                writer.writeNext(
                    arrayOf(
                        record.name,
                        record.timestamp.format(dateTimeFormatter)
                    )
                )
            }
        }

        return file
    }
}
