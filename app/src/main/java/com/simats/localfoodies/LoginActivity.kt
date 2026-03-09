package com.simats.localfoodies

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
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

class LoginActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_login)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val btnLogin = findViewById<Button>(R.id.btnLogin)
        val pbLoading = findViewById<ProgressBar>(R.id.pbLoading)
        val ivPasswordToggle = findViewById<android.widget.ImageView>(R.id.ivPasswordToggle)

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

        findViewById<TextView>(R.id.tvForgotPassword).setOnClickListener {
            startActivity(Intent(this, ForgotPasswordActivity::class.java))
        }

        findViewById<TextView>(R.id.tvSignUp).setOnClickListener {
            startActivity(Intent(this, SignUpActivity::class.java))
        }
    }

    private fun loginUser(request: LoginRequest, btn: Button, pb: ProgressBar) {
        RetrofitClient.instance.loginCustomer(request).enqueue(object : Callback<com.simats.localfoodies.models.LoginResponse> {
            override fun onResponse(call: Call<com.simats.localfoodies.models.LoginResponse>, response: Response<com.simats.localfoodies.models.LoginResponse>) {
                btn.isEnabled = true
                btn.text = "Login"
                pb.visibility = android.view.View.GONE

                if (response.isSuccessful) {
                    val user = response.body()
                    Toast.makeText(this@LoginActivity, "Login Successful! Welcome ${user?.full_name}", Toast.LENGTH_SHORT).show()

                    // Save login state
                    val sharedPrefs = getSharedPreferences("user_prefs", MODE_PRIVATE)
                    with(sharedPrefs.edit()) {
                        putBoolean("is_logged_in", true)
                        putInt("user_id", user?.id ?: -1)
                        putString("user_name", user?.full_name)
                        putString("user_email", user?.email)
                        apply()
                    }

                    val target = intent.getStringExtra("TARGET_DESTINATION")
                    val nextIntent = if (target == "HOME_COOK_REGISTRATION") {
                        Intent(this@LoginActivity, HomeCookRegistrationActivity::class.java)
                    } else {
                        Intent(this@LoginActivity, MainActivity::class.java)
                    }
                    nextIntent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(nextIntent)
                    finish()
                } else {
                    val errorMsg = response.errorBody()?.string() ?: "Invalid credentials"
                    Toast.makeText(this@LoginActivity, "Login Failed: $errorMsg", Toast.LENGTH_LONG).show()
                }
            }

            override fun onFailure(call: Call<com.simats.localfoodies.models.LoginResponse>, t: Throwable) {
                btn.isEnabled = true
                btn.text = "Login"
                pb.visibility = android.view.View.GONE
                Toast.makeText(this@LoginActivity, "Network Error: ${t.message}", Toast.LENGTH_LONG).show()
            }
        })
    }
}
