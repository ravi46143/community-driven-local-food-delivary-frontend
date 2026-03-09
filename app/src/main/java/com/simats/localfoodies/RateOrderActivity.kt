package com.simats.localfoodies

import android.app.Dialog
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.view.Window
import android.widget.RatingBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.simats.localfoodies.models.OrderRatingRequest
import com.simats.localfoodies.models.OrderResponse
import com.simats.localfoodies.network.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class RateOrderActivity : AppCompatActivity() {

    private lateinit var etComment: TextInputEditText
    private lateinit var ratingBar: RatingBar
    private lateinit var btnSubmit: MaterialButton
    private lateinit var tvCharCount: TextView
    private lateinit var tvRatingLabel: TextView
    private var orderId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_rate_order)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        orderId = intent.getIntExtra("order_id", -1)
        if (orderId == -1) {
            finish()
            return
        }

        findViewById<TextView>(R.id.tvOrderNumber).text = "Order #$orderId"

        setupUI()
    }

    private fun setupUI() {
        findViewById<View>(R.id.btnBack).setOnClickListener { finish() }

        etComment = findViewById(R.id.etComment)
        ratingBar = findViewById(R.id.ratingBar)
        btnSubmit = findViewById(R.id.btnSubmitReview)
        tvCharCount = findViewById(R.id.tvCharCount)
        tvRatingLabel = findViewById(R.id.tvRatingLabel)

        ratingBar.onRatingBarChangeListener = RatingBar.OnRatingBarChangeListener { _, rating, _ ->
            updateSubmitButtonState(rating)
            tvRatingLabel.text = getRatingLabel(rating)
            tvRatingLabel.visibility = if (rating > 0) View.VISIBLE else View.GONE
        }

        etComment.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                tvCharCount.text = "${s?.length ?: 0}/500"
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        btnSubmit.setOnClickListener {
            submitRating()
        }
    }

    private fun getRatingLabel(rating: Float): String {
        return when (rating.toInt()) {
            1 -> "😞 Terrible"
            2 -> "😕 Bad"
            3 -> "😐 Okay"
            4 -> "😊 Good"
            5 -> "🤩 Excellent!"
            else -> ""
        }
    }

    private fun updateSubmitButtonState(rating: Float) {
        if (rating > 0) {
            btnSubmit.isEnabled = true
            btnSubmit.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#4CAF50"))
            btnSubmit.setTextColor(Color.WHITE)
        } else {
            btnSubmit.isEnabled = false
            btnSubmit.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#E0E0E0"))
            btnSubmit.setTextColor(Color.parseColor("#9E9E9E"))
        }
    }

    private fun submitRating() {
        val rating = ratingBar.rating.toDouble()
        val comment = etComment.text.toString().trim()

        if (rating <= 0) {
            Toast.makeText(this, "Please select a rating", Toast.LENGTH_SHORT).show()
            return
        }

        btnSubmit.isEnabled = false
        btnSubmit.text = "Submitting..."

        val request = OrderRatingRequest(rating, if (comment.isEmpty()) null else comment)

        RetrofitClient.instance.rateOrder(orderId, request).enqueue(object : Callback<OrderResponse> {
            override fun onResponse(call: Call<OrderResponse>, response: Response<OrderResponse>) {
                if (response.isSuccessful) {
                    showSuccessDialog(rating, comment)
                } else {
                    btnSubmit.isEnabled = true
                    btnSubmit.text = "Submit Review"
                    val errorMsg = when (response.code()) {
                        400 -> "This order cannot be rated yet"
                        404 -> "Order not found"
                        else -> "Failed to submit rating. Please try again."
                    }
                    Toast.makeText(this@RateOrderActivity, errorMsg, Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<OrderResponse>, t: Throwable) {
                btnSubmit.isEnabled = true
                btnSubmit.text = "Submit Review"
                Toast.makeText(this@RateOrderActivity, "Network error. Please check your connection.", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun showSuccessDialog(rating: Double, comment: String) {
        val dialog = Dialog(this)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setContentView(R.layout.dialog_review_success)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog.setCancelable(false)

        val starsText = "⭐".repeat(rating.toInt())
        dialog.findViewById<TextView>(R.id.tvDialogStars).text = starsText
        dialog.findViewById<TextView>(R.id.tvDialogRatingLabel).text = getRatingLabel(rating.toFloat())

        val tvComment = dialog.findViewById<TextView>(R.id.tvDialogComment)
        if (comment.isNotEmpty()) {
            tvComment.text = "\"$comment\""
            tvComment.visibility = View.VISIBLE
        } else {
            tvComment.visibility = View.GONE
        }

        dialog.findViewById<MaterialButton>(R.id.btnDialogDone).setOnClickListener {
            dialog.dismiss()
            // Navigate to MainActivity and open the Orders tab
            val intent = Intent(this, MainActivity::class.java)
            intent.putExtra("open_tab", "orders")
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            startActivity(intent)
            finish()
        }

        dialog.show()
    }
}
