package com.ghostev.salesapp.fragments

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.ghostev.salesapp.Data.DBHelper
import com.ghostev.salesapp.ProductsData.ProductsDataAdapter
import com.ghostev.salesapp.R

class ProductsDataFragment : Fragment() {

    private lateinit var db: DBHelper

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_products_data, container, false)
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {

        val recyclerView = view.findViewById<RecyclerView>(R.id.recyclerViewProducts)

        db = DBHelper(requireContext())

        val ProductsList = db.GetListOfProductsData()

        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = ProductsDataAdapter(ProductsList)
    }

}