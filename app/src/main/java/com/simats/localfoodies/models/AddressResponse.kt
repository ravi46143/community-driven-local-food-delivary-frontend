package com.simats.localfoodies.models

data class AddressResponse(
    val id: Int,
    val user_id: Int,
    val label: String,
    val address_line: String,
    val landmark: String?,
    val area: String?,
    val city: String,
    val state: String?,
    val pincode: String,
    val latitude: Double?,
    val longitude: Double?
)
