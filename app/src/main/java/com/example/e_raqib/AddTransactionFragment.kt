package com.example.e_raqib

import android.app.DatePickerDialog
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.e_raqib.databinding.FragmentAddTransactionBinding
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class AddTransactionFragment : Fragment() {

    private var _binding: FragmentAddTransactionBinding? = null
    private val binding get() = _binding!!

    private var selectedType = "Pemasukan"
    private var selectedMethod = "Cash"

    private val categories = listOf(
        "Pilih kategori", "Infaq", "Sedekah", "Donasi", "Kotak Amal", "Lainnya"
    )

    companion object {
        private const val ARG_TRANSACTION = "transaction"

        fun newInstance(transaction: Transaction): AddTransactionFragment {
            val fragment = AddTransactionFragment()
            val args = Bundle()
            args.putSerializable(ARG_TRANSACTION, transaction)
            fragment.arguments = args
            return fragment
        }
    }

    // Helper: ambil Serializable secara aman untuk semua versi Android
    @Suppress("DEPRECATION")
    private fun <T : java.io.Serializable> Bundle.getSerializableCompat(key: String, clazz: Class<T>): T? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            getSerializable(key, clazz)
        } else {
            getSerializable(key) as? T
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAddTransactionBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val today = SimpleDateFormat("dd/MM/yyyy", Locale("id", "ID")).format(Date())
        binding.etTanggal.setText(today)

        binding.etTanggal.setOnClickListener {
            val cal = Calendar.getInstance()
            DatePickerDialog(
                requireContext(),
                { _, year, month, day ->
                    binding.etTanggal.setText(
                        String.format(Locale("id", "ID"), "%02d/%02d/%04d", day, month + 1, year)
                    )
                },
                cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)
            ).show()
        }

        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, categories)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerKategori.adapter = adapter

        binding.btnPemasukan.setOnClickListener {
            selectedType = "Pemasukan"
            binding.btnPemasukan.backgroundTintList = resources.getColorStateList(R.color.green_primary, null)
            binding.btnPemasukan.setTextColor(resources.getColor(R.color.white, null))
            binding.btnPengeluaran.backgroundTintList = resources.getColorStateList(R.color.background_grey, null)
            binding.btnPengeluaran.setTextColor(resources.getColor(R.color.text_secondary, null))
        }

        binding.btnPengeluaran.setOnClickListener {
            selectedType = "Pengeluaran"
            binding.btnPengeluaran.backgroundTintList = resources.getColorStateList(R.color.expense_red, null)
            binding.btnPengeluaran.setTextColor(resources.getColor(R.color.white, null))
            binding.btnPemasukan.backgroundTintList = resources.getColorStateList(R.color.background_grey, null)
            binding.btnPemasukan.setTextColor(resources.getColor(R.color.text_secondary, null))
        }

        binding.btnCash.setOnClickListener {
            selectedMethod = "Cash"
            binding.btnCash.backgroundTintList = resources.getColorStateList(R.color.orange_cash, null)
            binding.btnCash.setTextColor(resources.getColor(R.color.white, null))
            binding.btnBank.backgroundTintList = resources.getColorStateList(R.color.background_grey, null)
            binding.btnBank.setTextColor(resources.getColor(R.color.text_secondary, null))
        }

        binding.btnBank.setOnClickListener {
            selectedMethod = "Bank"
            binding.btnBank.backgroundTintList = resources.getColorStateList(R.color.purple_bank, null)
            binding.btnBank.setTextColor(resources.getColor(R.color.white, null))
            binding.btnCash.backgroundTintList = resources.getColorStateList(R.color.background_grey, null)
            binding.btnCash.setTextColor(resources.getColor(R.color.text_secondary, null))
        }

        // Cek apakah mode Edit (gunakan helper aman)
        val editTransaction = arguments?.getSerializableCompat(ARG_TRANSACTION, Transaction::class.java)
        if (editTransaction != null) {
            binding.etJumlah.setText(editTransaction.amount.toString())
            binding.etTanggal.setText(editTransaction.date)
            binding.etKeterangan.setText(editTransaction.description)

            selectedType = editTransaction.type
            selectedMethod = editTransaction.method

            if (editTransaction.type == "Pemasukan") {
                binding.btnPemasukan.backgroundTintList = resources.getColorStateList(R.color.green_primary, null)
                binding.btnPemasukan.setTextColor(resources.getColor(R.color.white, null))
                binding.btnPengeluaran.backgroundTintList = resources.getColorStateList(R.color.background_grey, null)
                binding.btnPengeluaran.setTextColor(resources.getColor(R.color.text_secondary, null))
            } else {
                binding.btnPengeluaran.backgroundTintList = resources.getColorStateList(R.color.expense_red, null)
                binding.btnPengeluaran.setTextColor(resources.getColor(R.color.white, null))
                binding.btnPemasukan.backgroundTintList = resources.getColorStateList(R.color.background_grey, null)
                binding.btnPemasukan.setTextColor(resources.getColor(R.color.text_secondary, null))
            }

            if (editTransaction.method == "Cash") {
                binding.btnCash.backgroundTintList = resources.getColorStateList(R.color.orange_cash, null)
                binding.btnCash.setTextColor(resources.getColor(R.color.white, null))
                binding.btnBank.backgroundTintList = resources.getColorStateList(R.color.background_grey, null)
                binding.btnBank.setTextColor(resources.getColor(R.color.text_secondary, null))
            } else {
                binding.btnBank.backgroundTintList = resources.getColorStateList(R.color.purple_bank, null)
                binding.btnBank.setTextColor(resources.getColor(R.color.white, null))
                binding.btnCash.backgroundTintList = resources.getColorStateList(R.color.background_grey, null)
                binding.btnCash.setTextColor(resources.getColor(R.color.text_secondary, null))
            }

            val kategoriIndex = categories.indexOf(editTransaction.category)
            if (kategoriIndex >= 0) binding.spinnerKategori.setSelection(kategoriIndex)

            binding.btnSimpan.text = "Update Transaksi"
        }

        binding.btnSimpan.setOnClickListener { saveTransaction() }
    }

    private fun saveTransaction() {
        val jumlahStr  = binding.etJumlah.text.toString().trim()
        val kategori   = binding.spinnerKategori.selectedItem.toString()
        val keterangan = binding.etKeterangan.text.toString().trim()
        val tanggal    = binding.etTanggal.text.toString().trim()

        if (jumlahStr.isBlank() || jumlahStr == "0") {
            Toast.makeText(requireContext(), "Masukkan jumlah transaksi!", Toast.LENGTH_SHORT).show()
            return
        }
        if (kategori == "Pilih kategori") {
            Toast.makeText(requireContext(), "Pilih kategori terlebih dahulu!", Toast.LENGTH_SHORT).show()
            return
        }

        val editTransaction = arguments?.getSerializableCompat(ARG_TRANSACTION, Transaction::class.java)

        val transaction = Transaction(
            id          = editTransaction?.id ?: System.currentTimeMillis(),
            type        = selectedType,
            method      = selectedMethod,
            amount      = jumlahStr.toLongOrNull() ?: 0L,
            category    = kategori,
            description = keterangan,
            date        = tanggal
        )

        binding.btnSimpan.isEnabled = false
        binding.btnSimpan.text = "Menyimpan..."

        FirebaseRepository.saveTransaction(
            transaction,
            onSuccess = {
                TransactionStore.transactions.removeAll { it.id == transaction.id }
                TransactionStore.transactions.add(0, transaction)
                val msg = if (editTransaction != null) "✅ Transaksi diupdate!" else "✅ Transaksi disimpan!"
                Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
                (activity as? MainActivity)?.navigateToHome()
            },
            onError = { msg ->
                binding.btnSimpan.isEnabled = true
                binding.btnSimpan.text = getString(R.string.simpan_transaksi)
                Toast.makeText(requireContext(), "❌ Gagal: $msg", Toast.LENGTH_SHORT).show()
            }
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
