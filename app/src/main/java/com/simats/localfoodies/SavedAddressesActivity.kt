package com.simats.localfoodies

import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.simats.localfoodies.adapters.AddressAdapter
import com.simats.localfoodies.models.Address
import com.simats.localfoodies.models.AddressResponse

class SavedAddressesActivity : AppCompatActivity() {

    private lateinit var addressAdapter: AddressAdapter
    private val addressList = mutableListOf<Address>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_saved_addresses)

        val btnBack = findViewById<ImageView>(R.id.btnBack)
        val btnAdd = findViewById<AppCompatButton>(R.id.btnAddAddress)
        val rvAddresses = findViewById<RecyclerView>(R.id.rvAddresses)

        btnBack.setOnClickListener { finish() }
        
        btnAdd.setOnClickListener {
            val bottomSheet = AddAddressBottomSheet()
            bottomSheet.onAddressSaved = {
                fetchAddresses()
            }
            bottomSheet.show(supportFragmentManager, "AddAddress")
        }

        addressAdapter = AddressAdapter(
            addressList,
            onSetDefault = { address ->
                addressList.forEach { it.isDefault = false }
                address.isDefault = true
                addressAdapter.notifyDataSetChanged()
                Toast.makeText(this, "${address.label} set as default", Toast.LENGTH_SHORT).show()
            },
            onDelete = { address ->
                if (address.isDefault) {
                    Toast.makeText(this, "Cannot delete default address", Toast.LENGTH_SHORT).show()
                } else {
                    addressList.remove(address)
                    addressAdapter.notifyDataSetChanged()
                    Toast.makeText(this, "${address.label} deleted", Toast.LENGTH_SHORT).show()
                }
            }
        )

        rvAddresses.layoutManager = LinearLayoutManager(this)
        rvAddresses.adapter = addressAdapter

        fetchAddresses()
    }

    private fun fetchAddresses() {
        val userId = getSharedPreferences("user_prefs", MODE_PRIVATE).getInt("user_id", -1)
        if (userId == -1) return

        com.simats.localfoodies.network.RetrofitClient.instance.getAddresses(userId)
            .enqueue(object : retrofit2.Callback<List<AddressResponse>> {
                override fun onResponse(
                    call: retrofit2.Call<List<AddressResponse>>,
                    response: retrofit2.Response<List<AddressResponse>>
                ) {
                    if (response.isSuccessful) {
                        val newAddresses = response.body()?.map { resp ->
                            Address(
                                id = resp.id,
                                label = resp.label,
                                address_line = resp.address_line,
                                landmark = resp.landmark,
                                area = resp.area,
                                city = resp.city,
                                state = resp.state,
                                pincode = resp.pincode,
                                latitude = resp.latitude,
                                longitude = resp.longitude,
                                isDefault = false // Or handle default if backend provides it
                            )
                        } ?: emptyList()
                        addressList.clear()
                        addressList.addAll(newAddresses)
                        addressAdapter.notifyDataSetChanged()
                    }
                }

                override fun onFailure(call: retrofit2.Call<List<AddressResponse>>, t: Throwable) {
                    Toast.makeText(this@SavedAddressesActivity, "Failed to load addresses", Toast.LENGTH_SHORT).show()
                }
            })
    }
}
