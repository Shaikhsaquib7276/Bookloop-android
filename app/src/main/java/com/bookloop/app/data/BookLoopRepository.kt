package com.bookloop.app.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.HttpException

class BookLoopRepository(context: Context) {
    private val api = ApiClient.create(context)
    private val sessions = SessionStore(context)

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
        runCatching {
            sessions.refreshToken()?.let { api.logout(LogoutRequest(it)) }
            sessions.clear()
        }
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
