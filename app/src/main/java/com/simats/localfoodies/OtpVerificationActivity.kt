package com.simats.localfoodies

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import com.simats.localfoodies.models.GenericResponse
import com.simats.localfoodies.network.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class OtpVerificationActivity : AppCompatActivity() {

    private var email: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_otp_verification)
        Toast.makeText(this, "OTP Screen Loaded", Toast.LENGTH_SHORT).show()

        email = intent.getStringExtra("email")
        if (email == null) {
            Toast.makeText(this, "Session expired", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        // Update subtitle to show email & correct digit count
        val tvSubtitle = findViewById<TextView>(R.id.tvOtpSubtitle)
        tvSubtitle.text = "We have sent a 6-digit code to $email"

        val etOtp1 = findViewById<EditText>(R.id.etOtp1)
        val etOtp2 = findViewById<EditText>(R.id.etOtp2)
        val etOtp3 = findViewById<EditText>(R.id.etOtp3)
        val etOtp4 = findViewById<EditText>(R.id.etOtp4)
        val etOtp5 = findViewById<EditText>(R.id.etOtp5)
        val etOtp6 = findViewById<EditText>(R.id.etOtp6)

        val btnVerify = findViewById<AppCompatButton>(R.id.btnVerify)

        // Auto-advance focus across all 6 boxes
        val boxes = arrayOf(etOtp1, etOtp2, etOtp3, etOtp4, etOtp5, etOtp6)
        boxes.forEachIndexed { i, et ->
            et.addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
                override fun afterTextChanged(s: Editable?) {
                    if (s?.length == 1 && i < boxes.size - 1) boxes[i + 1].requestFocus()
                    else if (s?.length == 0 && i > 0) boxes[i - 1].requestFocus()
                }
            })
        }

        // Back
        findViewById<View>(R.id.llBack).setOnClickListener { finish() }

        // Resend Code
        try {
            findViewById<TextView>(R.id.tvResend).setOnClickListener {
                resendOtp(email!!)
            }
        } catch (_: Exception) {}

        // Verify
        btnVerify.setOnClickListener {
            // Backend generates 6-digit OTP, collect all 6 boxes
            val otp = "${etOtp1.text}${etOtp2.text}${etOtp3.text}${etOtp4.text}${etOtp5.text}${etOtp6.text}"
            if (otp.length < 6) {
                Toast.makeText(this, "Please enter the 6-digit OTP", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            btnVerify.isEnabled = false
            btnVerify.text = "Verifying…"

            // POST /verify_otp?email=...&otp=...
            RetrofitClient.instance.verifyOtp(email!!, otp)
                .enqueue(object : Callback<GenericResponse> {
                    override fun onResponse(call: Call<GenericResponse>, response: Response<GenericResponse>) {
                        btnVerify.isEnabled = true
                        btnVerify.text = "Verify & Proceed"

                        if (response.isSuccessful) {
                            Toast.makeText(this@OtpVerificationActivity, "OTP Verified!", Toast.LENGTH_SHORT).show()
                            val intent = Intent(this@OtpVerificationActivity, ResetPasswordActivity::class.java)
                            intent.putExtra("email", email)
                            startActivity(intent)
                        } else {
                            val err = response.errorBody()?.string()
                            Toast.makeText(
                                this@OtpVerificationActivity,
                                "Error: ${err ?: "Invalid or expired OTP"}",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }

                    override fun onFailure(call: Call<GenericResponse>, t: Throwable) {
                        btnVerify.isEnabled = true
                        btnVerify.text = "Verify & Proceed"
                        Toast.makeText(this@OtpVerificationActivity, "Network error: ${t.message}", Toast.LENGTH_SHORT).show()
                    }
                })
        }
    }

    private fun resendOtp(email: String) {
        Toast.makeText(this, "Resending OTP to $email…", Toast.LENGTH_SHORT).show()
        RetrofitClient.instance.forgotPassword(email)
            .enqueue(object : Callback<GenericResponse> {
                override fun onResponse(call: Call<GenericResponse>, response: Response<GenericResponse>) {
                    if (response.isSuccessful) {
                        Toast.makeText(this@OtpVerificationActivity, "New OTP sent!", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(this@OtpVerificationActivity, "Failed to resend OTP", Toast.LENGTH_SHORT).show()
                    }
                }
                override fun onFailure(call: Call<GenericResponse>, t: Throwable) {
                    Toast.makeText(this@OtpVerificationActivity, "Network error: ${t.message}", Toast.LENGTH_SHORT).show()
                }
            })
    }
}
