package com.ghostev.salesapp.fragments

import android.app.AlertDialog
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.ghostev.salesapp.Data.DBHelper
import com.ghostev.salesapp.ProductsData.ProductsDataAdapter
import com.ghostev.salesapp.R
import com.ghostev.salesapp.Transactions.TransactionAdapter
import com.ghostev.salesapp.Utils.Client
import com.ghostev.salesapp.Utils.Transaction
import kotlinx.coroutines.selects.select

class TransactionsFragment : Fragment() {

    private lateinit var db: DBHelper
    private lateinit var transactionsList: MutableList<Transaction>

    // Filter Variables
    private var originalList: ArrayList<Transaction> = ArrayList() // Keeps a copy of all data
    private lateinit var etSearch: com.google.android.material.textfield.TextInputEditText
    private lateinit var chipDate: com.google.android.material.chip.Chip
    private lateinit var chipType: com.google.android.material.chip.Chip
    private lateinit var chipClear: com.google.android.material.chip.Chip

    // Filter State Holders
    private var currentSearchText: String = ""
    private var currentTypeFilter: String? = null
    private var startDateFilter: Long? = null
    private var endDateFilter: Long? = null


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_transactions, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {

        val recyclerView = view.findViewById<RecyclerView>(R.id.transactionsRecyclerView)

        db = DBHelper(requireContext().applicationContext)

        transactionsList = db.GetAllTransactions().toMutableList()

        originalList.clear()
        originalList.addAll(transactionsList)

        etSearch = view.findViewById(R.id.etSearch)
        chipDate = view.findViewById(R.id.chipDate)
        chipType = view.findViewById(R.id.chipType)
        chipClear = view.findViewById(R.id.chipClear)



        lateinit var adapter: TransactionAdapter

            // Create ONLY ONE adapter
            adapter = TransactionAdapter(requireContext(), transactionsList) { transaction ->
                var myProduct = db.GetCertainProduct(transaction.name)

                if (myProduct != null) {

                    var oldPrice: Double = 0.toDouble()
                    oldPrice = 2 * myProduct.price - transaction.unitPrice

                    if (transaction.kind.equals("بيع")) {
                        var newCount = transaction.remainingCount + transaction.count

                        db.UpdateProduct(
                            myProduct.id.toInt(),
                            newCount,
                            myProduct.price,
                            myProduct.price * newCount
                        )

                        val client = db.GetOneClient(transaction.client)

                        if (client != null) {
                            client.buy_times--
                            client.money_spent -= transaction.totalMoney

                            var profit =
                                transaction.totalMoney - (transaction.count * transaction.unitPrice)
                            client.my_profit -= profit

                            db.UpdateClient(client)
                        }

                        BankFragment.EditMoney(requireContext(), -transaction.totalMoney)
                    } else {
                        var newCount = transaction.remainingCount - transaction.count

                        if(newCount == 0)
                           db.UpdateProduct(myProduct.id.toInt(), newCount, 0.toDouble(), oldPrice.toDouble() * newCount)
                        else
                            db.UpdateProduct(myProduct.id.toInt(), newCount, oldPrice.toDouble(), oldPrice.toDouble() * newCount)

                        BankFragment.EditMoney(requireContext(), transaction.totalMoney)
                    }
                }

                // Delete from database
                db.DeleteTransaction(transaction.id!!)

                // Delete from list
                transactionsList.remove(transaction)

                // Refresh RecyclerView
                adapter.notifyDataSetChanged()
            }

            SetupFilterListeners(adapter)

            recyclerView.layoutManager = LinearLayoutManager(requireContext())
            recyclerView.adapter = adapter
    }

    private fun SetupFilterListeners(adapter: TransactionAdapter){
        chipDate.setOnClickListener {
            val datePicker = com.google.android.material.datepicker.MaterialDatePicker.Builder.dateRangePicker()
                .setTitleText("Select Date Range")
                .build()

            datePicker.addOnPositiveButtonClickListener { selection ->
              startDateFilter = selection.first
              endDateFilter = selection.second

              val sdf = java.text.SimpleDateFormat("dd/MM", java.util.Locale.getDefault())
              chipDate.text = "${sdf.format(java.util.Date(startDateFilter!!))} - ${sdf.format(java.util.Date(endDateFilter!!))}"

              applyFilters(adapter)
            }

            datePicker.show(parentFragmentManager, "DATE_PICKER")

        }
    }

    private fun applyFilters(adapter: TransactionAdapter) {
        val filteredList = originalList.filter { transaction ->

            // Filter 1: Search (Checks Client Name OR Product Name)
            val matchSearch = if (currentSearchText.isEmpty()) true else {
                transaction.client.contains(currentSearchText, ignoreCase = true) ||
                        transaction.name.contains(currentSearchText, ignoreCase = true)
            }

            // Filter 2: Type
            val matchType = if (currentTypeFilter == null) true else {
                transaction.kind == currentTypeFilter
            }

            // Filter 3: Date Range
            val matchDate = if (startDateFilter == null || endDateFilter == null) true else {
                val transDateMillis = parseDateToMillis(transaction.date)
                transDateMillis in startDateFilter!!..endDateFilter!!
            }

            matchSearch && matchType && matchDate
        }

        // Show Clear Button if any filter is active
        if (currentSearchText.isNotEmpty() || currentTypeFilter != null || startDateFilter != null) {
            chipClear.visibility = View.VISIBLE
        } else {
            chipClear.visibility = View.GONE
        }

        // Update the Adapter
        adapter.UpdateData(filteredList)
    }

    private fun parseDateToMillis(dateString: String): Long {
        return try {
            // IMPORTANT: Change "yyyy/MM/dd" to match how you save dates in your DB
            val sdf = java.text.SimpleDateFormat("yyyy/MM/dd", java.util.Locale.US)
            sdf.parse(dateString)?.time ?: 0L
        } catch (e: Exception) {
            0L
        }
    }

}