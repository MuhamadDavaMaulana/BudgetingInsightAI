package com.example.budgetinginsightai.data

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.io.File

class JsonManager(private val context: Context) {
    private val fileName = "transactions.json"
    private val gson = Gson()

    fun saveData(transactions: List<Transaction>) {
        val jsonString = gson.toJson(transactions)
        context.openFileOutput(fileName, Context.MODE_PRIVATE).use {
            it.write(jsonString.toByteArray())
        }
    }

    fun loadData(): List<Transaction> {
        val file = File(context.filesDir, fileName)
        if (!file.exists()) return emptyList()

        val jsonString = file.readText()
        val itemType = object : TypeToken<List<Transaction>>() {}.type
        return gson.fromJson(jsonString, itemType)
    }
}