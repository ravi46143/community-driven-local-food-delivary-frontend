package com.simats.localfoodies

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class RoleSelectionActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_role_selection)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val clCustomer = findViewById<View>(R.id.clCustomer)
        val clChef = findViewById<View>(R.id.clChef)

        clCustomer.setOnClickListener {
            startActivity(Intent(this, CustomerLoginActivity::class.java))
        }

        clChef.setOnClickListener {
            val intent = Intent(this@RoleSelectionActivity, ChefLoginActivity::class.java)
            startActivity(intent)
        }
    }

    private fun navigateToLogin(role: String) {
        val intent = Intent(this, LoginActivity::class.java)
        intent.putExtra("SELECTED_ROLE", role)
        startActivity(intent)
        finish()
    }
}
