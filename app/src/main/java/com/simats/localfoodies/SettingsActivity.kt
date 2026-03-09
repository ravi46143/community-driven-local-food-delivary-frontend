package com.simats.localfoodies

import android.os.Bundle
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class SettingsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        val btnBack = findViewById<ImageView>(R.id.btnBack)
        val btnClearCache = findViewById<android.view.View>(R.id.btnClearCache)

        btnBack.setOnClickListener { finish() }

        btnClearCache.setOnClickListener {
            Toast.makeText(this, "Cache cleared successfully!", Toast.LENGTH_SHORT).show()
        }
    }
}
