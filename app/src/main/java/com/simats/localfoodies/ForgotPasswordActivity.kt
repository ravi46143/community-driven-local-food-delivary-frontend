package com.simats.localfoodies

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.textfield.TextInputEditText
import com.simats.localfoodies.models.GenericResponse
import com.simats.localfoodies.network.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ForgotPasswordActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_forgot_password)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content)) { v, insets ->
            val sys = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(sys.left, sys.top, sys.right, sys.bottom)
            insets
        }

        val etEmail     = findViewById<android.widget.EditText>(R.id.etEmail)
        val btnSendCode = findViewById<AppCompatButton>(R.id.btnSendCode)

        // Back button
        findViewById<View>(R.id.llBack).setOnClickListener { finish() }

        // "Login" link at bottom
        try { findViewById<android.widget.TextView>(R.id.tvLoginLink).setOnClickListener { finish() } } catch (_: Exception) {}

        btnSendCode.setOnClickListener {
            val email = etEmail.text.toString().trim()
            if (email.isEmpty()) {
                etEmail.error = "Email is required"
                return@setOnClickListener
            }

            btnSendCode.isEnabled = false
            btnSendCode.text = "Sending…"

            // POST /forgot_password?email=...
            try {
                RetrofitClient.instance.forgotPassword(email)
                    .enqueue(object : Callback<GenericResponse> {
                        override fun onResponse(call: Call<GenericResponse>, response: Response<GenericResponse>) {
                            btnSendCode.isEnabled = true
                            btnSendCode.text = "Send Verification Code"

                            if (response.isSuccessful) {
                                Toast.makeText(
                                    this@ForgotPasswordActivity,
                                    "OTP sent to $email — check your inbox!",
                                    Toast.LENGTH_LONG
                                ).show()
                                android.util.Log.d("NAV_DEBUG", "Starting OtpVerificationActivity for $email")
                                val intent = Intent(this@ForgotPasswordActivity, OtpVerificationActivity::class.java)
                                intent.putExtra("email", email)
                                startActivity(intent)
                            } else {
                                val err = response.errorBody()?.string()
                                Toast.makeText(
                                    this@ForgotPasswordActivity,
                                    "Error: ${err ?: "Email not registered"}",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }

                        override fun onFailure(call: Call<GenericResponse>, t: Throwable) {
                            btnSendCode.isEnabled = true
                            btnSendCode.text = "Send Verification Code"
                            Toast.makeText(this@ForgotPasswordActivity, "Network error: ${t.message}", Toast.LENGTH_SHORT).show()
                        }
                    })
            } catch (e: Exception) {
                btnSendCode.isEnabled = true
                btnSendCode.text = "Send Verification Code"
                Toast.makeText(this, "Configuration Error: ${e.message}", Toast.LENGTH_LONG).show()
                android.util.Log.e("NAV_DEBUG", "Retrofit Error", e)
            }
        }
    }
}
