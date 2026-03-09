package com.simats.localfoodies

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import android.widget.TextView
import android.widget.LinearLayout
import com.simats.localfoodies.adapters.CartAdapter
import com.simats.localfoodies.models.CartManager
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class CartFragment : Fragment() {

    private lateinit var rvCartItems: RecyclerView
    private lateinit var tvItemTotal: TextView
    private lateinit var tvToPay: TextView
    private lateinit var llEmptyState: LinearLayout
    private lateinit var llCartContent: LinearLayout
    private lateinit var clCheckout: View
    private lateinit var btnCheckout: View
    private lateinit var cartAdapter: CartAdapter

    private lateinit var tvCouponTitle: TextView
    private lateinit var tvCouponSubtitle: TextView
    private lateinit var btnApply: TextView
    private lateinit var llDiscount: View
    private lateinit var tvDiscountAmount: TextView
    private lateinit var llSavingsBanner: View
    private lateinit var tvSavingsMessage: TextView

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.fragment_cart, container, false)
        
        rvCartItems = view.findViewById(R.id.rvCartItems)
        tvItemTotal = view.findViewById(R.id.tvItemTotal)
        tvToPay = view.findViewById(R.id.tvToPay)
        llEmptyState = view.findViewById(R.id.llEmptyState)
        llCartContent = view.findViewById(R.id.llCartContent)
        clCheckout = view.findViewById(R.id.clCheckout)
        btnCheckout = view.findViewById(R.id.btnCheckout)
        
        tvCouponTitle = view.findViewById(R.id.tvCouponTitle)
        tvCouponSubtitle = view.findViewById(R.id.tvCouponSubtitle)
        btnApply = view.findViewById(R.id.btnApply)
        llDiscount = view.findViewById(R.id.llDiscount)
        tvDiscountAmount = view.findViewById(R.id.tvDiscountAmount)
        llSavingsBanner = view.findViewById(R.id.llSavingsBanner)
        tvSavingsMessage = view.findViewById(R.id.tvSavingsMessage)

        setupRecyclerView()
        observeCart()
        observeCoupon()
        
        view.findViewById<View>(R.id.btnApply).setOnClickListener {
            val intent = android.content.Intent(requireContext(), CouponActivity::class.java)
            startActivity(intent)
        }
        
        // Also allow clicking the whole card if possible (optional but better UX)
        tvCouponTitle.parent?.let { parent ->
            (parent as View).setOnClickListener {
                val intent = android.content.Intent(requireContext(), CouponActivity::class.java)
                startActivity(intent)
            }
        }

        btnCheckout.setOnClickListener {
            val intent = android.content.Intent(requireContext(), CheckoutActivity::class.java)
            startActivity(intent)
        }

        return view
    }

    private fun setupRecyclerView() {
        cartAdapter = CartAdapter(emptyList()) {
            updateCartUI()
        }
        rvCartItems.layoutManager = LinearLayoutManager(requireContext())
        rvCartItems.adapter = cartAdapter
    }

    private fun observeCart() {
        viewLifecycleOwner.lifecycleScope.launch {
            CartManager.cartItems.collectLatest { items ->
                cartAdapter.updateItems(items)
                updateCartUI(items.isEmpty())
            }
        }
    }

    private fun observeCoupon() {
        viewLifecycleOwner.lifecycleScope.launch {
            CartManager.appliedCoupon.collectLatest { coupon ->
                updateCartUI()
            }
        }
    }

    private fun updateCartUI(isEmpty: Boolean = CartManager.cartItems.value.isEmpty()) {
        if (isEmpty) {
            llEmptyState.visibility = View.VISIBLE
            llCartContent.visibility = View.GONE
            clCheckout.visibility = View.GONE
        } else {
            llEmptyState.visibility = View.GONE
            llCartContent.visibility = View.VISIBLE
            clCheckout.visibility = View.VISIBLE
            
            val itemTotal = CartManager.getItemTotal()
            tvItemTotal.text = "₹$itemTotal"
            
            val coupon = CartManager.appliedCoupon.value
            val discount = CartManager.getDiscount()
            
            if (coupon != null && discount > 0) {
                tvCouponTitle.text = coupon.code
                tvCouponSubtitle.text = "Coupon applied successfully"
                btnApply.text = "Remove"
                btnApply.setTextColor(android.graphics.Color.RED)
                btnApply.setOnClickListener {
                    CartManager.applyCoupon(null)
                    btnApply.setOnClickListener {
                        val intent = android.content.Intent(requireContext(), CouponActivity::class.java)
                        startActivity(intent)
                    }
                }
                
                llDiscount.visibility = View.VISIBLE
                tvDiscountAmount.text = "-₹$discount"
                
                llSavingsBanner.visibility = View.VISIBLE
                tvSavingsMessage.text = "🎉 You saved ₹$discount on this order"
            } else {
                tvCouponTitle.text = "Apply Coupon"
                tvCouponSubtitle.text = "Save more with offers"
                btnApply.text = "Apply"
                btnApply.setTextColor(resources.getColor(R.color.primary_green))
                btnApply.setOnClickListener {
                    val intent = android.content.Intent(requireContext(), CouponActivity::class.java)
                    startActivity(intent)
                }
                
                llDiscount.visibility = View.GONE
                llSavingsBanner.visibility = View.GONE
            }
            
            tvToPay.text = "₹${CartManager.getToPay()}"
        }
    }
}
