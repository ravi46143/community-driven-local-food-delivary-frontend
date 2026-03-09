package com.simats.localfoodies

import android.os.Bundle
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton

class ChatActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_chat)

        setupListeners()
        
        // Populate partner info if passed via intent
        val partnerName = intent.getStringExtra("PARTNER_NAME") ?: "Rajesh Kumar"
        findViewById<TextView>(R.id.tvPartnerName)?.text = partnerName
    }

    private fun setupListeners() {
        findViewById<ImageButton>(R.id.btnBack)?.setOnClickListener {
            finish()
        }

        findViewById<AppCompatButton>(R.id.btnSend)?.setOnClickListener {
            val etMessage = findViewById<EditText>(R.id.etMessage)
            val message = etMessage?.text?.toString() ?: ""
            if (message.isNotEmpty()) {
                // In a real app, this would send the message to a backend/socket
                etMessage?.text?.clear()
                // For demo, we just clear the input
            }
        }
    }
}
