package com.example.e_raqib

import android.content.Context
import android.os.Environment
import android.widget.Toast
import java.io.File
import java.io.FileWriter
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

object ExportHelper {

    fun exportToExcel(context: Context) {
        try {
            val formatter = NumberFormat.getNumberInstance(Locale("id", "ID"))
            val timestamp = SimpleDateFormat(
                "yyyyMMdd_HHmmss", Locale.getDefault()
            ).format(Date())

            val fileName = "e_raqib_$timestamp.csv"
            val dir = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS)
            val file = File(dir, fileName)

            FileWriter(file).use { writer ->
                // Header
                writer.append("No,Tanggal,Tipe,Metode,Kategori,Jumlah (Rp),Keterangan\n")

                // Isi data
                TransactionStore.transactions.forEachIndexed { index, t ->
                    writer.append("${index + 1},")
                    writer.append("${t.date},")
                    writer.append("${t.type},")
                    writer.append("${t.method},")
                    writer.append("${t.category},")
                    writer.append("${formatter.format(t.amount)},")
                    writer.append("\"${t.description}\"\n")
                }
            }

            Toast.makeText(
                context,
                "✅ Tersimpan: ${file.absolutePath}",
                Toast.LENGTH_LONG
            ).show()

        } catch (e: Exception) {
            Toast.makeText(
                context,
                "❌ Gagal export: ${e.message}",
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}