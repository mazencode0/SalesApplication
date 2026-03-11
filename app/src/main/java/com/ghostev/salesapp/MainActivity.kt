package com.ghostev.salesapp

import android.Manifest
import android.content.Intent
import android.icu.util.Calendar
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.ghostev.salesapp.Data.DBHelper
import com.ghostev.salesapp.fragments.BankFragment

class MainActivity : AppCompatActivity() {
    private lateinit var buyButton: Button
    private lateinit var sellButton: Button
    private lateinit var infoButton: Button
    private lateinit var resetButton: Button
    private lateinit var productsPrice: TextView
    private lateinit var bankMoney: TextView
    private lateinit var db: DBHelper

    companion object{
        fun GetToday(): String{
            val calendar = java.util.Calendar.getInstance()

            val year = calendar.get(Calendar.YEAR)
            val month = calendar.get(Calendar.MONTH) + 1
            val day = calendar.get(Calendar.DAY_OF_MONTH)

            val today = "$year-$month-$day"

            return today
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }


        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)

        buyButton = findViewById(R.id.btn_buy)
        sellButton = findViewById(R.id.btn_sell)
        infoButton = findViewById(R.id.btn_info)
        productsPrice = findViewById(R.id.tv_goods_price)
        bankMoney = findViewById(R.id.tv_bank_money)
        //resetButton = findViewById(R.id.btn_reset)

        db = DBHelper(this)

        //productsPrice.text = "سعر البضاعة : " + db.GetTotalGoodsPrice() + " جنية"
        //bankMoney.text = "السيولة المتاحة: " + "%.2f".format(BankFragment.ReadMoney(this)) + " جنية"
        bankMoney.text = "%.2f ج.م".format(BankFragment.ReadMoney(this))
        productsPrice.text = "%.2f ج.م".format(db.GetTotalGoodsPrice().toFloat())

        buyButton.setOnClickListener {
            GoToBuyPage()
        }

        sellButton.setOnClickListener {
            GoToSellPage()
        }

        infoButton.setOnClickListener {
            GoToInfoPage()
        }

//        resetButton.setOnClickListener {
//            BankFragment.EditMoney(this, -BankFragment.ReadMoney(this).toFloat());
//            db.ResetAllDatabase()
//        }
    }

    override fun onResume() {
        super.onResume()

        //productsPrice.text = "سعر البضاعة : " + db.GetTotalGoodsPrice() + " جنية"
        //bankMoney.text = "السيولة المتاحة: " + "%.2f".format(BankFragment.ReadMoney(this)) + " جنية"
        bankMoney.text = "%.2f ج.م".format(BankFragment.ReadMoney(this))
        productsPrice.text = "%.2f ج.م".format(db.GetTotalGoodsPrice().toFloat())
    }

    fun GoToBuyPage(){
        val intent = Intent(this, BuyActivity::class.java)
        startActivity(intent)
    }

    fun GoToSellPage(){
        val intent = Intent(this, SellActivity::class.java)
        startActivity(intent)
    }

    fun GoToInfoPage(){
        val intent = Intent(this, InfoActivity::class.java)
        startActivity(intent)
    }


}