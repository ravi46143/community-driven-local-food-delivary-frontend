package com.simats.localfoodies

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.Toast
import com.simats.localfoodies.models.LoginRequest
import com.simats.localfoodies.models.CustomerResponse
import com.simats.localfoodies.network.RetrofitClient
import com.simats.localfoodies.utils.PasswordUtils
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class CustomerLoginActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_customer_login)

        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val ivPasswordToggle = findViewById<android.widget.ImageView>(R.id.ivPasswordToggle)
        val btnLogin = findViewById<android.widget.Button>(R.id.btnLogin)
        val pbLoading = findViewById<ProgressBar>(R.id.pbLoading)

        PasswordUtils.setupPasswordToggle(etPassword, ivPasswordToggle)

        btnLogin.setOnClickListener {
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please enter email and password", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Start Login Request
            btnLogin.isEnabled = false
            btnLogin.text = ""
            pbLoading.visibility = android.view.View.VISIBLE

            val request = LoginRequest(email, password)
            loginUser(request, btnLogin, pbLoading)
        }

        findViewById<android.widget.TextView>(R.id.tvSignUp).setOnClickListener {
            startActivity(Intent(this, SignUpActivity::class.java))
        }

        findViewById<android.widget.TextView>(R.id.tvForgotPassword).setOnClickListener {
            startActivity(Intent(this, ForgotPasswordActivity::class.java))
        }

        // Display Last Selected Location
        val tvLocation = findViewById<android.widget.TextView>(R.id.tvLocation)
        val prefs = getSharedPreferences("user_prefs", MODE_PRIVATE)
        val lastAddress = prefs.getString("last_address", "No location selected")
        tvLocation.text = lastAddress
    }

    private fun loginUser(request: LoginRequest, btn: android.widget.Button, pb: ProgressBar) {
        RetrofitClient.instance.loginCustomer(request).enqueue(object : Callback<com.simats.localfoodies.models.LoginResponse> {
            override fun onResponse(call: Call<com.simats.localfoodies.models.LoginResponse>, response: Response<com.simats.localfoodies.models.LoginResponse>) {
                btn.isEnabled = true
                btn.text = "Login"
                pb.visibility = android.view.View.GONE

                if (response.isSuccessful) {
                    val user = response.body()
                    val displayName = user?.full_name ?: user?.email ?: "User"
                    Toast.makeText(this@CustomerLoginActivity, "Login Successful! Welcome $displayName", Toast.LENGTH_SHORT).show()

                    val sharedPrefs = getSharedPreferences("user_prefs", MODE_PRIVATE)
                    with(sharedPrefs.edit()) {
                        putBoolean("is_logged_in", true)
                        putInt("user_id", user?.id ?: -1)
                        putString("user_name", user?.full_name)
                        putString("user_email", user?.email)
                        putString("user_phone", user?.phone)
                        putString("user_role", user?.role)
                        putString("user_image", user?.imageUrl)
                        putString("access_token", user?.access_token)
                        apply()
                    }

                    val target = intent.getStringExtra("TARGET_DESTINATION")
                    val nextIntent = if (target == "HOME_COOK_REGISTRATION") {
                        Intent(this@CustomerLoginActivity, HomeCookRegistrationActivity::class.java)
                    } else {
                        Intent(this@CustomerLoginActivity, MainActivity::class.java)
                    }
                    nextIntent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(nextIntent)
                    finish()
                } else {
                    val errorMsg = response.errorBody()?.string() ?: "Invalid credentials"
                    Toast.makeText(this@CustomerLoginActivity, "Login Failed: $errorMsg", Toast.LENGTH_LONG).show()
                }
            }

            override fun onFailure(call: Call<com.simats.localfoodies.models.LoginResponse>, t: Throwable) {
                btn.isEnabled = true
                btn.text = "Login"
                pb.visibility = android.view.View.GONE
                Toast.makeText(this@CustomerLoginActivity, "Network Error: ${t.message}", Toast.LENGTH_LONG).show()
            }
        })
    }
}
