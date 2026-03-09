package com.simats.localfoodies.models

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object CartManager {
    private val _cartItems = MutableStateFlow<List<CartItem>>(emptyList())
    val cartItems: StateFlow<List<CartItem>> = _cartItems.asStateFlow()

    private val _appliedCoupon = MutableStateFlow<Coupon?>(null)
    val appliedCoupon: StateFlow<Coupon?> = _appliedCoupon.asStateFlow()

    fun addItem(dish: Dish, quantity: Int = 1) {
        val currentList = _cartItems.value.toMutableList()
        val index = currentList.indexOfFirst { it.dish.id == dish.id }
        
        if (index != -1) {
            val item = currentList[index]
            currentList[index] = item.copy(quantity = item.quantity + quantity)
        } else {
            currentList.add(CartItem(dish, quantity))
        }
        _cartItems.value = currentList
    }

    fun removeItem(dishId: Int) {
        val currentList = _cartItems.value.toMutableList()
        currentList.removeAll { it.dish.id == dishId }
        _cartItems.value = currentList
        if (currentList.isEmpty()) {
            _appliedCoupon.value = null
        }
    }

    fun updateQuantity(dishId: Int, delta: Int) {
        val currentList = _cartItems.value.toMutableList()
        val index = currentList.indexOfFirst { it.dish.id == dishId }
        
        if (index != -1) {
            val item = currentList[index]
            val newQuantity = item.quantity + delta
            if (newQuantity <= 0) {
                currentList.removeAt(index)
            } else {
                currentList[index] = item.copy(quantity = newQuantity)
            }
        }
        _cartItems.value = currentList
        if (currentList.isEmpty()) {
            _appliedCoupon.value = null
        }
    }

    fun applyCoupon(coupon: Coupon?) {
        _appliedCoupon.value = coupon
    }

    fun getCartCount(): Int = _cartItems.value.sumOf { it.quantity }
    
    fun getItemTotal(): Int = _cartItems.value.sumOf { (it.dish.price * it.quantity).toInt() }
    
    fun getDiscount(): Int {
        val coupon = _appliedCoupon.value ?: return 0
        return if (getItemTotal() >= coupon.minOrder) coupon.discount else 0
    }

    fun getToPay(packageFee: Int = 10): Int {
        val total = getItemTotal()
        if (total == 0) return 0
        val discount = getDiscount()
        return (total + packageFee - discount).coerceAtLeast(0)
    }

    fun clearCart() {
        _cartItems.value = emptyList()
        _appliedCoupon.value = null
    }
}
