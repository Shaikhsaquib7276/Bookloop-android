package com.bookloop.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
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
                if (user != null) loadWishlist()
            }.onFailure {
                _state.value = _state.value.copy(authenticated = false)
            }
        }
    }

    fun login(username: String, password: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(loading = true, message = null)
            repository.login(username, password)
                .onSuccess { user ->
                    _state.value = _state.value.copy(user = user, authenticated = true, loading = false, message = "Welcome, ${user.username}")
                    loadWishlist()
                }
                .onFailure { _state.value = _state.value.copy(loading = false, message = it.message ?: "Login failed") }
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.logout()
            _state.value = _state.value.copy(user = null, wishlist = emptyList(), authenticated = false, message = "Signed out")
        }
    }

    fun loadWishlist() {
        viewModelScope.launch {
            repository.wishlist().onSuccess {
                _state.value = _state.value.copy(wishlist = it)
            }.onFailure {
                _state.value = _state.value.copy(message = it.message ?: "Unable to load wishlist")
            }
        }
    }

    fun toggleWishlist(book: BookDto) {
        viewModelScope.launch {
            val exists = _state.value.wishlist.any { it.id == book.id }
            repository.setWishlist(book.id, !exists)
                .onSuccess {
                    if (exists) {
                        _state.value = _state.value.copy(wishlist = _state.value.wishlist.filterNot { it.id == book.id }, message = "Removed from wishlist")
                    } else {
                        _state.value = _state.value.copy(wishlist = _state.value.wishlist + book, message = "Saved to wishlist")
                    }
                }
                .onFailure { _state.value = _state.value.copy(message = it.message ?: "Wishlist update failed") }
        }
    }

    fun clearMessage() {
        _state.value = _state.value.copy(message = null)
    }
}
