package com.ghostev.salesapp.Clients

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.ghostev.salesapp.Data.DBHelper
import com.ghostev.salesapp.MainActivity
import com.ghostev.salesapp.R
import com.ghostev.salesapp.Utils.Client

class ClientAddFragment : Fragment() {

    private lateinit var nameET: EditText
    private lateinit var phoneET: EditText
    private lateinit var notesET: EditText
    private lateinit var activeCheckBox: CheckBox
    private lateinit var locationBtn: Button
    private lateinit var dateET: EditText
    private lateinit var buyTimesET: EditText
    private lateinit var spentMoneyET: EditText
    private lateinit var profitET: EditText
    private lateinit var debtET: EditText
    private lateinit var addClientButton: Button

    private lateinit var DB: DBHelper

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_client_add, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        AssignViews(view)

        DB = DBHelper(requireContext())



        addClientButton.setOnClickListener {

            if (CheckForFields()) {

                val client = Client(
                    null,
                    nameET.text.toString(),
                    phoneET.text.toString(),
                    notesET.text.toString(),
                    "latitude",
                    "Longitude",
                    dateET.text.toString(),

                    buyTimesET.text.toString().toIntOrNull() ?: 0,
                    spentMoneyET.text.toString().toFloatOrNull() ?: 0f,
                    profitET.text.toString().toFloatOrNull() ?: 0f,
                    debtET.text.toString().toFloatOrNull() ?: 0f,

                    activeCheckBox.isChecked
                )

                DB.InsertNewClient(client)
                parentFragmentManager.popBackStack()
                Toast.makeText(requireContext(), "تم إضافة العميل", Toast.LENGTH_SHORT).show()

            } else {
                Toast.makeText(requireContext(), "تأكد من الاسم ورقم الهاتف", Toast.LENGTH_SHORT).show()
            }
        }


    }

    fun AssignViews(view: View){
        nameET = view.findViewById(R.id.add_client_name)
        phoneET = view.findViewById(R.id.add_client_phone)
        notesET = view.findViewById(R.id.add_client_notes)
        activeCheckBox = view.findViewById(R.id.add_client_active)
        locationBtn = view.findViewById(R.id.add_client_location_btn)
        dateET = view.findViewById(R.id.add_client_register_date)
        buyTimesET = view.findViewById(R.id.add_client_times_purchased)
        spentMoneyET = view.findViewById(R.id.add_client_total_spent)
        profitET = view.findViewById(R.id.add_client_total_profit)
        debtET = view.findViewById(R.id.add_client_debt)
        addClientButton = view.findViewById(R.id.add_client_save_btn)


        dateET.setText(MainActivity.Companion.GetToday())
    }

    fun CheckForFields(): Boolean{
        var flag: Boolean = false
        if(!nameET.text.isEmpty()
            && !phoneET.text.isEmpty()) flag = true

        return flag
    }
}