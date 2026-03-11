package com.ghostev.salesapp.Clients

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.FragmentManager
import androidx.navigation.fragment.FragmentNavigator
import androidx.recyclerview.widget.RecyclerView
import com.ghostev.salesapp.ProductsData.ProductsDataAdapter
import com.ghostev.salesapp.ProductsData.ProductsDataAdapter.ViewHolder
import com.ghostev.salesapp.R
import com.ghostev.salesapp.Utils.Client
import com.ghostev.salesapp.Utils.Product
import com.ghostev.salesapp.Utils.Transaction
import org.w3c.dom.Text

class ClientsAdapter(
    private val clients: MutableList<Client>,
    private val fragmentManager: FragmentManager,
    private val onDeleteClick: (Client) -> Unit) :
    RecyclerView.Adapter<ClientsAdapter.ViewHolder>() {
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_client_row, parent, false)

        return ViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: ViewHolder,
        position: Int
    ) {
        holder.nameText.setText(clients[position].name)

        holder.deleteBtn.setOnClickListener {
            onDeleteClick(clients[position])
        }


        holder.editBtn.setOnClickListener {
            fragmentManager.setFragmentResult(
                "clientKey",
                Bundle().apply {
                    putParcelable("clientObject", clients[position])
                }
            )

            fragmentManager.beginTransaction()
                .replace(R.id.fragment_container, ClientEditFragmet())
                .addToBackStack(null)
                .commit()
        }

        holder.nameText.setOnClickListener {
            fragmentManager.setFragmentResult(
                "clientKey",
                Bundle().apply {
                    putParcelable("clientObject", clients[position])
                }
            )

            fragmentManager.beginTransaction()
                .replace(R.id.fragment_container, ClientDetailsFragment())
                .addToBackStack(null)
                .commit()
        }
    }

    override fun getItemCount(): Int {
        return clients.count()
    }


    class ViewHolder(itemView: View): RecyclerView.ViewHolder(itemView){
        var nameText = itemView.findViewById<TextView>(R.id.text_client_name)
        var editBtn = itemView.findViewById<Button>(R.id.btn_edit_client)
        var deleteBtn = itemView.findViewById<Button>(R.id.btn_delete_client)
    }

}




//val editFragmet = ClientEditFragmet()
//val bundle = Bundle()
//bundle.putParcelable("client", clients[position])
//
//editFragmet.arguments = bundle
//val activity = holder.itemView.context as AppCompatActivity