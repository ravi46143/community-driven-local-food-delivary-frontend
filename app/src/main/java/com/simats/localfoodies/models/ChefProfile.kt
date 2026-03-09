package com.simats.localfoodies.models

data class ChefProfile(
    val fullName: String,
    val phoneNumber: String,
    val email: String,
    val address: String = "",
    val profileImage: String? = null,
    val isPhoneVerified: Boolean = true
)
