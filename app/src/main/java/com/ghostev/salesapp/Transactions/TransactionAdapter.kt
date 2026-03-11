package com.ghostev.salesapp.Transactions

import android.app.AlertDialog
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.ghostev.salesapp.ProductsData.ProductsDataAdapter.ViewHolder
import com.ghostev.salesapp.R
import com.ghostev.salesapp.Utils.Transaction

class TransactionAdapter(
    private val context: Context,
    private val Transactions: MutableList<Transaction>,
    private val onDeleteClick: (Transaction) -> Unit)
    : RecyclerView.Adapter<TransactionAdapter.ViewHolder>()
{
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_transaction_row, parent, false)

        return ViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: ViewHolder,
        position: Int
    ) {
        var transaction: Transaction = Transactions[position]

        holder.dateText.text = transaction.date
        holder.kindText.text = transaction.kind
        holder.nameText.text = transaction.name
        holder.clientText.text = transaction.client
        holder.countText.text = transaction.count.toString()
        holder.remainingText.text = transaction.remainingCount.toString()
        holder.unitPriceText.text = transaction.unitPrice.toString()
        holder.profitText.text = transaction.profit.toString()
        holder.totalPriceText.text = transaction.totalMoney.toString()
        holder.remainingMoneyText.text = transaction.remainingMoney.toString()


        holder.deleteBtn.setOnClickListener {
            ShowDeleteWarning() {
                onDeleteClick(transaction)
            }
        }
    }


    private fun ShowDeleteWarning(onConfirm: () -> Unit) {
        AlertDialog.Builder(context)
            .setTitle("⚠️ تحذير")
            .setMessage("هل انت متأكد من حذف العملية ؟")
            .setPositiveButton("حذف") { dialog, _ ->
                onConfirm()
                dialog.dismiss()
            }
            .setNegativeButton("إلغاء") { dialog, _ ->
                dialog.dismiss()
            }
            .setCancelable(false)
            .show()
    }

    override fun getItemCount(): Int {
        return Transactions.count()
    }

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView){
        val dateText: TextView = itemView.findViewById(R.id.txtDate)
        val kindText: TextView = itemView.findViewById(R.id.txtKind)
        val nameText: TextView = itemView.findViewById(R.id.txtProduct)
        val clientText: TextView = itemView.findViewById(R.id.txtClient)
        val countText: TextView = itemView.findViewById(R.id.txtCount)
        val remainingText: TextView = itemView.findViewById(R.id.txtRemaining)
        val unitPriceText: TextView = itemView.findViewById(R.id.txtUnitPrice)
        val profitText: TextView = itemView.findViewById(R.id.txtProfit)
        val totalPriceText: TextView = itemView.findViewById(R.id.txtTotalPrice)
        val remainingMoneyText: TextView = itemView.findViewById(R.id.txtMyMoney)

        val deleteBtn: Button = itemView.findViewById(R.id.btnDelete)

    }

    fun UpdateData(newTransactions: List<Transaction>) {
        Transactions.clear()
        Transactions.addAll(newTransactions)
        notifyDataSetChanged()
    }
}