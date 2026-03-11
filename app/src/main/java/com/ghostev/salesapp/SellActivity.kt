package com.ghostev.salesapp

import android.app.AlertDialog
import android.app.Fragment
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.WindowManager
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ScrollView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.ghostev.salesapp.Data.DBHelper
import com.ghostev.salesapp.Utils.Client
import com.ghostev.salesapp.Utils.Product
import com.ghostev.salesapp.Utils.Transaction
import com.ghostev.salesapp.fragments.BankFragment
import com.google.android.material.internal.CheckableImageButton

class SellActivity : AppCompatActivity() {

    private lateinit var sellButton: Button
    private lateinit var checkButton: Button
    private lateinit var backButton: ImageButton;
    private lateinit var productSpinner: Spinner
    private lateinit var productListET: AutoCompleteTextView

    private lateinit var countET: EditText
    private lateinit var priceET: EditText
    private lateinit var clientsText: AutoCompleteTextView

    private lateinit var oneItemPriceTV: TextView
    private lateinit var profitPerItemTV: TextView
    private lateinit var totalProfitTV: TextView

    private lateinit var selectedProduct: String
    private lateinit var currentProduct: Product

    private lateinit var db: DBHelper

    private lateinit var selectedClient: Client

    //Calculator
    private lateinit var checkAns: Button
    private lateinit var num1: EditText
    private lateinit var num2: EditText
    private lateinit var ans: TextView


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_sale)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.sellActivity)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        clientsText = findViewById(R.id.actv_clients)
        sellButton = findViewById(R.id.btn_confirm_sell)
        backButton = findViewById(R.id.btn_back)
        checkButton = findViewById(R.id.btn_check_price)

        //productSpinner = findViewById(R.id.spinner_product_type)
        productListET = findViewById(R.id.products_type_ET)

        countET = findViewById(R.id.et_product_quantity)
        priceET = findViewById(R.id.et_sell_price)

        oneItemPriceTV = findViewById(R.id.tv_unit_price)
        profitPerItemTV = findViewById(R.id.tv_profit_per_unit)
        totalProfitTV = findViewById(R.id.tv_total_profit)

        checkAns = findViewById(R.id.checkButton2)
        num1 = findViewById(R.id.num1)
        num2 = findViewById(R.id.num2)
        ans = findViewById(R.id.answerTxt)

        db = DBHelper(this)

        val scrollView = findViewById<ScrollView>(R.id.sellActivity)

//        productSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
//            override fun onItemSelected(
//                parent: AdapterView<*>, view: View?, position: Int, id: Long
//            ) {
//                selectedProduct = parent.getItemAtPosition(position).toString()
//                Toast.makeText(this@SellActivity, "Selected: $selectedProduct", Toast.LENGTH_SHORT)
//                    .show()
//
//                currentProduct = db.GetCertainProduct(selectedProduct)!!
//                CheckPrice()
//            }
//
//            override fun onNothingSelected(parent: AdapterView<*>) {
//                // Optional: do nothing
//            }
//        }

        SettingClientList()
        //SetProductsSpinner()
        SetProductsList()

        backButton.setOnClickListener {
            finish()
        }

        checkButton.setOnClickListener {
            CheckPrice()
        }

        sellButton.setOnClickListener {

            if (priceET.text.toString().isEmpty() || countET.text.toString()
                    .isEmpty() || clientsText.text.toString()
                    .isEmpty() || productListET.text.toString().isEmpty()
            ) {
                Toast.makeText(this@SellActivity, "ادخل جميع الخانات", Toast.LENGTH_SHORT).show()
            } else {
                val count = countET.text.toString().toInt()
                val myCount = currentProduct.count

                if (myCount >= count) {
                    SellWarning { SellProduct() }
                } else {
                    GoodsNeededWarning()
                }
            }
        }

        checkAns.setOnClickListener {

            if (!num1.text.isEmpty() && !num2.text.isEmpty()) {
                var Number1 = num1.text.toString().toDouble()
                var Number2 = num2.text.toString().toDouble()

                var finalAnswer = Number1 * Number2
                ans.text = "الناتج: " + "%.2f".format(finalAnswer.toString().toDouble())

            } else {
                Toast.makeText(this@SellActivity, "ادخل جميع الخانات..", Toast.LENGTH_SHORT).show()
            }
        }

        num1.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) {
                scrollView.post {
                    scrollView.smoothScrollTo(0, num1.bottom)
                }
            }
        }

        num2.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) {
                scrollView.post {
                    scrollView.smoothScrollTo(0, num2.bottom)
                }
            }
        }

    }

    fun SetProductsSpinner() {
        val productList = db.GetProductsNames()

        if (productList.isEmpty()) {
            Toast.makeText(this, "No products found!", Toast.LENGTH_SHORT).show()
            return
        }

        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, productList)

        productSpinner.adapter = adapter
    }

    fun SetProductsList() {
        val productsList = db.GetProductsNames()

        if (productsList.isEmpty()) {
            Toast.makeText(this, "No products found!", Toast.LENGTH_SHORT).show()
            return
        }

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_dropdown_item_1line,
            productsList
        )

        productListET.setAdapter(adapter)
        productListET.threshold = 1

        productListET.setOnItemClickListener { parent, view, position, id ->
            selectedProduct = productsList[position]
            currentProduct = db.GetCertainProduct(selectedProduct)!!

            productListET.setText(selectedProduct)
            //clientsText.setSelection(clientsText.text.length)

            //Toast.makeText(this, selectedClient.id.toString(), Toast.LENGTH_SHORT).show()
        }

    }

    fun CheckPrice() {
        if (priceET.text.toString().isEmpty() || countET.text.toString().isEmpty()) {
            Toast.makeText(this@SellActivity, "ادخل جميع الخانات", Toast.LENGTH_SHORT).show()
            return
        }

        val count = countET.text.toString().toInt()
        val sellPrice = priceET.text.toString().toDouble() / count
        val profitPerUnit = sellPrice - currentProduct.price
        val totalProfit = profitPerUnit * count

        oneItemPriceTV.text = "سعر الوحدة: %.2f جنيه".format(sellPrice)
        profitPerItemTV.text = "المكسب لكل وحدة: %.2f جنيه".format(profitPerUnit)
        totalProfitTV.text = "إجمالي المكسب: %.2f جنيه".format(totalProfit)

    }

    fun SellProduct() {
        if (priceET.text.toString().isEmpty() || countET.text.toString()
                .isEmpty() || clientsText.text.toString().isEmpty() || productListET.text.toString()
                .isEmpty()
        ) {
            Toast.makeText(this@SellActivity, "ادخل جميع الخانات", Toast.LENGTH_SHORT).show()
            return
        }

        val count = countET.text.toString().toInt()

        val newCount = currentProduct.count - count

        val totalPrice = newCount * currentProduct.price

        val revenue = priceET.text.toString().toFloat()

        val selledUnitPrice = revenue / count

        val sellPrice = priceET.text.toString().toDouble() / count
        val profitPerUnit = sellPrice - currentProduct.price

        val profit: Float = profitPerUnit.toFloat() * count

        db.UpdateProduct(currentProduct.id.toInt(), newCount, currentProduct.price, totalPrice)


        BankFragment.EditMoney(this, priceET.text.toString().toFloat())

        var transaction = Transaction(
            null,
            MainActivity.GetToday(),
            "بيع",
            selectedProduct,
            selectedClient.name,
            count,
            newCount,
            "%.2f".format(selledUnitPrice).toFloat(),
            profit,
            "%.2f".format(revenue).toFloat(),
            BankFragment.ReadMoney(this)
        )

        db.InsertTransaction(transaction)

        val totalProfit = profitPerUnit * count

        var updatedClient = selectedClient

        updatedClient.money_spent += priceET.text.toString().toFloat()
        updatedClient.buy_times++
        updatedClient.my_profit += totalProfit.toFloat()

        Toast.makeText(this, updatedClient.my_profit.toString(), Toast.LENGTH_SHORT).show()

        db.UpdateClient(updatedClient)

        finish()
    }

    private fun SellWarning(onConfirm: () -> Unit) {
        AlertDialog.Builder(this)
            .setTitle("⚠️ تحذير")
            .setMessage("هل انت متأكد من عملية البيع")
            .setPositiveButton("تأكيد") { dialog, _ ->
                onConfirm()
                dialog.dismiss()
            }
            .setNegativeButton("إلغاء") { dialog, _ ->
                dialog.dismiss()
            }
            .setCancelable(false)
            .show()
    }

    private fun GoodsNeededWarning() {
        AlertDialog.Builder(this)
            .setTitle("⚠️ تحذير")
            .setMessage(
                "لا يوجد بضاعة كافية: " + "\n" +
                        "لديك: " + currentProduct.count + "  قطعة"
            )
            .setNegativeButton("إلغاء") { dialog, _ ->
                dialog.dismiss()
            }
            .setCancelable(false)
            .show()
    }

    fun SettingClientList() {
        val clientList = db.GetAllClients()

        val dispplayList = clientList.map { client ->
            "${client.name} - ${client.phone}"
        }

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_dropdown_item_1line,
            dispplayList
        )

        clientsText.setAdapter(adapter)
        clientsText.threshold = 1

        clientsText.setOnItemClickListener { parent, view, position, id ->
            selectedClient = clientList[position]
            clientsText.setText(selectedClient.name)
            //clientsText.setSelection(clientsText.text.length)

            Toast.makeText(this, selectedClient.id.toString(), Toast.LENGTH_SHORT).show()
        }
    }
}