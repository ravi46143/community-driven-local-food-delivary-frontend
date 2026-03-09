package com.simats.localfoodies.models

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import com.simats.localfoodies.network.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

object OrderRepository {
    private val _orders = MutableStateFlow<List<Order>>(emptyList())
    val orders: StateFlow<List<Order>> = _orders.asStateFlow()

    fun clear() {
        _orders.value = emptyList()
    }

    fun fetchOrders(userId: Int = 1) {
        RetrofitClient.instance.getOrderHistory(userId).enqueue(object : Callback<List<OrderResponse>> {
            override fun onResponse(call: Call<List<OrderResponse>>, response: Response<List<OrderResponse>>) {
                if (response.isSuccessful) {
                    val orderResponses = response.body() ?: emptyList()
                    val domainOrders = orderResponses.map { res ->
                        Order(
                            id = res.id,
                            kitchenName = "Kitchen #${res.id}",
                            itemsSummary = "${res.items.size} Item(s) • ₹${res.totalAmount.toInt()}",
                            dateTime = res.createdAt.take(16).replace("T", " at "),
                            totalAmount = res.totalAmount,
                            status = when (res.status.lowercase()) {
                                "pending", "accepted", "preparing", "out_for_delivery" -> OrderStatus.ACTIVE
                                "delivered" -> OrderStatus.DELIVERED
                                "declined", "cancelled" -> OrderStatus.CANCELLED
                                else -> OrderStatus.ACTIVE
                            },
                            paymentMethod = res.paymentMethod,
                            rawStatus = res.status,
                            deliveryAddress = res.deliveryAddress
                        )
                    }
                    _orders.value = domainOrders
                }
            }

            override fun onFailure(call: Call<List<OrderResponse>>, t: Throwable) {
                // Handle failure
            }
        })
    }

    fun addOrder(order: Order) {
        val currentList = _orders.value.toMutableList()
        currentList.add(0, order) // Add to top
        _orders.value = currentList
    }

    fun getActiveOrders() = _orders.value.filter { it.status == OrderStatus.ACTIVE }
    fun getOrderHistory() = _orders.value.filter { it.status != OrderStatus.ACTIVE }
    fun getActiveCount() = getActiveOrders().size
    fun getHistoryCount() = getOrderHistory().size
    fun getTotalCount() = _orders.value.size
}
