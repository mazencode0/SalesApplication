package com.ghostev.salesapp.Clients

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import com.ghostev.salesapp.R
import com.ghostev.salesapp.Utils.Client


class ClientDetailsFragment : Fragment() {

    private lateinit var nameText: TextView
    private lateinit var phoneText: TextView

    private lateinit var locationButton: Button

    private lateinit var statusText: TextView
    private lateinit var dateText: TextView
    private lateinit var buyTimesText: TextView
    private lateinit var spentMoneyText: TextView
    private lateinit var profitText: TextView
    private lateinit var debtText: TextView
    private lateinit var notesText: TextView

    private lateinit var client: Client

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_client_details, container, false)
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {

        AssignViews(view)

        parentFragmentManager.setFragmentResultListener("clientKey", this) { _, bundle ->
            client = bundle.getParcelable<Client>("clientObject")!!
            bundle.clear()

            client.let {
                Toast.makeText(requireContext(), client.name, Toast.LENGTH_SHORT).show()
            }


            nameText.setText(client.name)
            phoneText.setText(client.phone)
            if(client.is_active) statusText.setText("الحالة: نشط") else statusText.setText("الحالة: غير نشط")
            dateText.setText("تاريخ التسجيل: " + client.registeration_date)
            buyTimesText.setText(client.buy_times.toString())
            spentMoneyText.setText("%.2f".format(client.money_spent) + " جنية")
            profitText.setText("%.2f".format(client.my_profit) + " جنية")
            debtText.setText("%.2f".format(client.debt) + " جنية")
            notesText.setText(client.notes)

            phoneText.setOnClickListener {
                val phone = client.phone
                val intent = Intent(Intent.ACTION_DIAL)
                intent.data = Uri.parse("tel:$phone")
                startActivity(intent)
            }
        }
    }


    fun AssignViews(view: View){
        nameText = view.findViewById(R.id.text_name)
        phoneText = view.findViewById(R.id.text_phone)
        locationButton = view.findViewById(R.id.btn_open_location)
        statusText = view.findViewById(R.id.text_is_active)
        dateText = view.findViewById(R.id.text_register_date)
        buyTimesText = view.findViewById(R.id.text_buy_count)
        spentMoneyText = view.findViewById(R.id.text_total_money)
        profitText = view.findViewById(R.id.text_total_profit)
        debtText = view.findViewById(R.id.text_client_debt)
        notesText = view.findViewById(R.id.text_notes)
    }
}

