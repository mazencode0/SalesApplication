package com.ghostev.salesapp.ProductsData

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.ghostev.salesapp.Data.DBHelper
import com.ghostev.salesapp.R
import com.ghostev.salesapp.Utils.Product
import com.ghostev.salesapp.Utils.Transaction

class ProductsDataAdapter(private val products: MutableList<Product>) :
    RecyclerView.Adapter<ProductsDataAdapter.ViewHolder>() {

    private lateinit var db: DBHelper

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_product_row, parent, false)

        return ViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: ViewHolder,
        position: Int
    ) {
        holder.nameText.text = products[position].name
        holder.countText.text = products[position].count.toString()
        holder.priceText.text = "%.2f".format(products[position].price)
        holder.totalText.text = "%.2f".format(products[position].count * products[position].price)
    }

    override fun getItemCount(): Int {
        return products.count()
    }

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView){
        val nameText: TextView = itemView.findViewById(R.id.tv_product_name)
        val countText: TextView = itemView.findViewById(R.id.tv_quantity)
        val priceText: TextView = itemView.findViewById(R.id.tv_price)
        val totalText: TextView = itemView.findViewById(R.id.tv_total)

    }



}