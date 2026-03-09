package com.simats.localfoodies.models

data class PincodeResponse(
    val Message: String,
    val Status: String,
    val PostOffice: List<PostOffice>?
)

data class PostOffice(
    val Name: String,
    val District: String,
    val State: String,
    val Block: String,
    val Region: String
)
