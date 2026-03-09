package com.simats.localfoodies.models

data class Coupon(
    val code: String,
    val discount: Int,
    val description: String,
    val minOrder: Int = 0
)
