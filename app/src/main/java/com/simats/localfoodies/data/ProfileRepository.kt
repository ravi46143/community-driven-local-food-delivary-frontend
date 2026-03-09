package com.simats.localfoodies.data

import android.content.Context
import com.simats.localfoodies.models.ChefProfile

object ProfileRepository {
    private const val PREFS_NAME = "user_prefs"
    private const val KEY_USER_NAME = "user_name"
    private const val KEY_USER_PHONE = "user_phone"
    private const val KEY_USER_EMAIL = "user_email"
    private const val KEY_USER_ADDRESS = "user_address"
    private const val KEY_USER_IMAGE = "user_image"
    private const val KEY_KITCHEN_NAME = "kitchen_name"

    fun getProfile(context: Context): ChefProfile {
        val sharedPrefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return ChefProfile(
            fullName = sharedPrefs.getString(KEY_USER_NAME, "User") ?: "User",
            phoneNumber = sharedPrefs.getString(KEY_USER_PHONE, "") ?: "",
            email = sharedPrefs.getString(KEY_USER_EMAIL, "") ?: "",
            address = sharedPrefs.getString(KEY_USER_ADDRESS, "") ?: "",
            profileImage = sharedPrefs.getString(KEY_USER_IMAGE, ""),
            isPhoneVerified = true
        )
    }

    fun updateProfile(context: Context, newProfile: ChefProfile) {
        val sharedPrefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val isChef = sharedPrefs.getBoolean("is_chef_logged_in", false)

        sharedPrefs.edit().apply {
            putString(KEY_USER_NAME, newProfile.fullName)
            putString(KEY_USER_PHONE, newProfile.phoneNumber)
            putString(KEY_USER_EMAIL, newProfile.email)
            putString(KEY_USER_ADDRESS, newProfile.address)
            putString(KEY_USER_IMAGE, newProfile.profileImage)
            // For chefs, also keep kitchen_name in sync so the dashboard welcome message updates
            if (isChef) {
                putString(KEY_KITCHEN_NAME, newProfile.fullName)
            }
            apply()
        }
    }
}
