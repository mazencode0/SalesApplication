package com.ghostev.salesapp

import android.os.Bundle
import android.view.MenuItem
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.bottomnavigation.BottomNavigationView
import androidx.fragment.app.Fragment
import com.ghostev.salesapp.fragments.BankFragment
import com.ghostev.salesapp.Clients.ClientsFragment
import com.ghostev.salesapp.fragments.ProductsDataFragment
import com.ghostev.salesapp.fragments.ProductsFragment
import com.ghostev.salesapp.fragments.TransactionsFragment

class InfoActivity : AppCompatActivity() {


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_info)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        HandleActionBar()

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottom_navigation)

        ReplaceFragment(ProductsFragment())

        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId){
                R.id.nav_bank -> ReplaceFragment(BankFragment())
                R.id.nav_products -> ReplaceFragment(ProductsFragment())
                R.id.nav_clients -> ReplaceFragment(ClientsFragment())
                R.id.nav_products_info -> ReplaceFragment(ProductsDataFragment())
                R.id.nav_transactions -> ReplaceFragment(TransactionsFragment())
            }
            true
        }

    }


    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {   // when back arrow is pressed
                onBackPressedDispatcher.onBackPressed()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }


    fun ReplaceFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit()
    }

    fun HandleActionBar(){
        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            setTitle("الاستعلامات")
        }
    }

}