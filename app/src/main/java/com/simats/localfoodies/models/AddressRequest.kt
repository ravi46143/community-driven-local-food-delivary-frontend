package com.simats.localfoodies.models

data class AddressRequest(
    val user_id: Int,
    val label: String,
    val address_line: String,
    val landmark: String?,
    val area: String?,
    val city: String,
    val state: String?,
    val pincode: String,
    val is_default: Boolean = false,
    val latitude: Double? = null,
    val longitude: Double? = null
)
