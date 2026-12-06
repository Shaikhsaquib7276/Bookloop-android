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
