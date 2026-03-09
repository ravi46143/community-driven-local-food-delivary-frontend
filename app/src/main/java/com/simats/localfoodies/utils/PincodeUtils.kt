package com.simats.localfoodies.utils

import android.widget.EditText
import com.simats.localfoodies.models.PincodeResponse
import com.simats.localfoodies.network.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

object PincodeUtils {

    fun setupPincodeWatcher(
        etPincode: EditText,
        etCity: EditText? = null,
        etState: EditText? = null,
        etArea: EditText? = null,
        onDetailsFetched: ((city: String, state: String, area: String) -> Unit)? = null
    ) {
        etPincode.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                if (s?.length == 6) {
                    fetchPincodeDetails(s.toString(), etCity, etState, etArea, onDetailsFetched)
                }
            }
            override fun afterTextChanged(s: android.text.Editable?) {}
        })
    }

    private fun fetchPincodeDetails(
        pincode: String,
        etCity: EditText?,
        etState: EditText?,
        etArea: EditText?,
        onDetailsFetched: ((String, String, String) -> Unit)?
    ) {
        RetrofitClient.pincodeInstance.getPincodeDetails(pincode).enqueue(object : Callback<List<PincodeResponse>> {
            override fun onResponse(call: Call<List<PincodeResponse>>, response: Response<List<PincodeResponse>>) {
                if (response.isSuccessful) {
                    val body = response.body()
                    if (!body.isNullOrEmpty() && body[0].Status == "Success") {
                        val postOffice = body[0].PostOffice?.get(0)
                        if (postOffice != null) {
                            val city = postOffice.District
                            val state = postOffice.State
                            val area = postOffice.Name

                            etCity?.setText(city)
                            etState?.setText(state)
                            etArea?.setText(area)
                            
                            onDetailsFetched?.invoke(city, state, area)
                        }
                    }
                }
            }

            override fun onFailure(call: Call<List<PincodeResponse>>, t: Throwable) {
                // Fail silently or log
            }
        })
    }
}
