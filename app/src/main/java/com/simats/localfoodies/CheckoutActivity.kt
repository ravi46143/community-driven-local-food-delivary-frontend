package com.simats.localfoodies

import android.content.res.ColorStateList
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import com.razorpay.Checkout
import com.razorpay.PaymentData
import com.razorpay.PaymentResultWithDataListener
import com.simats.localfoodies.models.Address
import com.simats.localfoodies.models.AddressResponse
import com.simats.localfoodies.models.CartManager
import com.simats.localfoodies.models.OrderCreate
import com.simats.localfoodies.models.OrderItemRequest
import com.simats.localfoodies.models.OrderResponse
import com.simats.localfoodies.network.RetrofitClient
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class CheckoutActivity : AppCompatActivity(), PaymentResultWithDataListener {

    private val apiService = RetrofitClient.instance
    private val addressList = mutableListOf<Address>()
    private var selectedAddressIndex = 0
    private var selectedPaymentMethod = "COD" // default to COD

    private lateinit var llAddressContainer: LinearLayout
    private lateinit var llOrderItemsContainer: LinearLayout
    private lateinit var tvHeaderSubtitle: TextView
    private lateinit var tvItemTotal: TextView
    private lateinit var tvTotalPayableSummary: TextView
    private lateinit var tvTotalPayableBottom: TextView
    private lateinit var tvSelectedPaymentMethod: TextView
    private lateinit var etNote: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_checkout)

        // Pre-load Razorpay for faster checkout
        Checkout.preload(applicationContext)

        llAddressContainer = findViewById(R.id.llAddressContainer)
        llOrderItemsContainer = findViewById(R.id.llOrderItemsContainer)
        tvHeaderSubtitle = findViewById(R.id.tvHeaderSubtitle)
        tvItemTotal = findViewById(R.id.tvItemTotal)
        tvTotalPayableSummary = findViewById(R.id.tvTotalPayableSummary)
        tvTotalPayableBottom = findViewById(R.id.tvTotalPayableBottom)
        tvSelectedPaymentMethod = findViewById(R.id.tvSelectedPaymentMethod)
        etNote = findViewById(R.id.etNote)

        setupHeader()
        loadAddresses()
        setupAddNewAddress()
        renderOrderSummary()
        setupPaymentSelection()
        setupPlaceOrder()
        updateTotalAmount()
    }

    private fun setupHeader() {
        findViewById<View>(R.id.btnBack).setOnClickListener { finish() }
    }

    private fun loadAddresses() {
        val userId = getSharedPreferences("user_prefs", MODE_PRIVATE).getInt("user_id", -1)
        if (userId == -1) {
            addressList.add(Address(
                id = 1, label = "Home",
                address_line = "Flat 203, Santro City Apartments, Miyapur, Hyderabad - 500049",
                city = "Hyderabad", pincode = "500049", isDefault = true
            ))
            selectedAddressIndex = 0
            renderAddressCards()
            return
        }

        apiService.getAddresses(userId).enqueue(object : Callback<List<AddressResponse>> {
            override fun onResponse(call: Call<List<AddressResponse>>, response: Response<List<AddressResponse>>) {
                val list = if (response.isSuccessful) response.body() ?: emptyList() else emptyList()
                addressList.clear()
                if (list.isEmpty()) {
                    addressList.add(Address(
                        id = 1, label = "Home",
                        address_line = "Flat 203, Santro City Apartments, Miyapur, Hyderabad - 500049",
                        city = "Hyderabad", pincode = "500049", isDefault = true
                    ))
                } else {
                    addressList.addAll(list.map { resp ->
                        Address(
                            id = resp.id, label = resp.label, address_line = resp.address_line,
                            landmark = resp.landmark, area = resp.area, city = resp.city,
                            state = resp.state, pincode = resp.pincode,
                            latitude = resp.latitude, longitude = resp.longitude, isDefault = false
                        )
                    })
                }
                // Automatically select the first address if no default is found
                selectedAddressIndex = addressList.indexOfFirst { it.isDefault }.takeIf { it >= 0 } ?: 0
                renderAddressCards()
                
                // Update header total immediately
                renderOrderSummary()
            }

            override fun onFailure(call: Call<List<AddressResponse>>, t: Throwable) {
                addressList.add(Address(
                    id = 1, label = "Home",
                    address_line = "Flat 203, Santro City Apartments, Miyapur, Hyderabad - 500049",
                    city = "Hyderabad", pincode = "500049", isDefault = true
                ))
                selectedAddressIndex = 0
                renderAddressCards()
            }
        })
    }

    private fun renderAddressCards() {
        llAddressContainer.removeAllViews()
        addressList.forEachIndexed { index, address ->
            val cardView = LayoutInflater.from(this)
                .inflate(R.layout.item_checkout_address, llAddressContainer, false)

            cardView.findViewById<TextView>(R.id.tvAddressLabel).text = address.label
            cardView.findViewById<TextView>(R.id.tvAddressLine).text  = address.address_line

            val rb = cardView.findViewById<RadioButton>(R.id.rbAddress)
            rb.isChecked = (index == selectedAddressIndex)

            val tvDefault = cardView.findViewById<TextView>(R.id.tvDefaultBadge)
            tvDefault.visibility = if (address.isDefault) View.VISIBLE else View.GONE

            cardView.setBackgroundResource(
                if (index == selectedAddressIndex) R.drawable.bg_card_selected
                else R.drawable.bg_card_unselected
            )

            if (index == selectedAddressIndex) {
                rb.buttonTintList = ColorStateList.valueOf(resources.getColor(R.color.bg_checkout_orange, theme))
            }

            val clickListener = View.OnClickListener {
                selectedAddressIndex = index
                renderAddressCards()
            }
            cardView.setOnClickListener(clickListener)
            rb.setOnClickListener(clickListener)

            val ivIcon = cardView.findViewById<ImageView>(R.id.ivAddressIcon)
            val tintColor = if (index == selectedAddressIndex)
                resources.getColor(R.color.bg_checkout_orange, theme) else 0xFF888888.toInt()
            ivIcon.imageTintList = ColorStateList.valueOf(tintColor)

            llAddressContainer.addView(cardView)
        }
    }

    private fun setupAddNewAddress() {
        try {
            findViewById<View>(R.id.btnAddNewAddress).setOnClickListener {
                val sheet = AddAddressBottomSheet()
                sheet.onAddressSaved = { newAddress ->
                    addressList.add(newAddress)
                    selectedAddressIndex = addressList.size - 1
                    renderAddressCards()
                    Toast.makeText(this, "${newAddress.label} address added!", Toast.LENGTH_SHORT).show()
                }
                sheet.show(supportFragmentManager, "AddAddressBottomSheet")
            }
        } catch (_: Exception) {}
    }

    private fun renderOrderSummary() {
        llOrderItemsContainer.removeAllViews()
        val cartItems = CartManager.cartItems.value
        cartItems.forEach { item ->
            val itemView = LayoutInflater.from(this)
                .inflate(R.layout.item_checkout_order_summary, llOrderItemsContainer, false)
            itemView.findViewById<TextView>(R.id.tvDishName).text = item.dish.name
            itemView.findViewById<TextView>(R.id.tvDishDesc).text = item.dish.description
            itemView.findViewById<TextView>(R.id.tvPrice).text = "₹${item.dish.price * item.quantity}"
            itemView.findViewById<TextView>(R.id.tvQty).text = "Qty: ${item.quantity}"
            itemView.findViewById<TextView>(R.id.tvUnitPrice).text = "₹${item.dish.price} each"
            llOrderItemsContainer.addView(itemView)
        }
        val count = cartItems.sumOf { it.quantity }
        val total = CartManager.getToPay()
        tvHeaderSubtitle.text = "$count item${if (count > 1) "s" else ""} • ₹$total"
        tvItemTotal.text = "₹${CartManager.getItemTotal()}"
        tvTotalPayableSummary.text = "₹$total"
        tvTotalPayableBottom.text = "₹$total"
    }

    private fun setupPaymentSelection() {
        val llUPI    = findViewById<View>(R.id.llPaymentUPI)
        val llWallet = findViewById<View>(R.id.llPaymentWallet)
        val llCOD    = findViewById<View>(R.id.llPaymentCOD)
        val rbUPI    = findViewById<RadioButton>(R.id.rbUPI)
        val rbWallet = findViewById<RadioButton>(R.id.rbWallet)
        val rbCOD    = findViewById<RadioButton>(R.id.rbCOD)

        fun selectMethod(method: String, selectedLayout: View, rb: RadioButton) {
            selectedPaymentMethod = method
            tvSelectedPaymentMethod.text = method
            rbUPI.isChecked = false; rbWallet.isChecked = false; rbCOD.isChecked = false
            rb.isChecked = true
            llUPI.setBackgroundResource(R.drawable.bg_card_unselected)
            llWallet.setBackgroundResource(R.drawable.bg_card_unselected)
            llCOD.setBackgroundResource(R.drawable.bg_card_unselected)
            selectedLayout.setBackgroundResource(R.drawable.bg_card_selected)
        }

        // Default select COD
        selectMethod("COD", llCOD, rbCOD)

        llUPI.setOnClickListener { selectMethod("Razorpay", llUPI, rbUPI) }
        llWallet.setOnClickListener { selectMethod("Wallet", llWallet, rbWallet) }
        llCOD.setOnClickListener { selectMethod("COD", llCOD, rbCOD) }
    }

    private fun setupPlaceOrder() {
        val btnPlace = findViewById<View>(R.id.btnPlaceOrder)
        btnPlace.setOnClickListener {
            val cartItems = CartManager.cartItems.value
            if (cartItems.isEmpty()) {
                Toast.makeText(this, "Your cart is empty", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (addressList.isEmpty()) {
                Toast.makeText(this, "Please select a delivery address", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (selectedPaymentMethod == "Razorpay") {
                // Launch Razorpay checkout before placing order
                startRazorpayCheckout()
            } else {
                placeOrder()
            }
        }
    }

    private fun startRazorpayCheckout() {
        val prefs = getSharedPreferences("user_prefs", MODE_PRIVATE)
        val customerName = prefs.getString("full_name", "Customer") ?: "Customer"
        val customerPhone = prefs.getString("phone", "9999999999") ?: "9999999999"
        val totalPaise = (CartManager.getToPay() * 100).toLong() // Razorpay needs amount in paise

        val checkout = Checkout()
        // 👇 Use your Razorpay TEST Key ID here (starts with rzp_test_)
        checkout.setKeyID("rzp_test_SNqXMVpUAK4nWE")
        checkout.setImage(R.mipmap.ic_launcher)

        try {
            val options = JSONObject().apply {
                put("name", "LocalFoodies")
                put("description", "Food Order Payment")
                put("image", "https://s3.amazonaws.com/rzp-mobile/images/rzp.png")
                put("currency", "INR")
                put("amount", if (totalPaise < 100) 100 else totalPaise) // Min 100 paise (₹1)
                put("prefill", JSONObject().apply {
                    put("name", customerName)
                    put("contact", customerPhone)
                })
                put("theme", JSONObject().apply {
                    put("color", "#FF6B35")
                })
            }
            checkout.open(this, options)
        } catch (e: Exception) {
            Toast.makeText(this, "Payment launch failed: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    // Called by Razorpay SDK on payment success
    override fun onPaymentSuccess(razorpayPaymentId: String?, paymentData: PaymentData?) {
        Toast.makeText(this, "Payment successful! Placing your order...", Toast.LENGTH_SHORT).show()
        placeOrder(razorpayPaymentId)
    }

    // Called by Razorpay SDK on payment failure
    override fun onPaymentError(errorCode: Int, errorDescription: String?, paymentData: PaymentData?) {
        val msg = when (errorCode) {
            Checkout.NETWORK_ERROR -> "Network error. Please check your connection."
            Checkout.INVALID_OPTIONS -> "Payment configuration error."
            else -> errorDescription ?: "Payment failed. Please try again."
        }
        Toast.makeText(this, msg, Toast.LENGTH_LONG).show()
    }

    private fun placeOrder(razorpayPaymentId: String? = null) {
        val btnPlace = findViewById<View>(R.id.btnPlaceOrder)
        val cartItems = CartManager.cartItems.value
        
        if (addressList.isEmpty() || selectedAddressIndex >= addressList.size) {
            Toast.makeText(this, "Please select a delivery address", Toast.LENGTH_SHORT).show()
            return
        }
        
        val deliveryAddress = addressList[selectedAddressIndex]
        val fullAddress = "${deliveryAddress.label}: ${deliveryAddress.address_line}"
        val orderItems = cartItems.map { OrderItemRequest(it.dish.id, it.quantity) }
        val chefId = cartItems.first().dish.chefId
        val note = etNote.text.toString().trim()
        val paymentInfo = if (razorpayPaymentId != null) "Razorpay:$razorpayPaymentId" else selectedPaymentMethod
        val orderCreate = OrderCreate(
            chefId, orderItems, note, paymentInfo, fullAddress,
            deliveryAddress.latitude, deliveryAddress.longitude
        )

        val prefs = getSharedPreferences("user_prefs", MODE_PRIVATE)
        val userId = prefs.getInt("user_id", -1)
        val customerName = prefs.getString("full_name", "Customer") ?: "Customer"

        (btnPlace as? TextView)?.text = "Placing Order..."
        btnPlace.isEnabled = false

        apiService.createOrder(orderCreate, userId).enqueue(object : Callback<OrderResponse> {
            override fun onResponse(call: Call<OrderResponse>, response: Response<OrderResponse>) {
                btnPlace.isEnabled = true
                updateTotalAmount()
                if (response.isSuccessful) {
                    val order = response.body() ?: run {
                        Toast.makeText(this@CheckoutActivity, "Order placed but response was empty", Toast.LENGTH_SHORT).show()
                        return
                    }
                    CartManager.clearCart()
                    val intent = android.content.Intent(this@CheckoutActivity, OrderSuccessActivity::class.java).apply {
                        putExtra("order_id", order.id)
                        putExtra("order_total", order.totalAmount)
                        putExtra("customer_name", customerName)
                        putExtra("delivery_address", "${deliveryAddress.label}: ${deliveryAddress.address_line}")
                        putExtra("items_count", cartItems.size)
                        putExtra("chef_id", chefId)
                        val itemSummary = cartItems.joinToString(", ") { "${it.quantity}× ${it.dish.name}" }
                        putExtra("items_summary", itemSummary)
                        putExtra("payment_method", paymentInfo)
                    }
                    startActivity(intent)
                    finish()
                } else {
                    val err = response.errorBody()?.string() ?: "Order failed"
                    Toast.makeText(this@CheckoutActivity, "Error: $err", Toast.LENGTH_LONG).show()
                }
            }
            override fun onFailure(call: Call<OrderResponse>, t: Throwable) {
                btnPlace.isEnabled = true
                updateTotalAmount()
                Toast.makeText(this@CheckoutActivity, "Network error: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun updateTotalAmount() {
        val total = CartManager.getToPay()
        tvTotalPayableBottom.text = "₹$total"
        tvTotalPayableSummary.text = "₹$total"
        findViewById<AppCompatButton>(R.id.btnPlaceOrder).text = "Proceed to Pay"
    }
}
