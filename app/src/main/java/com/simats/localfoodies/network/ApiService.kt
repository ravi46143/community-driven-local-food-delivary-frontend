package com.simats.localfoodies.network

import com.simats.localfoodies.models.*
import retrofit2.Call
import retrofit2.http.*

interface ApiService {
    @POST("customer_register")
    fun registerCustomer(@Body request: CustomerRegister): Call<CustomerResponse>

    @POST("customer_login")
    fun loginCustomer(@Body request: LoginRequest): Call<LoginResponse>

    // Chef Endpoints
    @GET("chefs")
    fun getChefs(): Call<List<Chef>>

    @GET("chefs/{id}")
    fun getChefDetails(@Path("id") id: Int): Call<Chef>

    // Dish Endpoints
    @GET("dishes/category/{category}")
    fun getDishesByCategory(@Path("category") category: String): Call<List<Dish>>

    @GET("dishes")
    fun getDishes(): Call<List<Dish>>

    @POST("dishes")
    fun addDish(@Body dish: Dish): Call<Dish>

    @GET("dishes/chef/{chef_id}")
    fun getDishesByChef(@Path("chef_id") chefId: Int): Call<List<Dish>>

    @GET("chefs/nearby")
    fun getNearbyChefs(
        @Query("lat") lat: Double,
        @Query("lon") lon: Double,
        @Query("radius") radius: Double = 10.0
    ): Call<List<Chef>>

    @POST("chefs/onboard")
    fun onboardChef(@Body data: ChefOnboard): Call<Chef>
    
    @POST("chefs/login")
    fun chefLogin(@Body data: ChefLoginRequest): Call<ChefLoginResponse>

    @GET("chefs/dashboard/{chef_id}")
    fun getChefStats(@Path("chef_id") chefId: Int): Call<ChefDashboardStats>

    @GET("dishes/{dish_id}/reviews")
    fun getDishReviews(@Path("dish_id") dishId: Int): Call<List<Review>>

    @POST("dishes/reviews")
    fun addReview(@Body review: ReviewCreate): Call<Review>

    @GET("chefs/{chef_id}/reviews")
    fun getChefReviews(@Path("chef_id") chefId: Int): Call<List<Review>>

    // Order Endpoints
    @POST("orders")
    fun createOrder(@Body request: OrderCreate, @Query("current_user_id") userId: Int): Call<OrderResponse>

    @GET("orders/history")
    fun getOrderHistory(@Query("user_id") userId: Int): Call<List<OrderResponse>>

    @GET("orders/chef/{chef_id}")
    fun getChefOrders(@Path("chef_id") chefId: Int): Call<List<OrderResponse>>

    @GET("orders/{order_id}")
    fun getOrderDetails(@Path("order_id") orderId: Int): Call<OrderDetailResponse>

    @PATCH("orders/{order_id}/status")
    fun updateOrderStatus(@Path("order_id") orderId: Int, @Body status: OrderStatusUpdate): Call<OrderResponse>

    @POST("orders/{order_id}/rate")
    fun rateOrder(@Path("order_id") orderId: Int, @Body request: OrderRatingRequest): Call<OrderResponse>

    // Wallet Endpoints
    @GET("wallet/balance")
    fun getWalletBalance(@Query("user_id") userId: Int): Call<WalletResponse>

    // Address Endpoints
    @GET("addresses/{user_id}")
    fun getAddresses(@Path("user_id") userId: Int): Call<List<AddressResponse>>

    @POST("addresses")
    fun addAddress(@Body address: AddressRequest): Call<AddressResponse>

    @Multipart
    @POST("upload")
    fun uploadImage(@Part image: okhttp3.MultipartBody.Part): Call<ImageResponse>

    @POST("forgot_password")
    fun forgotPassword(@Query("email") email: String): Call<GenericResponse>

    @POST("verify_otp")
    fun verifyOtp(
        @Query("email") email: String,
        @Query("otp") otp: String
    ): Call<GenericResponse>

    @POST("reset_password")
    fun resetPassword(
        @Query("email") email: String,
        @Query("new_password") newPassword: String
    ): Call<GenericResponse>

    // Profile Update Endpoints
    @PUT("update-profile/customer")
    fun updateCustomerProfile(@Body request: UpdateCustomerProfileRequest): Call<UpdateProfileResponse>

    @PUT("update-profile/chef")
    fun updateChefProfile(@Body request: UpdateChefProfileRequest): Call<UpdateProfileResponse>

    @PUT("update_status")
    fun updateChefStatus(
        @Query("chef_id") chefId: Int,
        @Query("online") online: Boolean
    ): Call<GenericResponse>
    @PATCH("dishes/{dish_id}/availability")
    fun updateDishAvailability(
        @Path("dish_id") dishId: Int,
        @Query("is_available") isAvailable: Boolean
    ): Call<GenericResponse>
}
