package com.example.budgetinginsightai.data

/**
 * Data class untuk merepresentasikan satu transaksi.
 * Menambahkan field 'type' untuk membedakan pemasukan dan pengeluaran.
 */
data class Transaction(
    val id: String,
    val amount: Double,
    val category: String,
    val date: String,
    val note: String,
    val type: String // "INCOME" untuk Pemasukan, "EXPENSE" untuk Pengeluaran
)