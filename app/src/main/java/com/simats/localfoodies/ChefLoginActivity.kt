package com.simats.localfoodies

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.simats.localfoodies.models.LoginRequest
import com.simats.localfoodies.network.RetrofitClient
import com.simats.localfoodies.utils.PasswordUtils
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ChefLoginActivity : AppCompatActivity() {

    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText
    private lateinit var btnLogin: View
    private lateinit var pbLoading: ProgressBar
    private lateinit var tvRegister: TextView
    private lateinit var ivPasswordToggle: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // If already a chef, go straight to dashboard
        val sharedPrefs = getSharedPreferences("user_prefs", MODE_PRIVATE)
        val chefId = sharedPrefs.getInt("chef_id", -1)
        if (chefId != -1) {
            val intent = Intent(this, ChefDashboardActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
            return
        }

        enableEdgeToEdge()
        setContentView(R.layout.activity_chef_login)

        initViews()
        setupListeners()
    }

    private fun initViews() {
        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)
        btnLogin = findViewById(R.id.btnLogin)
        pbLoading = findViewById(R.id.pbLoading)
        tvRegister = findViewById(R.id.tvRegister)
        ivPasswordToggle = findViewById(R.id.ivPasswordToggle)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    private fun setupListeners() {
        findViewById<View>(R.id.btnBack).setOnClickListener {
            finish()
        }

        PasswordUtils.setupPasswordToggle(etPassword, ivPasswordToggle)

        btnLogin.setOnClickListener {
            performLogin()
        }

        tvRegister.setOnClickListener {
            val intent = Intent(this, HomeCookRegistrationActivity::class.java)
            startActivity(intent)
        }
    }

    private fun performLogin() {
        val email = etEmail.text.toString().trim()
        val password = etPassword.text.toString().trim()

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
            return
        }

        btnLogin.isEnabled = false
        pbLoading.visibility = View.VISIBLE

        val loginRequest = com.simats.localfoodies.models.ChefLoginRequest(email, password)
        RetrofitClient.instance.chefLogin(loginRequest).enqueue(object : Callback<com.simats.localfoodies.models.ChefLoginResponse> {
            override fun onResponse(call: Call<com.simats.localfoodies.models.ChefLoginResponse>, response: Response<com.simats.localfoodies.models.ChefLoginResponse>) {
                pbLoading.visibility = View.GONE
                btnLogin.isEnabled = true

                if (response.isSuccessful) {
                    val res = response.body()
                    val sharedPrefs = getSharedPreferences("user_prefs", MODE_PRIVATE)
                    val chefId = res?.chefId ?: -1

                    with(sharedPrefs.edit()) {
                        putBoolean("is_chef_logged_in", true)
                        putInt("chef_id", chefId)
                        putString("user_name", res?.full_name)
                        putString("user_email", res?.email)
                        putString("user_phone", res?.phone)
                        putString("user_address", res?.address)
                        putString("user_image", res?.imageUrl)
                        putString("access_token", res?.accessToken)
                        apply()
                    }

                    if (chefId != -1) {
                        RetrofitClient.instance.getChefDetails(chefId).enqueue(object : Callback<com.simats.localfoodies.models.Chef> {
                            override fun onResponse(call: Call<com.simats.localfoodies.models.Chef>, resp: Response<com.simats.localfoodies.models.Chef>) {
                                val chef = resp.body()
                                val kitchenName = chef?.kitchenName ?: chef?.name
                                val imageUrl = chef?.imageUrl
                                
                                with(sharedPrefs.edit()) {
                                    if (!kitchenName.isNullOrEmpty()) putString("kitchen_name", kitchenName)
                                    if (!imageUrl.isNullOrEmpty()) putString("user_image", imageUrl)
                                    apply()
                                }
                            }
                            override fun onFailure(call: Call<com.simats.localfoodies.models.Chef>, t: Throwable) {}
                        })
                        
                        Toast.makeText(this@ChefLoginActivity, "Welcome back, Chef!", Toast.LENGTH_SHORT).show()
                        val intent = Intent(this@ChefLoginActivity, ChefDashboardActivity::class.java)
                        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        startActivity(intent)
                        finish()
                    }
                } else {
                    val errorMsg = response.errorBody()?.string() ?: "Invalid credentials"
                    if (response.code() == 404 || errorMsg.contains("not found", ignoreCase = true)) {
                        Toast.makeText(this@ChefLoginActivity, "Chef account not found. Please register.", Toast.LENGTH_LONG).show()
                    } else {
                        Toast.makeText(this@ChefLoginActivity, "Login failed: $errorMsg", Toast.LENGTH_SHORT).show()
                    }
                }
            }

            override fun onFailure(call: Call<com.simats.localfoodies.models.ChefLoginResponse>, t: Throwable) {
                pbLoading.visibility = View.GONE
                btnLogin.isEnabled = true
                Toast.makeText(this@ChefLoginActivity, "Network Error: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }
}
