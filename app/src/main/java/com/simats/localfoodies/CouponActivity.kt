package com.simats.localfoodies

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.simats.localfoodies.adapters.CouponAdapter
import com.simats.localfoodies.models.CartManager
import com.simats.localfoodies.models.Coupon

class CouponActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_coupon)

        findViewById<View>(R.id.btnBack).setOnClickListener {
            finish()
        }

        setupRecyclerView()
    }

    private fun setupRecyclerView() {
        val rvCoupons = findViewById<RecyclerView>(R.id.rvCoupons)
        
        val dummyCoupons = listOf(
            Coupon("WELCOME100", 100, "Get ₹100 off on your order!", 399),
            Coupon("HEALTHY20", 20, "Enjoy healthy savings of ₹20", 0),
            Coupon("BARTABS50", 50, "Special discount for our regulars!", 249),
            Coupon("FESTIVE75", 75, "Celebrate with ₹75 off", 499)
        )

        val adapter = CouponAdapter(dummyCoupons) { coupon ->
            if (CartManager.getItemTotal() >= coupon.minOrder) {
                CartManager.applyCoupon(coupon)
                android.widget.Toast.makeText(this, "Coupon ${coupon.code} Applied!", android.widget.Toast.LENGTH_SHORT).show()
                finish()
            } else {
                android.widget.Toast.makeText(this, "Minimum order for this coupon is ₹${coupon.minOrder}", android.widget.Toast.LENGTH_LONG).show()
            }
        }

        rvCoupons.layoutManager = LinearLayoutManager(this)
        rvCoupons.adapter = adapter
    }
}
