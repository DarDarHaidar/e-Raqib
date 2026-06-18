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
import com.example.e_raqib.databinding.FragmentHistoryBinding

class HistoryFragment : Fragment() {

    private var _binding: FragmentHistoryBinding? = null
    private val binding get() = _binding!!
    private var isAdmin = false

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHistoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        isAdmin = (activity as? MainActivity)?.isAdmin ?: false
        binding.tvMode.text = if (isAdmin) "Mode Admin" else "Mode Guest"

        binding.tvEmpty.text = "Memuat data..."
        binding.tvEmpty.visibility = View.VISIBLE
        binding.rvRiwayat.visibility = View.GONE

        FirebaseRepository.listenTransactions { list ->
            if (!isAdded) return@listenTransactions
            loadTransactions(list)
        }

        binding.btnFilter.setOnClickListener {
            val dialog = FilterDialog(requireContext()) { filtered ->
                loadTransactions(filtered)
            }
            dialog.show()
        }

        binding.btnDownload.setOnClickListener {
            ExportHelper.exportToExcel(requireContext())
        }

        binding.btnLogout.setOnClickListener {
            startActivity(Intent(requireContext(), LoginActivity::class.java))
            activity?.finish()
        }
    }

    private fun loadTransactions(list: List<Transaction>) {
        if (_binding == null) return
        binding.tvJumlahTransaksi.text = getString(R.string.format_transaksi, list.size)
        if (list.isEmpty()) {
            binding.tvEmpty.text = getString(R.string.belum_ada_transaksi)
            binding.tvEmpty.visibility = View.VISIBLE
            binding.rvRiwayat.visibility = View.GONE
        } else {
            binding.tvEmpty.visibility = View.GONE
            binding.rvRiwayat.visibility = View.VISIBLE
            binding.rvRiwayat.layoutManager = LinearLayoutManager(requireContext())
            binding.rvRiwayat.adapter = TransactionAdapter(
                items = list,
                isAdmin = isAdmin,
                onEdit = { transaction -> showEditDialog(transaction) },
                   onDelete = { transaction -> showDeleteConfirm(transaction) }
            )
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

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
