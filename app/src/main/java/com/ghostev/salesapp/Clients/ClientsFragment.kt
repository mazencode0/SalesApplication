package com.ghostev.salesapp.Clients

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.ghostev.salesapp.Data.DBHelper
import com.ghostev.salesapp.R
import com.ghostev.salesapp.Transactions.TransactionAdapter
import com.ghostev.salesapp.fragments.BankFragment

class ClientsFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var addClientBtn: Button
    private lateinit var db: DBHelper

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        var view =  inflater.inflate(R.layout.fragment_clients, container, false)

        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        addClientBtn = view.findViewById(R.id.btn_add_new_client)

        addClientBtn.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, ClientAddFragment())
                .addToBackStack(null)
                .commit()

        }

        recyclerView = view.findViewById(R.id.clients_recycler)
        db = DBHelper(requireContext())


        lateinit var adapter: ClientsAdapter

        var ClientsList = db.GetAllClients().toMutableList()

        // Create ONLY ONE adapter
        adapter = ClientsAdapter(ClientsList, parentFragmentManager) { client ->
            db.DeleteClient(client.id!!)

            ClientsList.remove(client)

            adapter.notifyDataSetChanged()
        }

        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter
    }
}