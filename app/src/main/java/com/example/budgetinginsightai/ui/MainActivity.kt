package com.example.budgetinginsightai.ui

import android.content.Context
import android.graphics.Color
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.ContextThemeWrapper
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.PopupMenu
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.budgetinginsightai.R
import com.example.budgetinginsightai.data.Transaction
import com.example.budgetinginsightai.utils.AiEngine
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import com.github.mikephil.charting.formatter.PercentFormatter
import com.google.android.material.button.MaterialButtonToggleGroup
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.text.DecimalFormat
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : AppCompatActivity() {

    private lateinit var viewModel: DashboardViewModel
    private lateinit var adapter: DashboardAdapter
    private lateinit var pieChart: PieChart
    private lateinit var tvTotalBalance: TextView
    private lateinit var tvExpenseStatus: TextView
    private lateinit var tvExpensePercentage: TextView

    private val aiEngine = AiEngine()
    private var isBalanceVisible = true
    private var currentBalanceFormatted = "Rp 0"
    private val decimalFormatter = DecimalFormat("#,###")

    private var currentFilterType: String? = null
    private var currentSortMode: String = "LATEST"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        initViews()
        setupViewModel()
    }

    private fun initViews() {
        pieChart = findViewById(R.id.pieChart)
        tvTotalBalance = findViewById(R.id.tvTotalBalance)
        tvExpenseStatus = findViewById(R.id.tvExpenseStatus)
        tvExpensePercentage = findViewById(R.id.tvExpensePercentage)

        val rvTransactions = findViewById<RecyclerView>(R.id.rvTransactions)
        val fabAdd = findViewById<com.google.android.material.floatingactionbutton.FloatingActionButton>(R.id.fabAdd)
        val btnHideBalance = findViewById<ImageButton>(R.id.btnHideBalance)
        val btnSort = findViewById<ImageButton>(R.id.btnSort)
        val btnFilter = findViewById<ImageButton>(R.id.btnFilter)

        adapter = DashboardAdapter(emptyList()) { transaction -> showActionDialog(transaction) }
        rvTransactions.layoutManager = LinearLayoutManager(this)
        rvTransactions.adapter = adapter

        btnHideBalance.setOnClickListener { toggleBalanceVisibility(btnHideBalance) }
        fabAdd.setOnClickListener { showTransactionDialog(null) }
        btnSort.setOnClickListener { showSortMenu(it as ImageButton) }
        btnFilter.setOnClickListener { showFilterMenu(it as ImageButton) }
    }

    private fun setupViewModel() {
        viewModel = ViewModelProvider(this)[DashboardViewModel::class.java]
        viewModel.transactions.observe(this) { data ->
            processAndDisplayData(data)
            setupPieChart(data)
            updateBalance(data)
        }
    }

    private fun processAndDisplayData(data: List<Transaction>) {
        var processedList = data

        if (currentFilterType != null) {
            processedList = processedList.filter { it.type == currentFilterType }
        }

        processedList = when (currentSortMode) {
            "HIGHEST" -> processedList.sortedByDescending { it.amount }
            "LOWEST" -> processedList.sortedBy { it.amount }
            else -> processedList.reversed() // Urutan terbaru paling atas
        }

        adapter.updateData(processedList)
    }

    private fun showSortMenu(view: ImageButton) {
        val popup = PopupMenu(this, view)
        popup.menu.add("Terbaru")
        popup.menu.add("Nominal Terbesar")
        popup.menu.add("Nominal Terkecil")
        popup.setOnMenuItemClickListener { item ->
            currentSortMode = when (item.title) {
                "Nominal Terbesar" -> "LOWEST"
                "Nominal Terkecil" -> "HIGHEST"
                else -> "LATEST"
            }
            viewModel.transactions.value?.let { processAndDisplayData(it) }
            true
        }
        popup.show()
    }

    private fun showFilterMenu(view: ImageButton) {
        val popup = PopupMenu(this, view)
        popup.menu.add("Semua Transaksi")
        popup.menu.add("Hanya Pemasukan")
        popup.menu.add("Hanya Pengeluaran")
        popup.setOnMenuItemClickListener { item ->
            currentFilterType = when (item.title) {
                "Hanya Pemasukan" -> "INCOME"
                "Hanya Pengeluaran" -> "EXPENSE"
                else -> null
            }
            viewModel.transactions.value?.let { processAndDisplayData(it) }
            true
        }
        popup.show()
    }

    private fun showActionDialog(transaction: Transaction) {
        val contextWrapper = ContextThemeWrapper(this, com.google.android.material.R.style.Theme_Material3_Light_Dialog)
        val options = arrayOf("Edit Transaksi", "Hapus Transaksi")

        MaterialAlertDialogBuilder(contextWrapper)
            .setTitle("Kelola Transaksi")
            .setIcon(android.R.drawable.ic_menu_manage)
            .setItems(options) { dialog, which ->
                when (which) {
                    0 -> showTransactionDialog(transaction)
                    1 -> showDeleteConfirmation(transaction)
                }
                dialog.dismiss()
            }
            .show()
    }

    private fun showDeleteConfirmation(transaction: Transaction) {
        val contextWrapper = ContextThemeWrapper(this, com.google.android.material.R.style.Theme_Material3_Light_Dialog)
        MaterialAlertDialogBuilder(contextWrapper)
            .setTitle("Hapus Transaksi")
            .setMessage("Hapus '${transaction.note}'? Tindakan ini permanen.")
            .setNegativeButton("Batal", null)
            .setPositiveButton("Hapus") { _, _ ->
                viewModel.deleteTransaction(transaction)
                Toast.makeText(this, "Berhasil dihapus", Toast.LENGTH_SHORT).show()
            }
            .show()
    }

    private fun showTransactionDialog(existingTransaction: Transaction?) {
        val isEdit = existingTransaction != null
        val contextWrapper = ContextThemeWrapper(this, com.google.android.material.R.style.Theme_Material3_Light_Dialog)
        val dialogLayout = layoutInflater.inflate(R.layout.dialog_add_transaction, null)

        val etAmount = dialogLayout.findViewById<EditText>(R.id.etAmount)
        val etNote = dialogLayout.findViewById<EditText>(R.id.etNote)
        val toggleGroup = dialogLayout.findViewById<MaterialButtonToggleGroup>(R.id.toggleGroupType)
        val btnExpense = dialogLayout.findViewById<Button>(R.id.btnTypeExpense)
        val btnIncome = dialogLayout.findViewById<Button>(R.id.btnTypeIncome)

        setupCurrencyFormatter(etAmount)

        if (isEdit) {
            existingTransaction?.let {
                etAmount.setText(decimalFormatter.format(it.amount).replace(",", "."))
                etNote.setText(it.note)
                if (it.type == "INCOME") {
                    toggleGroup.check(R.id.btnTypeIncome)
                    btnIncome.setBackgroundColor(Color.parseColor("#EFFFF4"))
                } else {
                    toggleGroup.check(R.id.btnTypeExpense)
                    btnExpense.setBackgroundColor(Color.parseColor("#FFEFEF"))
                }
            }
        } else {
            toggleGroup.check(R.id.btnTypeExpense)
            btnExpense.setBackgroundColor(Color.parseColor("#FFEFEF"))
        }

        val dialog = MaterialAlertDialogBuilder(contextWrapper)
            .setView(dialogLayout)
            .setTitle(if (isEdit) "Edit Transaksi" else "Tambah Transaksi")
            .setPositiveButton("Simpan", null)
            .setNegativeButton("Batal", null)
            .create()

        dialog.show()

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
            val amountStr = etAmount.text.toString().replace(".", "")
            val note = etNote.text.toString().trim()
            val checkedId = toggleGroup.checkedButtonId

            if (amountStr.isEmpty() || note.isEmpty() || checkedId == -1) {
                Toast.makeText(this, "Harap lengkapi data!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val amount = amountStr.toDouble()
            val selectedType = if (checkedId == R.id.btnTypeIncome) "INCOME" else "EXPENSE"

            // --- VALIDASI SALDO TIDAK BOLEH MINUS ---
            if (selectedType == "EXPENSE") {
                val currentData = viewModel.transactions.value ?: emptyList()
                val totalIncome = currentData.filter { it.type == "INCOME" }.sumOf { it.amount }
                val totalExpense = currentData.filter { it.type == "EXPENSE" }.sumOf { it.amount }

                var availableBalance = totalIncome - totalExpense
                // Jika edit, kembalikan dulu nominal lama ke saldo tersedia
                if (isEdit) availableBalance += existingTransaction!!.amount

                if (amount > availableBalance) {
                    Toast.makeText(this, "Saldo tidak cukup! Sisa: Rp ${decimalFormatter.format(availableBalance)}", Toast.LENGTH_LONG).show()
                    return@setOnClickListener
                }
            }

            val category = if (selectedType == "INCOME") "Pemasukan" else aiEngine.suggestCategory(note)

            if (isEdit) {
                viewModel.updateTransaction(existingTransaction!!.copy(amount = amount, note = note, type = selectedType, category = category))
            } else {
                viewModel.addTransaction(Transaction(id = UUID.randomUUID().toString(), amount = amount, category = category,
                    date = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date()), note = note, type = selectedType))
            }
            dialog.dismiss()
        }
    }

    private fun setupCurrencyFormatter(editText: EditText) {
        editText.addTextChangedListener(object : TextWatcher {
            private var current = ""
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                if (s.toString() != current) {
                    editText.removeTextChangedListener(this)
                    val cleanString = s.toString().replace(".", "")
                    if (cleanString.isNotEmpty()) {
                        try {
                            val formatted = decimalFormatter.format(cleanString.toDouble()).replace(",", ".")
                            current = formatted
                            editText.setText(formatted)
                            editText.setSelection(formatted.length)
                        } catch (e: Exception) { }
                    }
                    editText.addTextChangedListener(this)
                }
            }
        })
    }

    private fun toggleBalanceVisibility(button: ImageButton) {
        isBalanceVisible = !isBalanceVisible
        button.setImageResource(if (isBalanceVisible) R.drawable.ic_visibility else R.drawable.ic_visibility_off)
        updateBalance(viewModel.transactions.value ?: emptyList())
    }

    private fun updateBalance(data: List<Transaction>) {
        val totalIncome = data.filter { it.type == "INCOME" }.sumOf { it.amount }
        val totalExpense = data.filter { it.type == "EXPENSE" }.sumOf { it.amount }
        val balance = totalIncome - totalExpense

        val formatRupiah = NumberFormat.getCurrencyInstance(Locale("in", "ID"))
        currentBalanceFormatted = formatRupiah.format(balance).replace(",00", "")

        tvTotalBalance.text = if (isBalanceVisible) currentBalanceFormatted else "Rp ••••••••"
        tvTotalBalance.setTextColor(if (balance < 0) Color.RED else Color.WHITE)

        if (totalIncome > 0) {
            val percentage = (totalExpense / totalIncome) * 100
            tvExpensePercentage.text = String.format("%.1f%%", percentage)
            tvExpenseStatus.text = when {
                percentage <= 30 -> "Status: Sangat Hemat 😊"
                percentage <= 60 -> "Status: Wajar 👍"
                percentage <= 85 -> "Status: Waspada! ⚠️"
                else -> "Status: Boros / Limit! 🚨"
            }
        } else {
            tvExpensePercentage.text = if (totalExpense > 0) "100%" else "0%"
            tvExpenseStatus.text = if (totalExpense > 0) "Status: Defisit! ❗" else "Status: Belum ada data"
        }
    }

    private fun setupPieChart(data: List<Transaction>) {
        if (data.isEmpty()) { pieChart.clear(); pieChart.invalidate(); return }
        val totalIncome = data.filter { it.type == "INCOME" }.sumOf { it.amount }.toFloat()
        val totalExpense = data.filter { it.type == "EXPENSE" }.sumOf { it.amount }.toFloat()
        val entries = ArrayList<PieEntry>().apply {
            if (totalIncome > 0) add(PieEntry(totalIncome, "Masuk"))
            if (totalExpense > 0) add(PieEntry(totalExpense, "Keluar"))
        }

        pieChart.apply {
            this.data = PieData(PieDataSet(entries, "").apply {
                colors = arrayListOf(Color.parseColor("#2ECC71"), Color.parseColor("#FF7675"))
                valueTextColor = Color.WHITE; valueTextSize = 12f
            }).apply { setValueFormatter(PercentFormatter(pieChart)) }
            setUsePercentValues(true); description.isEnabled = false; centerText = "Arus Kas"
            setHoleColor(Color.TRANSPARENT); animateY(1000); invalidate()
        }
    }
}