package com.example.e_raqib

import java.io.Serializable

data class Transaction(
    val id: Long = System.currentTimeMillis(),
    val type: String,          // "Pemasukan" atau "Pengeluaran"
    val method: String,        // "Cash" atau "Bank"
    val amount: Long,
    val category: String,
    val description: String,
    val date: String
) : Serializable
