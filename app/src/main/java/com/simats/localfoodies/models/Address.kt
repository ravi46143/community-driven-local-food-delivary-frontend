package com.simats.localfoodies.models

data class Address(
    val id: Int,
    val label: String,
    val address_line: String,
    val landmark: String? = null,
    val area: String? = null,
    val city: String,
    val state: String? = null,
    val pincode: String,
    val latitude: Double? = null,
    val longitude: Double? = null,
    var isDefault: Boolean = false
)
