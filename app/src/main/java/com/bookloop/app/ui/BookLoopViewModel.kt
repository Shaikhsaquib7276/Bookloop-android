package com.bookloop.app.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.bookloop.app.data.AcademicDataDto
import com.bookloop.app.data.BookDto
import com.bookloop.app.data.BookLoopRepository
import com.bookloop.app.data.UserDto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class BookLoopUiState(
    val books: List<BookDto> = emptyList(),
    val wishlist: List<BookDto> = emptyList(),
    val academic: AcademicDataDto? = null,
    val nearbyBooks: List<BookDto> = emptyList(),
    val user: UserDto? = null,
    val loading: Boolean = false,
    val message: String? = null,
    val authenticated: Boolean = false
)

class BookLoopViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = BookLoopRepository(application)
    private val _state = MutableStateFlow(BookLoopUiState(loading = true))
    val state: StateFlow<BookLoopUiState> = _state.asStateFlow()

    init {
        loadBooks()
        restoreSession()
    }

    fun loadBooks(query: String = "", category: String = "All") {
        viewModelScope.launch {
            _state.value = _state.value.copy(loading = true, message = null)
            repository.getBooks(query, category)
                .onSuccess { _state.value = _state.value.copy(books = it, loading = false) }
                .onFailure { _state.value = _state.value.copy(loading = false, message = it.message ?: "Unable to load books") }
        }
    }

    private fun restoreSession() {
        viewModelScope.launch {
            repository.currentUser().onSuccess { user ->
                _state.value = _state.value.copy(user = user, authenticated = user != null)
                if (user != null) {
                    loadWishlist()
                    loadAcademic()
                }
            }.onFailure { _state.value = _state.value.copy(authenticated = false) }
        }
    }

    fun login(username: String, password: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(loading = true, message = null)
            repository.login(username, password)
                .onSuccess { user ->
                    _state.value = _state.value.copy(user = user, authenticated = true, loading = false, message = "Welcome, ${user.username}")
                    loadWishlist()
                    loadAcademic()
                }
                .onFailure { _state.value = _state.value.copy(loading = false, message = it.message ?: "Login failed") }
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.logout()
            _state.value = BookLoopUiState(books = _state.value.books, message = "Signed out")
        }
    }

    fun loadWishlist() {
        viewModelScope.launch {
            repository.wishlist().onSuccess { _state.value = _state.value.copy(wishlist = it) }
                .onFailure { _state.value = _state.value.copy(message = it.message ?: "Unable to load wishlist") }
        }
    }



    fun loadNearby(latitude: Double, longitude: Double, radius: Int) {
        viewModelScope.launch {
            _state.value = _state.value.copy(loading = true, message = null)
            repository.nearbyBooks(latitude, longitude, radius)
                .onSuccess { _state.value = _state.value.copy(nearbyBooks = it, loading = false, message = null) }
                .onFailure { _state.value = _state.value.copy(loading = false, message = it.message ?: "Unable to load nearby books") }
        }
    }

    fun createBook(
        title: String, author: String, description: String, price: String,
        condition: String, category: String, addressLine: String,
        latitude: String, longitude: String, imageUri: Uri?
    ) {
        viewModelScope.launch {
            _state.value = _state.value.copy(loading = true, message = null)
            repository.createBook(title, author, description, price, condition, category, addressLine, latitude, longitude, imageUri)
                .onSuccess { book ->
                    _state.value = _state.value.copy(books = listOf(book) + _state.value.books, loading = false, message = "Your book listing is live")
                }
                .onFailure { error ->
                    _state.value = _state.value.copy(loading = false, message = error.message ?: "Unable to publish book")
                }
        }
    }

    fun loadAcademic() {
        viewModelScope.launch {
            repository.academicBooks().onSuccess { _state.value = _state.value.copy(academic = it) }
                .onFailure { _state.value = _state.value.copy(message = it.message ?: "Unable to load academic books") }
        }
    }

    fun toggleWishlist(book: BookDto) {
        viewModelScope.launch {
            val exists = _state.value.wishlist.any { it.id == book.id }
            repository.setWishlist(book.id, !exists)
                .onSuccess {
                    _state.value = if (exists) {
                        _state.value.copy(wishlist = _state.value.wishlist.filterNot { it.id == book.id }, message = "Removed from wishlist")
                    } else {
                        _state.value.copy(wishlist = _state.value.wishlist + book, message = "Saved to wishlist")
                    }
                }
                .onFailure { _state.value = _state.value.copy(message = it.message ?: "Wishlist update failed") }
        }
    }
}
