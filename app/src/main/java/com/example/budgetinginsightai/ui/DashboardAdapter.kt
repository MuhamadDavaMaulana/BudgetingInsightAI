package com.example.budgetinginsightai.ui

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.budgetinginsightai.R
import com.example.budgetinginsightai.data.Transaction
import java.text.NumberFormat
import java.util.Locale

class DashboardAdapter(
    private var list: List<Transaction>,
    private val onItemLongClick: (Transaction) -> Unit
) : RecyclerView.Adapter<DashboardAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvNote: TextView = view.findViewById(R.id.tvNote)
        val tvDateCategory: TextView = view.findViewById(R.id.tvDateCategory)
        val tvAmount: TextView = view.findViewById(R.id.tvAmount)
        val colorBar: View = view.findViewById(R.id.viewCategoryColor)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        // Mengembang layout item_transaction yang sudah kita perbarui (putih/terang)
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_transaction, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = list[position]

        // 1. Setup Teks Judul (Hitam agar kontras dengan card putih)
        holder.tvNote.text = item.note
        holder.tvNote.setTextColor(Color.parseColor("#1A1C1E"))

        // 2. Setup Sub-teks (Abu-abu gelap)
        holder.tvDateCategory.text = "${item.date} • ${item.category}"
        holder.tvDateCategory.setTextColor(Color.parseColor("#74777F"))

        // 3. Format Mata Uang Rupiah
        val localeID = Locale("in", "ID")
        val formatRupiah = NumberFormat.getCurrencyInstance(localeID)

        // 4. Logika Warna Dinamis berdasarkan Tipe Transaksi
        if (item.type == "INCOME") {
            // Hijau Tua (Senada dengan Pie Chart Masuk)
            val incomeColor = Color.parseColor("#1B5E20")

            holder.tvAmount.text = "+ ${formatRupiah.format(item.amount)}"
            holder.tvAmount.setTextColor(incomeColor)
            holder.colorBar.setBackgroundColor(incomeColor)
        } else {
            // Merah Tua (Senada dengan Pie Chart Keluar)
            val expenseColor = Color.parseColor("#C62828")

            holder.tvAmount.text = "- ${formatRupiah.format(item.amount)}"
            holder.tvAmount.setTextColor(expenseColor)

            // Warna Bar Samping berdasarkan Kategori AI
            when (item.category) {
                "Konsumsi" -> holder.colorBar.setBackgroundColor(Color.parseColor("#F39C12")) // Oranye
                "Transport" -> holder.colorBar.setBackgroundColor(Color.parseColor("#2980B9")) // Biru
                "Belanja" -> holder.colorBar.setBackgroundColor(Color.parseColor("#8E44AD")) // Ungu
                else -> holder.colorBar.setBackgroundColor(expenseColor) // Default Merah
            }
        }

        // 5. Listener Long Click untuk Edit & Hapus
        holder.itemView.setOnLongClickListener {
            onItemLongClick(item)
            true
        }
    }

    override fun getItemCount(): Int = list.size

    fun updateData(newList: List<Transaction>) {
        // Reversed agar transaksi terbaru muncul paling atas
        list = newList.reversed()
        notifyDataSetChanged()
    }
}