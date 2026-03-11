package com.ghostev.salesapp.Clients

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.Toast
import com.ghostev.salesapp.Data.DBHelper
import com.ghostev.salesapp.R
import com.ghostev.salesapp.Utils.Client

class ClientEditFragmet : Fragment() {

    private lateinit var nameEdit: EditText
    private lateinit var phoneEdit: EditText
    private lateinit var debtEdit: EditText
    private lateinit var notesEdit: EditText
    private lateinit var activeCheck: CheckBox

    private lateinit var saveButton: Button

    private lateinit var db: DBHelper

    private lateinit var updatedClient: Client

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_client_edit, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {

        // === get references once ===
        nameEdit = view.findViewById(R.id.edit_client_name)
        phoneEdit = view.findViewById(R.id.edit_client_phone)
        debtEdit = view.findViewById(R.id.edit_client_debt)
        notesEdit = view.findViewById(R.id.edit_client_note)
        activeCheck = view.findViewById(R.id.check_active)
        saveButton = view.findViewById(R.id.btn_save_edit)

        db = DBHelper(requireContext())

        // === receive passed client ===
        parentFragmentManager.setFragmentResultListener("clientKey", this) { _, bundle ->
            val client = bundle.getParcelable<Client>("clientObject")
            bundle.clear()

            if (client != null) {
                fillClientData(client)
            } else {
                Toast.makeText(requireContext(), "No client data received!", Toast.LENGTH_SHORT).show()
            }

            saveButton.setOnClickListener {
                updatedClient = Client(
                    client!!.id,
                    nameEdit.text.toString(),
                    phoneEdit.text.toString(),
                    notesEdit.text.toString(),
                    client.latitude,
                    client.longitude,
                    client.registeration_date,
                    client.buy_times,
                    client.money_spent,
                    client.my_profit,
                    debtEdit.text.toString().toFloat(),
                    activeCheck.isChecked
                )

                db.UpdateClient(updatedClient)

                requireActivity().supportFragmentManager.popBackStack()
            }
        }


    }

    private fun fillClientData(client: Client) {
        nameEdit.setText(client.name)
        phoneEdit.setText(client.phone)
        debtEdit.setText(client.debt.toString())
        notesEdit.setText(client.notes)

        activeCheck.isChecked = client.is_active
    }
}
