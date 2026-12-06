package com.bookloop.app.data

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Multipart
import retrofit2.http.Part
import retrofit2.http.PartMap
import okhttp3.RequestBody
import okhttp3.MultipartBody
import retrofit2.http.Query

interface BookLoopApi {
    @GET("health")
    suspend fun health(): ApiEnvelope<Map<String, String>>

    @POST("auth/register")
    suspend fun register(@Body request: com.google.gson.JsonObject): ApiEnvelope<TokenPayload>

    @POST("payments/razorpay/order")
    suspend fun createRazorpayOrder(@Body request: RazorpayOrderRequest): RazorpayOrderDto

    @POST("payments/razorpay/verify")
    suspend fun verifyRazorpayPayment(@Body request: RazorpayVerifyRequest): RazorpayVerifyResult

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): ApiEnvelope<TokenPayload>

    @POST("auth/refresh")
    suspend fun refresh(@Body request: RefreshRequest): ApiEnvelope<TokenPayload>

    @POST("auth/logout")
    suspend fun logout(@Body request: LogoutRequest): ApiEnvelope<Unit>

    @GET("auth/me")
    suspend fun me(): ApiEnvelope<UserDataDto>

    @GET("books")
    suspend fun books(
        @Query("q") query: String? = null,
        @Query("category") category: String? = null,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 30
    ): ApiEnvelope<BooksPageDto>

    @GET("books/{id}")
    suspend fun book(@Path("id") id: String): ApiEnvelope<BookDataDto>

    @GET("me/listings")
    suspend fun myListings(): ApiEnvelope<BooksDataDto>

    @Multipart
    @PUT("books/{id}")
    suspend fun updateBook(
        @Path("id") id: String,
        @PartMap fields: Map<String, @JvmSuppressWildcards RequestBody>,
        @Part image: MultipartBody.Part?
    ): ApiEnvelope<BookDataDto>

    @DELETE("books/{id}")
    suspend fun deleteBook(@Path("id") id: String): ApiEnvelope<Unit>

    @GET("me/wishlist")
    suspend fun wishlist(): ApiEnvelope<WishlistDataDto>

    @PUT("me/wishlist/{bookId}")
    suspend fun addWishlist(@Path("bookId") id: String): ApiEnvelope<Unit>

    @DELETE("me/wishlist/{bookId}")
    suspend fun removeWishlist(@Path("bookId") id: String): ApiEnvelope<Unit>

    @Multipart
    @POST("books")
    suspend fun createBook(
        @PartMap fields: Map<String, @JvmSuppressWildcards RequestBody>,
        @Part image: MultipartBody.Part?
    ): ApiEnvelope<BookDataDto>

    @GET("me/reservations")
    suspend fun reservations(): ApiEnvelope<ReservationsDataDto>

    @POST("reservations")
    suspend fun createReservation(@Body body: Map<String, String>): ApiEnvelope<ReservationDataDto>

    @POST("reservations/{id}/respond")
    suspend fun respondReservation(@Path("id") id: String, @Body body: Map<String, String>): ApiEnvelope<ReservationDataDto>

    @GET("exchange")
    suspend fun exchangeBrowse(): ApiEnvelope<ExchangeBrowseDto>

    @GET("me/exchanges")
    suspend fun exchanges(): ApiEnvelope<ExchangeListDto>

    @POST("exchanges")
    suspend fun createExchange(@Body body: Map<String, String>): ApiEnvelope<ExchangeItemDto>

    @POST("exchanges/{id}/respond")
    suspend fun respondExchange(@Path("id") id: String, @Body body: Map<String, String>): ApiEnvelope<ExchangeItemDto>

    @POST("exchanges/{id}/cancel")
    suspend fun cancelExchange(@Path("id") id: String): ApiEnvelope<ExchangeItemDto>

    @POST("exchanges/{id}/confirm")
    suspend fun confirmExchange(@Path("id") id: String): ApiEnvelope<ExchangeItemDto>

    @GET("me/orders")
    suspend fun orders(): ApiEnvelope<OrdersDataDto>

    @GET("notifications")
    suspend fun notifications(): ApiEnvelope<NotificationsDataDto>

    @PUT("notifications/{id}/read")
    suspend fun markNotificationRead(@Path("id") id: String): ApiEnvelope<Unit>

    @PUT("notifications/read-all")
    suspend fun markAllNotificationsRead(): ApiEnvelope<Unit>

    @PUT("me/profile")
    suspend fun updateProfile(@Body request: ProfileUpdateRequest): ApiEnvelope<UserDataDto>

    @POST("academic/requests/{id}")
    suspend fun requestAcademic(@Path("id") id: String): ApiEnvelope<com.google.gson.JsonObject>
    @GET("me/academic-requests")
    suspend fun academicRequests(): ApiEnvelope<AcademicRequestsDto>
    @GET("me/academic-books")
    suspend fun ownedAcademicBooks(): ApiEnvelope<OwnedAcademicBooksDto>
    @POST("me/academic-books/{id}/relist")
    suspend fun relistAcademic(@Path("id") id: String): ApiEnvelope<BookDataDto>
    @GET("admin/dashboard")
    suspend fun adminDashboard(): ApiEnvelope<AdminDashboardDto>
    @GET("admin/users")
    suspend fun adminUsers(): ApiEnvelope<AdminUsersDto>
    @PUT("admin/users/{id}/toggle")
    suspend fun adminToggleUser(@Path("id") id: String): ApiEnvelope<UserDataDto>
    @GET("admin/books")
    suspend fun adminBooks(): ApiEnvelope<BooksDataDto>
    @DELETE("admin/books/{id}")
    suspend fun adminDeleteBook(@Path("id") id: String): ApiEnvelope<Unit>
    @GET("admin/orders")
    suspend fun adminOrders(): ApiEnvelope<OrdersDataDto>
    @GET("admin/academic")
    suspend fun adminAcademic(): ApiEnvelope<AdminAcademicDto>
    @PUT("admin/academic/{id}/verify")
    suspend fun adminVerifyAcademic(@Path("id") id: String): ApiEnvelope<Unit>
    @PUT("admin/academic/{id}/reject")
    suspend fun adminRejectAcademic(@Path("id") id: String): ApiEnvelope<Unit>
    @DELETE("admin/academic/{id}")
    suspend fun adminArchiveAcademic(@Path("id") id: String): ApiEnvelope<Unit>

    @GET("academic/books")
    suspend fun academicBooks(): ApiEnvelope<AcademicDataDto>

    @GET("nearby-books")
    suspend fun nearbyBooks(
        @Query("lat") latitude: Double,
        @Query("lng") longitude: Double,
        @Query("radius") radius: Int = 10,
        @Query("q") query: String? = null
    ): ApiEnvelope<BooksDataDto>
}

data class UserDataDto(val user: UserDto)
data class BookDataDto(val book: BookDto)
