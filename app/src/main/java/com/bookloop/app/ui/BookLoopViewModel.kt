package com.bookloop.app.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.bookloop.app.data.AcademicDataDto
import com.bookloop.app.data.BookDto
import com.bookloop.app.data.NotificationsDataDto
import com.bookloop.app.data.ExchangeBrowseDto
import com.bookloop.app.data.ExchangeDto
import com.bookloop.app.data.OrderDto
import com.bookloop.app.data.ReservationsDataDto
import com.bookloop.app.data.ProfileUpdateRequest
import com.bookloop.app.data.BookLoopRepository
import com.bookloop.app.data.UserDto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class BookLoopUiState(
    val books: List<BookDto> = emptyList(),
    val myListings: List<BookDto> = emptyList(),
    val wishlist: List<BookDto> = emptyList(),
    val academic: AcademicDataDto? = null,
    val nearbyBooks: List<BookDto> = emptyList(),
    val reservations: ReservationsDataDto = ReservationsDataDto(),
    val notifications: NotificationsDataDto = NotificationsDataDto(),
    val exchangeBrowse: ExchangeBrowseDto = ExchangeBrowseDto(),
    val exchanges: List<ExchangeDto> = emptyList(),
    val orders: List<OrderDto> = emptyList(),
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
                    loadReservations()
                    loadNotifications()
                    loadOrders()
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

    fun onRegistered(user: UserDto) {
        _state.value = _state.value.copy(user = user, authenticated = true, loading = false, message = "Welcome, " + user.username)
        loadWishlist()
        if (user.accountType == "student") loadAcademic()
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







    fun loadMyListings() {
        viewModelScope.launch {
            repository.myListings().onSuccess { _state.value = _state.value.copy(myListings = it) }
                .onFailure { _state.value = _state.value.copy(message = it.message ?: "Unable to load listings") }
        }
    }

    fun deleteListing(id: String) {
        viewModelScope.launch {
            repository.deleteBook(id).onSuccess {
                _state.value = _state.value.copy(myListings = _state.value.myListings.filterNot { it.id == id }, message = "Listing deleted")
            }.onFailure { _state.value = _state.value.copy(message = it.message ?: "Unable to delete listing") }
        }
    }

    fun loadOrders() {
        viewModelScope.launch {
            repository.orders().onSuccess { _state.value = _state.value.copy(orders = it) }
                .onFailure { _state.value = _state.value.copy(message = it.message ?: "Unable to load orders") }
        }
    }

    fun loadExchanges() {
        viewModelScope.launch {
            repository.exchangeBrowse().onSuccess { _state.value = _state.value.copy(exchangeBrowse = it) }
                .onFailure { _state.value = _state.value.copy(message = it.message ?: "Unable to load exchange listings") }
            repository.exchanges().onSuccess { _state.value = _state.value.copy(exchanges = it) }
        }
    }

    fun createExchange(requestedBookId: String, offeredBookId: String) {
        viewModelScope.launch {
            repository.createExchange(requestedBookId, offeredBookId)
                .onSuccess { _state.value = _state.value.copy(message = "Exchange offer sent"); loadExchanges() }
                .onFailure { _state.value = _state.value.copy(message = it.message ?: "Unable to send offer") }
        }
    }

    fun respondExchange(id: String, accept: Boolean) {
        viewModelScope.launch {
            repository.respondExchange(id, accept)
                .onSuccess { _state.value = _state.value.copy(message = if (accept) "Offer accepted" else "Offer rejected"); loadExchanges() }
                .onFailure { _state.value = _state.value.copy(message = it.message ?: "Unable to respond") }
        }
    }

    fun confirmExchange(id: String) {
        viewModelScope.launch {
            repository.confirmExchange(id).onSuccess { _state.value = _state.value.copy(message = "Exchange confirmation saved"); loadExchanges() }
                .onFailure { _state.value = _state.value.copy(message = it.message ?: "Unable to confirm exchange") }
        }
    }

    fun loadReservations() {
        viewModelScope.launch {
            repository.reservations().onSuccess { _state.value = _state.value.copy(reservations = it) }
                .onFailure { _state.value = _state.value.copy(message = it.message ?: "Unable to load reservations") }
        }
    }

    fun requestReservation(book: BookDto) {
        viewModelScope.launch {
            repository.createReservation(book.id)
                .onSuccess { _state.value = _state.value.copy(message = "Reservation request sent"); loadReservations() }
                .onFailure { _state.value = _state.value.copy(message = it.message ?: "Unable to request book") }
        }
    }

    fun respondToReservation(id: String, accept: Boolean) {
        viewModelScope.launch {
            repository.respondReservation(id, accept)
                .onSuccess { _state.value = _state.value.copy(message = if (accept) "Reservation accepted" else "Reservation rejected"); loadReservations() }
                .onFailure { _state.value = _state.value.copy(message = it.message ?: "Unable to update reservation") }
        }
    }

    fun loadNotifications() {
        viewModelScope.launch {
            repository.notifications().onSuccess { _state.value = _state.value.copy(notifications = it) }
                .onFailure { _state.value = _state.value.copy(message = it.message ?: "Unable to load notifications") }
        }
    }

    fun markNotificationRead(id: String) {
        viewModelScope.launch {
            repository.markNotificationRead(id).onSuccess { loadNotifications() }
                .onFailure { _state.value = _state.value.copy(message = it.message ?: "Unable to mark notification") }
        }
    }

    fun updateProfile(request: ProfileUpdateRequest) {
        viewModelScope.launch {
            repository.updateProfile(request).onSuccess {
                _state.value = _state.value.copy(user = it, message = "Profile updated")
            }.onFailure { _state.value = _state.value.copy(message = it.message ?: "Unable to update profile") }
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
        latitude: String, longitude: String, imageUri: Uri?, stock: Int
    ) {
        viewModelScope.launch {
            _state.value = _state.value.copy(loading = true, message = null)
            repository.createBook(title, author, description, price, condition, category, addressLine, latitude, longitude, imageUri, stock)
                .onSuccess { book ->
                    _state.value = _state.value.copy(books = listOf(book) + _state.value.books, loading = false, message = "Your book listing is live")
                }
                .onFailure { error ->
                    _state.value = _state.value.copy(loading = false, message = error.message ?: "Unable to publish book")
                }
        }
    }

    fun updateListing(id: String, title: String, author: String, description: String, price: String,
        condition: String, category: String, addressLine: String, latitude: String, longitude: String, imageUri: Uri?, stock: Int) {
        viewModelScope.launch {
            _state.value = _state.value.copy(loading = true, message = null)
            repository.updateBook(id, title, author, description, price, condition, category, addressLine, latitude, longitude, imageUri, stock)
                .onSuccess { book ->
                    _state.value = _state.value.copy(loading = false, message = "Listing updated", books = _state.value.books.map { if (it.id == id) book else it }, myListings = _state.value.myListings.map { if (it.id == id) book else it })
                }.onFailure { _state.value = _state.value.copy(loading = false, message = it.message ?: "Unable to update listing") }
        }
    }

    fun cancelExchange(id: String) {
        viewModelScope.launch {
            repository.cancelExchange(id).onSuccess { _state.value = _state.value.copy(message = "Exchange cancelled"); loadExchanges() }
                .onFailure { _state.value = _state.value.copy(message = it.message ?: "Unable to cancel exchange") }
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
