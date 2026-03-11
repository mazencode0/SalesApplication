package com.ghostev.salesapp.fragments

import android.app.AlertDialog
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import com.ghostev.salesapp.Data.DBHelper
import com.ghostev.salesapp.R
import com.ghostev.salesapp.Utils.Product

class ProductsFragment : Fragment() {

    private lateinit var backButton: Button
    private lateinit var addButton: Button
    private lateinit var deleteButton: Button
    private lateinit var productET: EditText

    private lateinit var productSpinner: Spinner

    private lateinit var selectedProduct: String

    private lateinit var db: DBHelper

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_products, container, false)

//        backButton = findViewById(R.id.btn_back)
        addButton = view.findViewById(R.id.btn_add)
        deleteButton = view.findViewById(R.id.btn_delete_product)
        productET = view.findViewById(R.id.productNameET)
        productSpinner = view.findViewById(R.id.spinner_products)

        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {

        db = DBHelper(requireContext())

        addButton.setOnClickListener {
            AddProduct()
        }

        deleteButton.setOnClickListener {
            DeleteProduct()
        }

        SetProductsSpinner()

        productSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>,
                view: View?,
                position: Int,
                id: Long
            ) {
                selectedProduct = parent.getItemAtPosition(position).toString()
                Toast.makeText(requireContext(), "Selected: $selectedProduct", Toast.LENGTH_SHORT).show()
            }

            override fun onNothingSelected(parent: AdapterView<*>) {
                // Optional: do nothing
            }
        }
    }

    fun SetProductsSpinner(){
        val productList = db.GetProductsNames()

        if (productList.isEmpty())
            return

        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, productList)

        productSpinner.adapter = adapter
    }

    fun AddProduct() {
        db.InsertProduct(productET.text.toString())

        Toast.makeText(requireContext(), productET.text.toString(), Toast.LENGTH_SHORT).show()

        productET.setText("")


        SetProductsSpinner()
    }

    fun DeleteProduct(){
        var myProduct = db.GetCertainProduct(selectedProduct)!!
        var count = myProduct.count

        if(count != 0) {
            showDeleteWarning {
                db.DeleteWholeProduct(selectedProduct)
                Toast.makeText(requireContext(), "Deleted Product: $selectedProduct", Toast.LENGTH_SHORT).show()
                SetProductsSpinner()
            }
        }else{
            db.DeleteWholeProduct(selectedProduct)
            Toast.makeText(requireContext(), "Deleted Product: $selectedProduct", Toast.LENGTH_SHORT).show()
            SetProductsSpinner()
        }
    }

    private fun showDeleteWarning(onConfirm: () -> Unit) {
        var myProduct = db.GetCertainProduct(selectedProduct)!!

        var count = myProduct.count
        var price = myProduct.price
        var total = myProduct.count * myProduct.price

        AlertDialog.Builder(requireContext())
            .setTitle("⚠️ تحذير")
            .setMessage("هل انت متأكد من حذف المنتج: " + "( " + selectedProduct + " )" +
            "\n" + "العدد: " + count + "\n" + "السعر: " + "%.2f".format(price) + "\n" + "الإجمالي: " + total)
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
}