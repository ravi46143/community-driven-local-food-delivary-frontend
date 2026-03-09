package com.simats.localfoodies

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import com.google.android.material.textfield.TextInputEditText
import com.simats.localfoodies.models.GenericResponse
import com.simats.localfoodies.network.RetrofitClient
import com.simats.localfoodies.utils.PasswordUtils
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ResetPasswordActivity : AppCompatActivity() {

    private var email: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_reset_password)

        email = intent.getStringExtra("email")
        if (email == null) {
            Toast.makeText(this, "Session expired", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        val etNewPassword     = findViewById<android.widget.EditText>(R.id.etNewPassword)
        val etConfirmPassword = findViewById<android.widget.EditText>(R.id.etConfirmPassword)
        val ivPasswordToggle  = findViewById<android.widget.ImageView>(R.id.ivPasswordToggle)
        val ivConfirmPasswordToggle = findViewById<android.widget.ImageView>(R.id.ivConfirmPasswordToggle)
        val btnReset          = findViewById<AppCompatButton>(R.id.btnResetPassword)

        PasswordUtils.setupPasswordToggle(etNewPassword, ivPasswordToggle)
        PasswordUtils.setupPasswordToggle(etConfirmPassword, ivConfirmPasswordToggle)

        // Back
        findViewById<View>(R.id.llBack).setOnClickListener { finish() }

        btnReset.setOnClickListener {
            val newPass     = etNewPassword.text.toString().trim()
            val confirmPass = etConfirmPassword.text.toString().trim()

            if (newPass.isEmpty()) {
                etNewPassword.error = "Password required"
                return@setOnClickListener
            }
            if (newPass.length < 6) {
                etNewPassword.error = "Minimum 6 characters"
                return@setOnClickListener
            }
            if (newPass != confirmPass) {
                etConfirmPassword.error = "Passwords do not match"
                return@setOnClickListener
            }

            btnReset.isEnabled = false
            btnReset.text = "Updating…"

            // POST /reset_password?email=...&new_password=...
            RetrofitClient.instance.resetPassword(email!!, newPass)
                .enqueue(object : Callback<GenericResponse> {
                    override fun onResponse(call: Call<GenericResponse>, response: Response<GenericResponse>) {
                        btnReset.isEnabled = true
                        btnReset.text = "Update Password"

                        if (response.isSuccessful) {
                            Toast.makeText(
                                this@ResetPasswordActivity,
                                "Password updated! Please log in.",
                                Toast.LENGTH_LONG
                            ).show()
                            val intent = Intent(this@ResetPasswordActivity, RoleSelectionActivity::class.java)
                            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                            startActivity(intent)
                        } else {
                            val err = response.errorBody()?.string()
                            Toast.makeText(
                                this@ResetPasswordActivity,
                                "Error: ${err ?: "Failed to update password"}",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }

                    override fun onFailure(call: Call<GenericResponse>, t: Throwable) {
                        btnReset.isEnabled = true
                        btnReset.text = "Update Password"
                        Toast.makeText(this@ResetPasswordActivity, "Network error: ${t.message}", Toast.LENGTH_SHORT).show()
                    }
                })
        }
    }
}
