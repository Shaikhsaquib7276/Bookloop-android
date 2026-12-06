package com.bookloop.app.data

import android.content.Context
import android.net.Uri
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.HttpException

class BookLoopRepository(private val context: Context) {
    private val api = ApiClient.create(context)
    private val sessions = SessionStore(context)

    private fun imagePart(uri: Uri): MultipartBody.Part {
        val mime = context.contentResolver.getType(uri) ?: error("Unknown image format")
        require(mime in setOf("image/jpeg", "image/png", "image/webp")) { "Choose a JPG, PNG or WebP image" }
        val max = 5 * 1024 * 1024
        val bytes = context.contentResolver.openInputStream(uri)?.use { input ->
            val output = java.io.ByteArrayOutputStream()
            val buffer = ByteArray(8192)
            while (true) {
                val n = input.read(buffer)
                if (n < 0) break
                require(output.size() + n <= max) { "Image must be 5 MB or smaller" }
                output.write(buffer, 0, n)
            }
            output.toByteArray()
        } ?: error("Unable to read selected photo")
        val extension = when(mime) { "image/png" -> "png"; "image/webp" -> "webp"; else -> "jpg" }
        return MultipartBody.Part.createFormData("image", "book-photo." + extension, bytes.toRequestBody(mime.toMediaType()))
    }

    suspend fun getBooks(query: String = "", category: String = "All"): Result<List<BookDto>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val response = api.books(
                    query = query.takeIf { it.isNotBlank() },
                    category = category.takeIf { it != "All" }
                )
                if (!response.success) error(response.message ?: "Unable to load books")
                response.data?.books ?: emptyList()
            }
        }

    suspend fun login(username: String, password: String): Result<UserDto> =
        withContext(Dispatchers.IO) {
            runCatching {
                val response = api.login(LoginRequest(username.trim(), password))
                if (!response.success) error(response.message ?: "Login failed")
                val payload = response.data ?: error("Missing login data")
                sessions.save(payload)
                payload.user
            }
        }

    private suspend fun refreshSession(): Boolean {
        val refresh = sessions.refreshToken() ?: return false
        return try {
            val response = api.refresh(RefreshRequest(refresh))
            val payload = response.data
            if (!response.success || payload == null) {
                sessions.clear()
                false
            } else {
                sessions.save(payload)
                true
            }
        } catch (_: Exception) {
            sessions.clear()
            false
        }
    }

    suspend fun logout() = withContext(Dispatchers.IO) {
        try { sessions.refreshToken()?.let { api.logout(LogoutRequest(it)) } }
        catch (e: kotlinx.coroutines.CancellationException) { throw e }
        catch (_: Exception) { }
        finally { sessions.clear() }
    }

    suspend fun currentUser(): Result<UserDto?> = withContext(Dispatchers.IO) {
        runCatching {
            if (sessions.accessToken() == null) return@runCatching null
            try {
                val response = api.me()
                if (!response.success) error(response.message ?: "Session expired")
                response.data?.user
            } catch (error: HttpException) {
                if (error.code() != 401 || !refreshSession()) throw error
                val response = api.me()
                if (!response.success) error(response.message ?: "Session expired")
                response.data?.user
            }
        }
    }


    suspend fun myListings(): Result<List<BookDto>> = withContext(Dispatchers.IO) {
        runCatching {
            val response = api.myListings()
            if (!response.success) error(response.message ?: "Unable to load your listings")
            response.data?.books ?: emptyList()
        }
    }

    suspend fun updateBook(
        id: String, title: String, author: String, description: String, price: String,
        condition: String, category: String, addressLine: String,
        latitude: String, longitude: String, imageUri: Uri?, stock: Int = 1
    ): Result<BookDto> = withContext(Dispatchers.IO) {
        runCatching {
            val mediaType = "text/plain".toMediaType()
            val values = mapOf("title" to title, "author" to author, "description" to description,
                "price" to price, "condition" to condition, "category" to category,
                "addressLine" to addressLine, "latitude" to latitude, "longitude" to longitude, "stock" to stock.toString())
            val fields = values.mapValues { (_, value) -> value.toRequestBody(mediaType) }
            val imagePart = imageUri?.let { uri ->
                imagePart(uri)
            }
            val response = api.updateBook(id, fields, imagePart)
            if (!response.success) error(response.message ?: "Unable to update listing")
            response.data?.book ?: error("Updated listing response was empty")
        }
    }

    suspend fun deleteBook(id: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val response = api.deleteBook(id)
            if (!response.success) error(response.message ?: "Unable to delete listing")
        }
    }

    suspend fun wishlist(): Result<List<BookDto>> = withContext(Dispatchers.IO) {
        runCatching {
            val response = api.wishlist()
            if (!response.success) error(response.message ?: "Unable to load wishlist")
            response.data?.books ?: emptyList()
        }
    }

    suspend fun setWishlist(bookId: String, saved: Boolean): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val response = if (saved) api.addWishlist(bookId) else api.removeWishlist(bookId)
            if (!response.success) error(response.message ?: "Unable to update wishlist")
        }
    }


    suspend fun createBook(
        title: String, author: String, description: String, price: String,
        condition: String, category: String, addressLine: String,
        latitude: String, longitude: String, imageUri: Uri?, stock: Int = 1
    ): Result<BookDto> = withContext(Dispatchers.IO) {
        runCatching {
            val plainText = "text/plain".toMediaType()
            val values = mapOf(
                "title" to title, "author" to author, "description" to description,
                "price" to price, "condition" to condition, "category" to category,
                "addressLine" to addressLine, "latitude" to latitude, "longitude" to longitude, "stock" to stock.toString()
            )
            val fields = values.mapValues { (_, value) -> value.toRequestBody(plainText) }
            val imagePart = imageUri?.let { uri ->
                imagePart(uri)
            }
            val response = api.createBook(fields, imagePart)
            if (!response.success) error(response.message ?: "Unable to publish listing")
            response.data?.book ?: error("The server did not return the new listing")
        }
    }


    suspend fun reservations(): Result<ReservationsDataDto> = withContext(Dispatchers.IO) {
        runCatching {
            val response = api.reservations()
            if (!response.success) error(response.message ?: "Unable to load reservations")
            response.data ?: ReservationsDataDto()
        }
    }

    suspend fun createReservation(bookId: String): Result<ReservationDto> = withContext(Dispatchers.IO) {
        runCatching {
            val response = api.createReservation(mapOf("bookId" to bookId))
            if (!response.success) error(response.message ?: "Unable to request this book")
            response.data?.reservation ?: error("Reservation response was empty")
        }
    }

    suspend fun respondReservation(id: String, accept: Boolean): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val response = api.respondReservation(id, mapOf("action" to if (accept) "accept" else "reject"))
            if (!response.success) error(response.message ?: "Unable to update reservation")
        }
    }


    suspend fun exchangeBrowse(): Result<ExchangeBrowseDto> = withContext(Dispatchers.IO) {
        runCatching {
            val response = api.exchangeBrowse()
            if (!response.success) error(response.message ?: "Unable to load exchange books")
            response.data ?: ExchangeBrowseDto()
        }
    }

    suspend fun exchanges(): Result<List<ExchangeDto>> = withContext(Dispatchers.IO) {
        runCatching {
            val response = api.exchanges()
            if (!response.success) error(response.message ?: "Unable to load exchanges")
            response.data?.exchanges ?: emptyList()
        }
    }

    suspend fun createExchange(requestedBookId: String, offeredBookId: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val response = api.createExchange(mapOf("requestedBookId" to requestedBookId, "offeredBookId" to offeredBookId))
            if (!response.success) error(response.message ?: "Unable to send exchange offer")
        }
    }

    suspend fun respondExchange(id: String, accept: Boolean): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val response = api.respondExchange(id, mapOf("action" to if (accept) "accept" else "reject"))
            if (!response.success) error(response.message ?: "Unable to respond to exchange")
        }
    }

    suspend fun cancelExchange(id: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val response = api.cancelExchange(id)
            if (!response.success) error(response.message ?: "Unable to cancel exchange")
        }
    }

    suspend fun confirmExchange(id: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val response = api.confirmExchange(id)
            if (!response.success) error(response.message ?: "Unable to confirm exchange")
        }
    }


    suspend fun orders(): Result<List<OrderDto>> = withContext(Dispatchers.IO) {
        runCatching {
            val response = api.orders()
            if (!response.success) error(response.message ?: "Unable to load orders")
            response.data?.orders ?: emptyList()
        }
    }

    suspend fun notifications(): Result<NotificationsDataDto> = withContext(Dispatchers.IO) {
        runCatching {
            val response = api.notifications()
            if (!response.success) error(response.message ?: "Unable to load notifications")
            response.data ?: NotificationsDataDto()
        }
    }

    suspend fun markNotificationRead(id: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val response = api.markNotificationRead(id)
            if (!response.success) error(response.message ?: "Unable to mark notification")
        }
    }

    suspend fun updateProfile(request: ProfileUpdateRequest): Result<UserDto> = withContext(Dispatchers.IO) {
        runCatching {
            val response = api.updateProfile(request)
            if (!response.success) error(response.message ?: "Unable to update profile")
            response.data?.user ?: error("Profile response was empty")
        }
    }

    suspend fun academicBooks(): Result<AcademicDataDto> = withContext(Dispatchers.IO) {
        runCatching {
            val response = api.academicBooks()
            if (!response.success) error(response.message ?: "Unable to load academic books")
            response.data ?: AcademicDataDto()
        }
    }

    suspend fun nearbyBooks(latitude: Double, longitude: Double, radius: Int = 10): Result<List<BookDto>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val response = api.nearbyBooks(latitude, longitude, radius)
                if (!response.success) error(response.message ?: "Unable to load nearby books")
                response.data?.books ?: emptyList()
            }
        }
}
