package com.ghostev.salesapp.fragments

import android.content.Context
import android.content.Context.*
import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.annotation.RequiresPermission
import com.ghostev.salesapp.Data.DBHelper
import com.ghostev.salesapp.MainActivity
import com.ghostev.salesapp.R
import com.ghostev.salesapp.Utils.Constants

class BankFragment : Fragment() {

    private lateinit var depositButton: Button
    private lateinit var withdrawButton: Button
    private lateinit var amountEditText: EditText




    companion object {
        private lateinit var db: DBHelper

        fun EditMoney(context: Context, money: Float){
            db = DBHelper(context)

            //var myMoney = ReadMoney(context)
            var myMoney = ReadMoney(context)

            var newMoney = myMoney + money

            val prefs = context.getSharedPreferences(Constants.BANK_PREFS_ID, MODE_PRIVATE)
            //prefs.edit().putFloat(Constants.BANK_PREFS_MONEY, newMoney).apply()

            db.UpdateBank(newMoney)

        }

        fun ReadMoney(context: Context): Float{
            val prefs = context.getSharedPreferences(Constants.BANK_PREFS_ID, MODE_PRIVATE)
            //return prefs.getFloat(Constants.BANK_PREFS_MONEY, 0f)

            db = DBHelper(context)

            return db.ReadBank()
        }
    }


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        val view = inflater.inflate(R.layout.fragment_bank, container, false)

        depositButton = view.findViewById(R.id.btn_deposit)
        withdrawButton = view.findViewById(R.id.btn_withdraw)
        amountEditText = view.findViewById(R.id.et_amount)


        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        depositButton.setOnClickListener {
            if(amountEditText.text.isEmpty()){
                Toast.makeText(requireContext(), "ادخل قيمة صحيحة", Toast.LENGTH_SHORT).show()
            }
            else {
                EditMoney(requireContext(), amountEditText.text.toString().toFloat())
                Toast.makeText(requireContext(), "Money Added ..", Toast.LENGTH_SHORT).show()

                val intent = Intent(requireActivity(), MainActivity::class.java)
                startActivity(intent)
            }
        }

        withdrawButton.setOnClickListener {
            if(amountEditText.text.isEmpty()){
                Toast.makeText(requireContext(), "ادخل قيمة صحيحة", Toast.LENGTH_SHORT).show()
            }
            else {
                EditMoney(requireContext(), amountEditText.text.toString().toFloat() * -1)
                Toast.makeText(requireContext(), "Money Removed ..", Toast.LENGTH_SHORT).show()

                val intent = Intent(requireActivity(), MainActivity::class.java)
                startActivity(intent)
            }
        }

    }

}