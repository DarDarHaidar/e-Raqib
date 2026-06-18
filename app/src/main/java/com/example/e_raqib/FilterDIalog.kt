package com.example.e_raqib

import android.app.Dialog
import android.content.Context
import android.os.Bundle
import android.view.Window
import com.example.e_raqib.databinding.DialogFilterBinding
import java.text.SimpleDateFormat
import java.util.*

class FilterDialog(
    context: Context,
    private val onFilter: (List<Transaction>) -> Unit
) : Dialog(context) {

    private lateinit var binding: DialogFilterBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestWindowFeature(Window.FEATURE_NO_TITLE)
        binding = DialogFilterBinding.inflate(layoutInflater)
        setContentView(binding.root)
        window?.setLayout(
            android.view.ViewGroup.LayoutParams.MATCH_PARENT,
            android.view.ViewGroup.LayoutParams.WRAP_CONTENT
        )
        // Rounded top corners untuk dialog bottom-sheet feel
        window?.setBackgroundDrawableResource(android.R.color.transparent)

        binding.btnClose.setOnClickListener { dismiss() }

        binding.btnSemua.setOnClickListener {
            onFilter(TransactionStore.transactions)
            dismiss()
        }

        binding.btnHarian.setOnClickListener {
            val today = SimpleDateFormat("dd/MM/yyyy", Locale("id", "ID")).format(Date())
            val filtered = TransactionStore.transactions.filter { it.date == today }
            onFilter(filtered)
            dismiss()
        }

        binding.btnBulanan.setOnClickListener {
            val month = SimpleDateFormat("MM/yyyy", Locale("id", "ID")).format(Date())
            val filtered = TransactionStore.transactions.filter { it.date.contains(month) }
            onFilter(filtered)
            dismiss()
        }

        binding.btnEkspor.setOnClickListener {
            ExportHelper.exportToExcel(context)
            dismiss()
        }

        binding.btnTerapkan.setOnClickListener {
            onFilter(TransactionStore.transactions)
            dismiss()
        }
    }
}
