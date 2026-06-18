package com.example.e_raqib

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.e_raqib.databinding.FragmentHomeBinding
import java.text.NumberFormat
import java.util.Locale

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val mainActivity = activity as? MainActivity
        val isAdmin = mainActivity?.isAdmin ?: false
        val formatter = NumberFormat.getNumberInstance(Locale("id", "ID"))

        binding.tvMode.text = if (isAdmin) "Mode Admin" else "Mode Guest"
        binding.rowBankCash.visibility = if (isAdmin) View.VISIBLE else View.GONE

        binding.tvEmpty.text = "Memuat data..."
        binding.tvEmpty.visibility = View.VISIBLE
        binding.rvTransaksi.visibility = View.GONE

        FirebaseRepository.listenTransactions { list ->
            if (!isAdded) return@listenTransactions
            updateSaldo(formatter)
            val recent = list.take(5)
            if (recent.isEmpty()) {
                binding.tvEmpty.text = getString(R.string.belum_ada_transaksi)
                binding.tvEmpty.visibility = View.VISIBLE
                binding.rvTransaksi.visibility = View.GONE
            } else {
                binding.tvEmpty.visibility = View.GONE
                binding.rvTransaksi.visibility = View.VISIBLE
                binding.rvTransaksi.layoutManager = LinearLayoutManager(requireContext())
                binding.rvTransaksi.adapter = TransactionAdapter(
                    items = recent,
                    isAdmin = isAdmin,
                    onEdit = { transaction -> showEditDialog(transaction) },
                    onDelete = { transaction -> showDeleteConfirm(transaction) }
                )
            }
        }

        binding.tvLihatSemua.setOnClickListener { mainActivity?.navigateToHistory() }

        binding.btnFilter.setOnClickListener {
            val dialog = FilterDialog(requireContext()) { filtered ->
                val recent = filtered.take(5)
                if (recent.isEmpty()) {
                    binding.tvEmpty.text = getString(R.string.belum_ada_transaksi)
                    binding.tvEmpty.visibility = View.VISIBLE
                    binding.rvTransaksi.visibility = View.GONE
                } else {
                    binding.tvEmpty.visibility = View.GONE
                    binding.rvTransaksi.visibility = View.VISIBLE
                    binding.rvTransaksi.layoutManager = LinearLayoutManager(requireContext())
                    binding.rvTransaksi.adapter = TransactionAdapter(
                        items = recent,
                        isAdmin = isAdmin,
                        onEdit = { transaction -> showEditDialog(transaction) },
                        onDelete = { transaction -> showDeleteConfirm(transaction) }
                    )
                }
            }
            dialog.show()
        }

        binding.btnDownload.setOnClickListener { ExportHelper.exportToExcel(requireContext()) }

        binding.btnLogout.setOnClickListener {
            startActivity(Intent(requireContext(), LoginActivity::class.java))
            activity?.finish()
        }
    }

    private fun showDeleteConfirm(transaction: Transaction) {
        AlertDialog.Builder(requireContext())
            .setTitle("Hapus Transaksi")
            .setMessage("Yakin ingin menghapus transaksi ini?")
            .setPositiveButton("Hapus") { _, _ ->
                FirebaseRepository.deleteTransaction(
                    id = transaction.id,
                    onSuccess = {
                        Toast.makeText(requireContext(), "✅ Transaksi dihapus", Toast.LENGTH_SHORT).show()
                    },
                    onError = { msg ->
                        Toast.makeText(requireContext(), "❌ Gagal: $msg", Toast.LENGTH_SHORT).show()
                    }
                )
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun showEditDialog(transaction: Transaction) {
        val fragment = AddTransactionFragment.newInstance(transaction)
        (activity as? MainActivity)?.loadFragment(fragment)
    }

    private fun updateSaldo(formatter: NumberFormat) {
        if (_binding == null) return
        binding.tvTotalSaldo.text  = "Rp ${formatter.format(TransactionStore.getTotalSaldo())}"
        binding.tvSaldoBank.text   = "Rp ${formatter.format(TransactionStore.getSaldoBank())}"
        binding.tvSaldoCash.text   = "Rp ${formatter.format(TransactionStore.getSaldoCash())}"
        binding.tvPemasukan.text   = "Rp ${formatter.format(TransactionStore.getTotalPemasukan())}"
        binding.tvPengeluaran.text = "Rp ${formatter.format(TransactionStore.getTotalPengeluaran())}"
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
