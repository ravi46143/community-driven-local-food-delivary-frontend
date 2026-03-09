package com.simats.localfoodies.network

import com.simats.localfoodies.models.PincodeResponse
import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.Path

interface PincodeService {
    @GET("pincode/{pincode}")
    fun getPincodeDetails(@Path("pincode") pincode: String): Call<List<PincodeResponse>>
}
