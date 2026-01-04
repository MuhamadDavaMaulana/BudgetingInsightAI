package com.example.budgetinginsightai.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import com.example.budgetinginsightai.data.JsonManager
import com.example.budgetinginsightai.data.Transaction

class DashboardViewModel(application: Application) : AndroidViewModel(application) {
    private val jsonManager = JsonManager(application)
    val transactions = MutableLiveData<List<Transaction>>()

    init {
        loadData()
    }

    // Memuat data dari penyimpanan JSON
    fun loadData() {
        transactions.value = jsonManager.loadData()
    }

    // Menambah transaksi baru ke posisi teratas
    fun addTransaction(item: Transaction) {
        val currentList = jsonManager.loadData().toMutableList()
        currentList.add(0, item)
        saveAndRefresh(currentList)
    }

    // --- FITUR BARU: HAPUS TRANSAKSI ---
    fun deleteTransaction(transaction: Transaction) {
        val currentList = jsonManager.loadData().toMutableList()
        // Menghapus berdasarkan ID unik agar tidak salah hapus jika ada nominal yang sama
        currentList.removeAll { it.id == transaction.id }
        saveAndRefresh(currentList)
    }

    // --- FITUR BARU: EDIT TRANSAKSI ---
    fun updateTransaction(updatedItem: Transaction) {
        val currentList = jsonManager.loadData().toMutableList()
        // Mencari indeks data lama berdasarkan ID
        val index = currentList.indexOfFirst { it.id == updatedItem.id }
        if (index != -1) {
            currentList[index] = updatedItem
            saveAndRefresh(currentList)
        }
    }

    // Fungsi pembantu untuk menyimpan ke file dan memperbarui LiveData secara otomatis
    private fun saveAndRefresh(newList: List<Transaction>) {
        jsonManager.saveData(newList)
        transactions.value = newList // Langsung update LiveData untuk efisiensi
    }
}