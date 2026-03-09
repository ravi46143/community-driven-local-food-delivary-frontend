package com.simats.localfoodies.models

import com.google.gson.annotations.SerializedName


data class CustomerRegister(
    val full_name: String,
    val email: String,
    val phone: String,
    val password: String,
    val confirm_password: String
)

data class CustomerResponse(
    val id: Int?,          // from /customer_register response {"id": 20, ...}
    val full_name: String?,
    val email: String?,
    val phone: String?,
    val role: String?,
    val message: String?,
    val access_token: String?,
    val token_type: String?,
    @SerializedName("image_url") val imageUrl: String? = null,
    @SerializedName("chef_id") val chefId: Int? = null
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class LoginResponse(
    @SerializedName("user_id") val id: Int?,
    val full_name: String?,
    val email: String?,
    val phone: String?,
    val role: String?,
    val message: String?,
    val access_token: String?,
    val token_type: String?,
    @SerializedName("image_url") val imageUrl: String? = null,
    @SerializedName("chef_id") val chefId: Int? = null
)

data class Chef(
    val id: Int,
    val name: String,
    val rating: Double,
    @SerializedName("cuisines") val cuisines: String?,
    @SerializedName("delivery_time") val deliveryTime: String?,
    @SerializedName("is_online") val isOnline: Boolean,
    @SerializedName("image_url") val imageUrl: String?,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val address: String? = null,
    val bio: String? = null,
    @SerializedName("kitchen_name") val kitchenName: String? = null,
    @SerializedName("experience") val experience: String? = null,
    @SerializedName("daily_meals") val dailyMeals: String? = null,
    @SerializedName("cuisine_type") val cuisineType: String? = null,
    @SerializedName("food_category") val foodCategory: String? = null,
    val dishes: List<Dish>? = null
)

data class Dish(
    val id: Int,
    @SerializedName("chef_id") val chefId: Int,
    val name: String,
    val price: Double,
    val rating: Double,
    @SerializedName("is_veg") val isVeg: Boolean,
    val category: String?,
    @SerializedName("image_url") val imageUrl: String?,
    val tag: String?,
    val description: String? = null,
    val cuisine: String? = null,
    @SerializedName("food_type") val foodType: String? = null,
    @SerializedName("is_available") val isAvailable: Boolean = true,
    @SerializedName("prep_time") val prepTime: String? = "15m",
    val reviews: List<Review>? = null
)

data class Review(
    val id: Int,
    @SerializedName("user_id") val userId: Int,
    @SerializedName("dish_id") val dishId: Int,
    val rating: Double,
    val comment: String?,
    @SerializedName("created_at") val createdAt: String,
    @SerializedName("full_name") val fullName: String,
    @SerializedName("dish_name") val dishName: String? = null
)

data class ReviewCreate(
    @SerializedName("dish_id") val dishId: Int,
    val rating: Double,
    val comment: String?
)

data class OrderRatingRequest(
    val rating: Double,
    val comment: String?
)

data class Order(
    val id: Int,
    val kitchenName: String,
    val itemsSummary: String,
    val dateTime: String,
    val totalAmount: Double,
    val status: OrderStatus,
    val paymentMethod: String? = null,
    val rawStatus: String? = null,
    val deliveryAddress: String? = null
)

enum class OrderStatus {
    ACTIVE,
    DELIVERED,
    CANCELLED
}

data class OrderCreate(
    @SerializedName("chef_id") val chefId: Int,
    val items: List<OrderItemRequest>,
    @SerializedName("customer_note") val customerNote: String? = null,
    @SerializedName("payment_method") val paymentMethod: String? = "COD",
    @SerializedName("delivery_address") val deliveryAddress: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null
)

data class OrderItemRequest(
    @SerializedName("dish_id") val dishId: Int,
    val quantity: Int
)

data class OrderResponse(
    val id: Int,
    val status: String,
    @SerializedName("total_amount") val totalAmount: Double,
    @SerializedName("created_at") val createdAt: String,
    val items: List<OrderItemResponse>,
    @SerializedName("customer_name") val customerName: String? = null,
    @SerializedName("customer_rating") val customerRating: Double? = null,
    @SerializedName("customer_phone") val customerPhone: String? = null,
    @SerializedName("customer_orders_count") val customerOrdersCount: Int? = null,
    @SerializedName("delivery_address") val deliveryAddress: String? = null,
    @SerializedName("customer_note") val customerNote: String? = null,
    @SerializedName("payment_method") val paymentMethod: String? = "UPI",
    @SerializedName("chef_phone") val chefPhone: String? = null,
    @SerializedName("delivery_fee") val deliveryFee: Double? = 0.0,
    @SerializedName("platform_fee") val platformFee: Double? = 0.0,
    @SerializedName("chef_earnings") val chefEarnings: Double? = null
)

data class OrderItemResponse(
    val id: Int? = null,
    @SerializedName("dish_id") val dishId: Int? = null,
    val quantity: Int,
    val price: Double,
    @SerializedName("dish_name") val dishName: String? = null
)

data class OrderDetailResponse(
    val order_id: Int,
    val status: String,
    val total_amount: Double,
    val created_at: String,
    val customer: CustomerDetail,
    val delivery_address: AddressDetail?,
    val items: List<OrderItemDetail>,
    @SerializedName("customer_note") val customerNote: String? = null,
    @SerializedName("payment_method") val paymentMethod: String? = null,
    @SerializedName("kitchen_name") val kitchenName: String? = null,
    @SerializedName("chef_phone") val chefPhone: String? = null,
    @SerializedName("delivery_fee") val deliveryFee: Double? = 0.0,
    @SerializedName("platform_fee") val platformFee: Double? = 0.0
)

data class CustomerDetail(
    val name: String,
    val phone: String,
    val email: String
)

data class AddressDetail(
    val address_line: String?,
    val city: String?,
    val latitude: Double?,
    val longitude: Double?
)

data class OrderItemDetail(
    val dish_name: String,
    val quantity: Int,
    val price: Double
)

data class WalletResponse(
    val balance: Double,
    val transactions: List<TransactionResponse>?
)

data class TransactionResponse(
    val id: Int,
    val amount: Double,
    val type: String,
    val description: String,
    val timestamp: String
)

data class Section(
    val title: String,
    val type: SectionType,
    val items: List<Any>
)

data class CartItem(
    val dish: Dish,
    val quantity: Int
)

enum class SectionType {
    CHEFS,
    MEALS_HORIZONTAL,
    MEALS_GRID
}

data class ChefOnboard(
    val full_name: String,
    val email: String,
    val phone: String,
    val password: String,
    val confirm_password: String,
    @SerializedName("kitchen_name") val kitchenName: String,
    @SerializedName("food_category") val foodCategory: String,
    @SerializedName("cuisine_type") val cuisineType: String,
    val experience: String,
    @SerializedName("daily_meals") val dailyMeals: String,
    val address: String,
    val latitude: Double,
    val longitude: Double,
    @SerializedName("image_url") val imageUrl: String? = null
)

data class ChefLoginRequest(
    val email: String,
    val password: String
)

data class ChefLoginResponse(
    val message: String?,
    @SerializedName("chef_id") val chefId: Int?,
    val full_name: String?,
    val email: String?,
    val phone: String?,
    val address: String?,
    @SerializedName("image_url") val imageUrl: String? = null,
    @SerializedName("access_token") val accessToken: String?,
    @SerializedName("token_type") val tokenType: String?
)

data class ImageResponse(
    @SerializedName("image_url") val imageUrl: String
)

data class ChefDashboardStats(
    @SerializedName("today_orders") val todayOrders: Int,
    @SerializedName("today_earnings") val todayEarnings: Double,
    @SerializedName("total_earnings") val totalEarnings: Double,
    @SerializedName("active_dishes") val activeDishes: Int,
    val rating: Double,
    @SerializedName("review_count") val reviewCount: Int,
    @SerializedName("is_online") val isOnline: Boolean = false
)

data class OrderStatusUpdate(
    val status: String
)

data class ForgotPasswordRequest(
    val email: String
)

data class VerifyOTPRequest(
    val email: String,
    val otp: String
)

data class ResetPasswordRequest(
    val email: String,
    val otp: String,
    @SerializedName("new_password") val newPassword: String
)

data class GenericResponse(
    val message: String,
    val otp: String? = null // Optional fallback for testing
)

data class UpdateCustomerProfileRequest(
    @SerializedName("user_id") val userId: Int,
    @SerializedName("full_name") val fullName: String? = null,
    val phone: String? = null,
    val email: String? = null,
    @SerializedName("image_url") val imageUrl: String? = null
)

data class UpdateChefProfileRequest(
    @SerializedName("chef_id") val chefId: Int,
    @SerializedName("full_name") val fullName: String? = null,
    val phone: String? = null,
    val email: String? = null,
    @SerializedName("kitchen_name") val kitchenName: String? = null,
    val address: String? = null,
    val bio: String? = null,
    @SerializedName("image_url") val imageUrl: String? = null,
    @SerializedName("is_online") val isOnline: Boolean? = null
)

data class UpdateProfileResponse(
    val message: String,
    @SerializedName("full_name") val fullName: String? = null,
    val email: String? = null,
    val phone: String? = null,
    @SerializedName("kitchen_name") val kitchenName: String? = null,
    @SerializedName("image_url") val imageUrl: String? = null
)
