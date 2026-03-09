package com.simats.localfoodies.utils

import android.text.method.HideReturnsTransformationMethod
import android.text.method.PasswordTransformationMethod
import android.widget.EditText
import android.widget.ImageView
import com.simats.localfoodies.R

object PasswordUtils {
    /**
     * Sets up a password visibility toggle for an EditText using an ImageView.
     * @param editText The EditText containing the password.
     * @param toggleIcon The ImageView that serves as the toggle button.
     */
    fun setupPasswordToggle(editText: EditText, toggleIcon: ImageView) {
        var isVisible = false
        
        toggleIcon.setOnClickListener {
            isVisible = !isVisible
            
            if (isVisible) {
                // Show Password
                editText.transformationMethod = HideReturnsTransformationMethod.getInstance()
                toggleIcon.setImageResource(R.drawable.ic_eye)
            } else {
                // Hide Password
                editText.transformationMethod = PasswordTransformationMethod.getInstance()
                toggleIcon.setImageResource(R.drawable.ic_eye_off)
            }
            
            // Move cursor to the end
            editText.setSelection(editText.text.length)
        }
    }
}
