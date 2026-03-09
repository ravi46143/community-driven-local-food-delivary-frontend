package com.simats.localfoodies

import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import android.widget.RatingBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.simats.localfoodies.adapters.ChefDetailedReviewAdapter
import com.simats.localfoodies.models.Review
import com.simats.localfoodies.network.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ChefReviewsActivity : AppCompatActivity() {

    private lateinit var rvReviews: RecyclerView
    private lateinit var adapter: ChefDetailedReviewAdapter
    private var chefId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_chef_reviews)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        chefId = getSharedPreferences("user_prefs", MODE_PRIVATE).getInt("chef_id", -1)

        setupUI()
        if (chefId != -1) {
            fetchReviews()
        } else {
            finish()
        }
    }

    private fun setupUI() {
        findViewById<androidx.appcompat.widget.Toolbar>(R.id.toolbar).setNavigationOnClickListener { finish() }

        rvReviews = findViewById(R.id.rvChefReviews)
        rvReviews.layoutManager = LinearLayoutManager(this)
        adapter = ChefDetailedReviewAdapter(mutableListOf())
        rvReviews.adapter = adapter
    }

    private fun fetchReviews() {
        val progressBar = findViewById<ProgressBar>(R.id.progressBar)
        progressBar.visibility = View.VISIBLE

        RetrofitClient.instance.getChefReviews(chefId).enqueue(object : Callback<List<Review>> {
            override fun onResponse(call: Call<List<Review>>, response: Response<List<Review>>) {
                progressBar.visibility = View.GONE
                if (response.isSuccessful) {
                    val reviews = response.body() ?: emptyList()
                    updateReviewsUI(reviews)
                } else {
                    Toast.makeText(this@ChefReviewsActivity, "Failed to load reviews", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<List<Review>>, t: Throwable) {
                progressBar.visibility = View.GONE
                Toast.makeText(this@ChefReviewsActivity, "Network error", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun updateReviewsUI(reviews: List<Review>) {
        if (reviews.isEmpty()) {
            findViewById<View>(R.id.tvEmptyReviews).visibility = View.VISIBLE
            rvReviews.visibility = View.GONE
            return
        }

        findViewById<View>(R.id.tvEmptyReviews).visibility = View.GONE
        rvReviews.visibility = View.VISIBLE
        adapter.updateReviews(reviews)

        // Calculate Stats
        val avgRating = if (reviews.isNotEmpty()) reviews.map { it.rating }.average() else 0.0
        findViewById<TextView>(R.id.tvAvgRating).text = String.format("%.1f", avgRating)
        findViewById<RatingBar>(R.id.rbOverallStars).rating = avgRating.toFloat()
        findViewById<TextView>(R.id.tvTotalReviewsHeader).text = "${reviews.size} reviews"

        // Star Distribution
        val total = reviews.size.toFloat()
        val counts = IntArray(6) { 0 }
        reviews.forEach { counts[it.rating.toInt().coerceIn(1, 5)]++ }

        updateStarBar(5, counts[5], total, R.id.progress5, R.id.tvPercent5)
        updateStarBar(4, counts[4], total, R.id.progress4, R.id.tvPercent4)
        updateStarBar(3, counts[3], total, R.id.progress3, R.id.tvPercent3)
        updateStarBar(2, counts[2], total, R.id.progress2, R.id.tvPercent2)
        updateStarBar(1, counts[1], total, R.id.progress1, R.id.tvPercent1)
    }

    private fun updateStarBar(star: Int, count: Int, total: Float, progressId: Int, textId: Int) {
        val percent = if (total > 0) (count / total * 100).toInt() else 0
        findViewById<com.google.android.material.progressindicator.LinearProgressIndicator>(progressId).progress = percent
        findViewById<TextView>(textId).text = "$percent%"
    }
}
