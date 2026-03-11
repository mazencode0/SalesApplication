package com.ghostev.salesapp

import android.app.AlertDialog
import android.content.Intent
import android.icu.util.Calendar
import android.os.Bundle
import android.view.MotionEvent
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.ghostev.salesapp.Data.DBHelper
import com.ghostev.salesapp.Utils.Transaction
import com.ghostev.salesapp.fragments.BankFragment
import java.time.LocalDate

class BuyActivity : AppCompatActivity() {
    private lateinit var buyButton: Button
    private lateinit var backButton: ImageButton;
    private lateinit var productSpinner: Spinner
    private lateinit var productsET: AutoCompleteTextView
    private lateinit var countET: EditText
    private lateinit var priceET: EditText
    private lateinit var costET: EditText

    private lateinit var selectedProduct: String

    private lateinit var db: DBHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_buy)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.buyActivity)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        buyButton = findViewById(R.id.btn_confirm_sale)
        backButton = findViewById(R.id.btn_back)
        //productSpinner = findViewById(R.id.spinner_product_type)
        productsET = findViewById(R.id.ET_product_type)
        countET = findViewById(R.id.et_product_quantity)
        priceET = findViewById(R.id.et_product_price)
        costET = findViewById(R.id.et_product_cost)

        costET.setText("0")

        db = DBHelper(this)

        //SetProductsSpinner()
        SetProductsAutoCompText()

        buyButton.setOnClickListener {
            var myInitialCount = countET.text.toString().toIntOrNull() ?: 0

            var spentMoney = (priceET.text.toString().toFloat() * myInitialCount) + costET.text.toString().toFloat()

            if(spentMoney <= BankFragment.ReadMoney(this)) {
                BuyProducts()
            }else{
                var neededMoney: Float = spentMoney - BankFragment.ReadMoney(this)
                NoFundsWarning(neededMoney)
            }
        }

        backButton.setOnClickListener {
            BackToMainPage()
        }


    }

    fun SetProductsAutoCompText(){
        val productsList = db.GetProductsNames()

        if(productsList.isEmpty()){
            Toast.makeText(this, "لا يوجد منتجات..", Toast.LENGTH_SHORT).show()
        }

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_dropdown_item_1line,
            productsList
        )

        productsET.setAdapter(adapter)
        productsET.threshold = 1

        productsET.setOnItemClickListener { parent, view, position, id ->
            selectedProduct = productsList[position]

            //clientsText.setSelection(clientsText.text.length)
            //Toast.makeText(this, selectedClient.id.toString(), Toast.LENGTH_SHORT).show()
        }
    }


    fun SetProductsSpinner(){
        val productList = db.GetProductsNames()

        if (productList.isEmpty()) {
            Toast.makeText(this, "No products found!", Toast.LENGTH_SHORT).show()
            return
        }

        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, productList)

        productSpinner.adapter = adapter
    }

    fun BackToMainPage() {
        finish()
    }

    fun BuyProducts(){
        if(priceET.text.toString() == ""
            || costET.text.toString() == ""
            || countET.text.toString() == ""
            || productsET.text.isEmpty()
            || priceET.text.toString().toFloat() == 0f
            || countET.text.toString().toFloat() == 0f){
            Toast.makeText(this@BuyActivity, "ادخل جميع الخانات", Toast.LENGTH_SHORT).show()
            return
        }

        var myProduct = db.GetCertainProduct(selectedProduct)

        var oldCount = myProduct!!.count
        var oldPrice = myProduct!!.price

        var myInitialCount = countET.text.toString().toIntOrNull() ?: 0

        var newCount = oldCount + myInitialCount

        //old code if we are putting the whole price of the BUY
        //var newPrice = (priceET.text.toString().toDouble() + costET.text.toString().toDouble()) / countET.text.toString().toDouble()

        var newPrice = priceET.text.toString().toDouble() + (costET.text.toString().toDouble() / myInitialCount)

        var avgPrice: Double = 0.0

        if(oldPrice != 0.0){
            avgPrice = (oldPrice + newPrice) / 2
        }else{
            avgPrice = newPrice
        }

        var totatlPrice = newCount * avgPrice

        if(myProduct.count != 0)
            db.UpdateProduct(myProduct.id.toInt(), newCount, avgPrice, totatlPrice)
        else
            db.UpdateProduct(myProduct.id.toInt(), newCount, newPrice, totatlPrice)

        var spentMoney = (priceET.text.toString().toFloat() * myInitialCount) + costET.text.toString().toFloat()

        BankFragment.EditMoney(this, -spentMoney)

        var transaction = Transaction(
            null,
            MainActivity.GetToday(),
            "شراء",
            selectedProduct,
            "لا عميل",
            countET.text.toString().toInt(),
            newCount,
            newPrice.toFloat(),
            0f,
            spentMoney,
            "%.2f".format(BankFragment.ReadMoney(this)).toFloat()
        )

        db.InsertTransaction(transaction)

        finish()
    }

    private fun NoFundsWarning(neededMoney: Float) {
        AlertDialog.Builder(this)
            .setTitle("⚠️ تحذير")
            .setMessage("لا توجد سيولة كافية" + "\n" + "تحتاج: " + neededMoney.toString()  + "  لإتمام العملية")
            .setNegativeButton("إلغاء") { dialog, _ ->
                dialog.dismiss()
            }
            .setCancelable(false)
            .show()
    }
}