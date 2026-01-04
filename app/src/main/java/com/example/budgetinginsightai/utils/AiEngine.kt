package com.example.budgetinginsightai.utils

import com.example.budgetinginsightai.data.Transaction

class AiEngine {
    // AI Suggestion: Menebak kategori berdasarkan kata kunci
    fun suggestCategory(note: String): String {
        val lowerNote = note.lowercase()
        return when {
            lowerNote.contains("makan") || lowerNote.contains("kopi") -> "Konsumsi"
            lowerNote.contains("bensin") || lowerNote.contains("ojek") -> "Transport"
            lowerNote.contains("listrik") || lowerNote.contains("air") -> "Tagihan"
            else -> "Lain-lain"
        }
    }

    // AI Prediction: Analisis pengeluaran
    fun getInsight(list: List<Transaction>): String {
        if (list.isEmpty()) return "Belum ada data untuk dianalisis."

        val totalAmount = list.sumOf { it.amount }
        val limit = 1000000.0 // Contoh limit 1 juta

        return when {
            totalAmount > limit -> "⚠️ AI Warning: Pengeluaran melampaui limit! Kurangi belanja non-esensial."
            totalAmount > limit * 0.8 -> "🔔 AI Alert: Anda sudah menggunakan 80% anggaran bulanan."
            else -> "✅ Keuangan aman. Pola belanja Anda sangat baik bulan ini!"
        }
    }
}