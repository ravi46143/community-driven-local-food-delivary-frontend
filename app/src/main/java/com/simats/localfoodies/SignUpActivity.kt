package com.simats.localfoodies

import android.os.Bundle
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

import android.content.Intent
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import com.simats.localfoodies.models.CustomerRegister
import com.simats.localfoodies.models.CustomerResponse
import com.simats.localfoodies.network.RetrofitClient
import com.simats.localfoodies.utils.PasswordUtils
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class SignUpActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_sign_up)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val etFullName = findViewById<EditText>(R.id.etFullName)
        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etPhone = findViewById<EditText>(R.id.etPhone)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val etConfirmPassword = findViewById<EditText>(R.id.etConfirmPassword)
        val cbTerms = findViewById<android.widget.CheckBox>(R.id.cbTerms)
        val btnCreateAccount = findViewById<Button>(R.id.btnCreateAccount)
        val pbLoading = findViewById<android.widget.ProgressBar>(R.id.pbLoading)
        val ivPasswordToggle = findViewById<android.widget.ImageView>(R.id.ivPasswordToggle)
        val ivConfirmPasswordToggle = findViewById<android.widget.ImageView>(R.id.ivConfirmPasswordToggle)

        PasswordUtils.setupPasswordToggle(etPassword, ivPasswordToggle)
        PasswordUtils.setupPasswordToggle(etConfirmPassword, ivConfirmPasswordToggle)

        btnCreateAccount.setOnClickListener {
            val fullName = etFullName.text.toString().trim()
            val email = etEmail.text.toString().trim()
            val phone = etPhone.text.toString().trim()
            val password = etPassword.text.toString()
            val confirmPassword = etConfirmPassword.text.toString()

            if (fullName.isEmpty()) { etFullName.error = "Name required"; return@setOnClickListener }
            if (email.isEmpty()) { etEmail.error = "Email required"; return@setOnClickListener }
            if (phone.isEmpty()) { etPhone.error = "Phone required"; return@setOnClickListener }
            if (password.isEmpty()) { etPassword.error = "Password required"; return@setOnClickListener }

            if (password != confirmPassword) {
                Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (!cbTerms.isChecked) {
                Toast.makeText(this, "Please agree to the Terms and Conditions", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Start Request
            btnCreateAccount.isEnabled = false
            btnCreateAccount.text = ""
            pbLoading.visibility = android.view.View.VISIBLE

            val request = CustomerRegister(fullName, email, phone, password, confirmPassword)
            registerUser(request, btnCreateAccount, pbLoading)
        }

        findViewById<TextView>(R.id.tvLoginLink).setOnClickListener {
            finish()
        }

        findViewById<android.view.View>(R.id.llBack).setOnClickListener {
            finish()
        }
    }

    private fun registerUser(request: CustomerRegister, btn: Button, pb: android.view.View) {
        RetrofitClient.instance.registerCustomer(request).enqueue(object : Callback<CustomerResponse> {
            override fun onResponse(call: Call<CustomerResponse>, response: Response<CustomerResponse>) {
                btn.isEnabled = true
                btn.text = "Create Account"
                pb.visibility = android.view.View.GONE

                if (response.isSuccessful) {
                    val user = response.body()
                    // Auto-login
                    val sharedPrefs = getSharedPreferences("user_prefs", MODE_PRIVATE)
                    with(sharedPrefs.edit()) {
                        putBoolean("is_logged_in", true)
                        putInt("user_id", user?.id ?: -1)
                        putString("user_name", user?.full_name)
                        putString("user_email", user?.email)
                        putString("user_phone", user?.phone)
                        putString("access_token", user?.access_token)
                        apply()
                    }

                    androidx.appcompat.app.AlertDialog.Builder(this@SignUpActivity)
                        .setTitle("Success")
                        .setMessage("Account created successfully!")
                        .setPositiveButton("Continue") { _, _ ->
                            val intent = Intent(this@SignUpActivity, MainActivity::class.java)
                            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                            startActivity(intent)
                            finish()
                        }
                        .setCancelable(false)
                        .show()
                } else {
                    val errorMsg = response.errorBody()?.string() ?: "Unknown error"
                    Toast.makeText(this@SignUpActivity, "Registration Failed: $errorMsg", Toast.LENGTH_LONG).show()
                }
            }

            override fun onFailure(call: Call<CustomerResponse>, t: Throwable) {
                btn.isEnabled = true
                btn.text = "Create Account"
                pb.visibility = android.view.View.GONE
                Toast.makeText(this@SignUpActivity, "Network Error: ${t.message}. Is your backend running?", Toast.LENGTH_LONG).show()
            }
        })
    }
}
