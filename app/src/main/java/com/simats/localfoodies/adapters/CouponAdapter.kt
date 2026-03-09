package com.simats.localfoodies.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.appcompat.widget.AppCompatButton
import androidx.recyclerview.widget.RecyclerView
import com.simats.localfoodies.R
import com.simats.localfoodies.models.Coupon

class CouponAdapter(
    private val coupons: List<Coupon>,
    private val onApplyClicked: (Coupon) -> Unit
) : RecyclerView.Adapter<CouponAdapter.CouponViewHolder>() {

    class CouponViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val code: TextView = view.findViewById(R.id.tvCouponCode)
        val description: TextView = view.findViewById(R.id.tvCouponDescription)
        val discount: TextView = view.findViewById(R.id.tvDiscountAmount)
        val btnApply: AppCompatButton = view.findViewById(R.id.btnApplyCoupon)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CouponViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_coupon, parent, false)
        return CouponViewHolder(view)
    }

    override fun onBindViewHolder(holder: CouponViewHolder, position: Int) {
        val coupon = coupons[position]
        holder.code.text = coupon.code
        holder.description.text = coupon.description
        holder.discount.text = "Save ₹${coupon.discount} (On orders above ₹${coupon.minOrder})"
        
        holder.btnApply.setOnClickListener {
            onApplyClicked(coupon)
        }
    }

    override fun getItemCount() = coupons.size
}
