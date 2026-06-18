package com.example.e_raqib

object TransactionStore {
    val transactions = mutableListOf<Transaction>()

    fun getTotalSaldo(): Long {
        val income = transactions.filter { it.type == "Pemasukan" }.sumOf { it.amount }
        val expense = transactions.filter { it.type == "Pengeluaran" }.sumOf { it.amount }
        return income - expense
    }

    fun getSaldoBank(): Long {
        val income = transactions.filter { it.type == "Pemasukan" && it.method == "Bank" }.sumOf { it.amount }
        val expense = transactions.filter { it.type == "Pengeluaran" && it.method == "Bank" }.sumOf { it.amount }
        return income - expense
    }

    fun getSaldoCash(): Long {
        val income = transactions.filter { it.type == "Pemasukan" && it.method == "Cash" }.sumOf { it.amount }
        val expense = transactions.filter { it.type == "Pengeluaran" && it.method == "Cash" }.sumOf { it.amount }
        return income - expense
    }

    fun getTotalPemasukan(): Long = transactions.filter { it.type == "Pemasukan" }.sumOf { it.amount }
    fun getTotalPengeluaran(): Long = transactions.filter { it.type == "Pengeluaran" }.sumOf { it.amount }
}
