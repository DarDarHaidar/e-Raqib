package com.example.e_raqib

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase

object FirebaseRepository {

    private val db: FirebaseFirestore = Firebase.firestore
    private val collection = db.collection("transactions")

    // Simpan transaksi baru
    fun saveTransaction(transaction: Transaction, onSuccess: () -> Unit, onError: (String) -> Unit) {
        val data = hashMapOf(
            "id"          to transaction.id,
            "type"        to transaction.type,
            "method"      to transaction.method,
            "amount"      to transaction.amount,
            "category"    to transaction.category,
            "description" to transaction.description,
            "date"        to transaction.date,
            "createdAt"   to com.google.firebase.Timestamp.now()
        )
        collection.document(transaction.id.toString())
            .set(data)
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { e -> onError(e.message ?: "Gagal menyimpan") }
    }

    // Ambil semua transaksi, diurutkan dari terbaru
    fun getTransactions(onResult: (List<Transaction>) -> Unit, onError: (String) -> Unit) {
        collection
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .get()
            .addOnSuccessListener { snapshot ->
                val list = snapshot.documents.mapNotNull { doc ->
                    try {
                        Transaction(
                            id          = doc.getLong("id") ?: 0L,
                            type        = doc.getString("type") ?: "",
                            method      = doc.getString("method") ?: "",
                            amount      = doc.getLong("amount") ?: 0L,
                            category    = doc.getString("category") ?: "",
                            description = doc.getString("description") ?: "",
                            date        = doc.getString("date") ?: ""
                        )
                    } catch (e: Exception) { null }
                }
                // Sync ke local store supaya fungsi hitung saldo tetap jalan
                TransactionStore.transactions.clear()
                TransactionStore.transactions.addAll(list)
                onResult(list)
            }
            .addOnFailureListener { e -> onError(e.message ?: "Gagal mengambil data") }
    }

    // Hapus transaksi
    fun deleteTransaction(id: Long, onSuccess: () -> Unit, onError: (String) -> Unit) {
        collection.document(id.toString())
            .delete()
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { e -> onError(e.message ?: "Gagal menghapus") }
    }

    // Listen realtime (opsional - auto update saat ada perubahan)
    fun listenTransactions(onUpdate: (List<Transaction>) -> Unit) {
        collection
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, _ ->
                if (snapshot == null) return@addSnapshotListener
                val list = snapshot.documents.mapNotNull { doc ->
                    try {
                        Transaction(
                            id          = doc.getLong("id") ?: 0L,
                            type        = doc.getString("type") ?: "",
                            method      = doc.getString("method") ?: "",
                            amount      = doc.getLong("amount") ?: 0L,
                            category    = doc.getString("category") ?: "",
                            description = doc.getString("description") ?: "",
                            date        = doc.getString("date") ?: ""
                        )
                    } catch (e: Exception) { null }
                }
                TransactionStore.transactions.clear()
                TransactionStore.transactions.addAll(list)
                onUpdate(list)
            }
    }
}