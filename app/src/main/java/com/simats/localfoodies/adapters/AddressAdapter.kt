package com.simats.localfoodies.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.simats.localfoodies.R
import com.simats.localfoodies.models.Address

class AddressAdapter(
    private var addresses: MutableList<Address>,
    private val onSetDefault: (Address) -> Unit,
    private val onDelete: (Address) -> Unit
) : RecyclerView.Adapter<AddressAdapter.AddressViewHolder>() {

    class AddressViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val icon: ImageView = view.findViewById(R.id.ivAddressIcon)
        val label: TextView = view.findViewById(R.id.tvAddressLabel)
        val fullAddress: TextView = view.findViewById(R.id.tvFullAddress)
        val defaultBadge: TextView = view.findViewById(R.id.tvDefaultBadge)
        val btnSetDefault: TextView = view.findViewById(R.id.btnSetDefault)
        val btnDelete: View = view.findViewById(R.id.btnDeleteAddress)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AddressViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_saved_address, parent, false)
        return AddressViewHolder(view)
    }

    override fun onBindViewHolder(holder: AddressViewHolder, position: Int) {
        val address = addresses[position]
        
        holder.label.text = address.label
        holder.fullAddress.text = "${address.address_line}, ${address.city}"
        
        holder.icon.setImageResource(R.drawable.ic_nav_home)
        
        holder.defaultBadge.visibility = if (address.isDefault) View.VISIBLE else View.GONE
        holder.btnSetDefault.visibility = if (address.isDefault) View.GONE else View.VISIBLE
        
        holder.btnSetDefault.setOnClickListener { onSetDefault(address) }
        holder.btnDelete.setOnClickListener { onDelete(address) }
    }

    override fun getItemCount() = addresses.size
    
    fun updateData(newAddresses: List<Address>) {
        this.addresses = newAddresses.toMutableList()
        notifyDataSetChanged()
    }
}
