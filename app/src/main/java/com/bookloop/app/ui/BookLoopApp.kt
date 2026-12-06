package com.bookloop.app.ui

import android.net.Uri
import android.app.Activity
import android.content.Intent
import com.bookloop.app.BuildConfig
import com.bookloop.app.RazorpayTestActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.launch
import com.bookloop.app.data.ApiClient
import com.bookloop.app.data.SubjectPairDto
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.bookloop.app.data.BookDto

private val Navy = Color(0xFF17212B)
private val Blue = Color(0xFF1769AA)
private val Muted = Color(0xFF718096)

@Composable
fun BookLoopApp(vm: BookLoopViewModel = viewModel()) {
    val state by vm.state.collectAsState()
    var tab by remember { mutableStateOf("Home") }
    var query by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("All") }
    var detail by remember { mutableStateOf<BookDto?>(null) }
    var editBook by remember { mutableStateOf<BookDto?>(null) }
    var cart by remember(state.user?.id) { mutableStateOf<List<BookDto>>(emptyList()) }
    val context = LocalContext.current
    var checkoutMessage by remember { mutableStateOf("") }
    val checkout = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val paidIds = result.data?.getStringArrayListExtra("bookIds").orEmpty()
            cart = cart.filterNot { it.id in paidIds }
            checkoutMessage = "Test payment verified by the server."
            vm.loadOrders()
        } else checkoutMessage = "Checkout not confirmed. Check My Orders before retrying."
    }
    BackHandler(enabled = detail != null || tab !in listOf("Home", "Explore", "Nearby", "Sell", "Academic", "Wishlist", "Profile")) {
        if (detail != null) detail = null else tab = "Profile"
    }
    Scaffold(
        bottomBar = {
            NavigationBar {
                listOf("Home", "Explore", "Nearby", "Sell", "Academic", "Wishlist", "Profile").forEach { name ->
                    val icon = when(name) {
                        "Home" -> Icons.Default.Home
                        "Explore" -> Icons.Default.Explore
                        "Academic" -> Icons.Default.School
                        "Wishlist" -> Icons.Default.Bookmark
                        "Sell" -> Icons.Default.AddCircle
                        "Nearby" -> Icons.Default.Place
                        else -> Icons.Default.Person
                    }
                    NavigationBarItem(selected = tab == name, onClick = {
                        detail = null
                        tab = name
                        if (name == "Wishlist" && state.authenticated) vm.loadWishlist()
                        if (name == "Academic" && state.authenticated) vm.loadAcademic()
                    }, icon = { Icon(icon, null) }, label = { Text(name, fontSize = 10.sp) })
                }
            }
        }
    ) { padding ->
        if (detail != null) {
            val book = detail!!
            BookDetailScreen(Modifier.padding(padding), book, state.authenticated, state.user?.id, state.wishlist.any { it.id == book.id }, cart.any { it.id == book.id }, state.message,
                onBack = { detail = null }, onSave = { if (state.authenticated) vm.toggleWishlist(book) else { detail = null; tab = "Profile" } },
                onReserve = { vm.requestReservation(book) }, onCart = { cart = if (cart.any { it.id == book.id }) cart.filterNot { it.id == book.id } else cart + book })
        } else when(tab) {
            "Home", "Explore" -> LazyColumn(
                Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text("BookLoop", color = Blue, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
                    Text("Books find new readers", color = Muted, fontSize = 12.sp)
                    TextButton(onClick = { tab = "Cart" }) { Text("Cart (" + cart.size + ")") }
                }
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = Blue), shape = RoundedCornerShape(20.dp)) {
                        Column(Modifier.padding(20.dp)) {
                            Text("Buy less. Read more.", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                            Text("Discover second-hand books from your student community.", color = Color.White)
                        }
                    }
                }
                item {
                    OutlinedTextField(query, { query = it; vm.loadBooks(it, category) }, Modifier.fillMaxWidth(), label = { Text("Search books or authors") }, singleLine = true)
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("All", "Programming", "Computer Science").forEach { value ->
                            FilterChip(selected = category == value, onClick = { category = value; vm.loadBooks(query, value) }, label = { Text(value, fontSize = 11.sp) })
                        }
                    }
                }
                item { Text("Recently listed", color = Navy, fontSize = 19.sp, fontWeight = FontWeight.Bold) }
                if (state.loading && state.books.isEmpty()) item { CircularProgressIndicator() }
                if (!state.loading && state.books.isEmpty()) item { Text(state.message ?: "No books found.", color = Muted) }
                items(state.books, key = { it.id }) { book ->
                    BookCard(book, state.wishlist.any { it.id == book.id }, onOpen = { detail = book }) { if (state.authenticated) vm.toggleWishlist(book) else tab = "Profile" }
                }
            }
            "Nearby" -> NearbyScreen(Modifier.padding(padding), state.nearbyBooks, state.loading, state.message, vm::loadNearby, { book -> if (state.authenticated) vm.toggleWishlist(book) else tab = "Profile" }, state.wishlist.map { it.id }.toSet(), { detail = it })
            "Sell" -> if (state.authenticated) {
                CreateListingScreen(Modifier.padding(padding), state.loading, state.message, state.user?.accountType == "shop", null, vm::createBook)
            } else { LoginScreen(Modifier.padding(padding), state.loading, state.message, vm::login, { tab = "Register" }) }
            "Wishlist" -> if (state.authenticated) {
                LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    item { Text("Your Wishlist", fontSize = 23.sp, fontWeight = FontWeight.Bold) }
                    if (state.wishlist.isEmpty()) item { Text("No saved books yet.", color = Muted) }
                    items(state.wishlist, key = { it.id }) { book -> BookCard(book, true, onOpen = { detail = book }) { vm.toggleWishlist(book) } }
                }
            } else { LoginScreen(Modifier.padding(padding), state.loading, state.message, vm::login, { tab = "Register" }) }
            "Admin" -> if (state.user?.role == "admin") AdminManagementScreen(Modifier.padding(padding), state.user!!.id) else Text("Administrator access required.", modifier = Modifier.padding(padding))
            "Academic Management" -> if (state.authenticated && state.user?.accountType == "student") AcademicManagementScreen(Modifier.padding(padding), { detail = it }) else Text("Student account required.", modifier = Modifier.padding(padding))
            "Cart" -> CartScreen(Modifier.padding(padding), cart, { cart = cart.filterNot { item -> item.id == it } }, { detail = it }, checkoutMessage, state.authenticated) {
                checkoutMessage = ""
                checkout.launch(Intent(context, RazorpayTestActivity::class.java).putStringArrayListExtra("bookIds", ArrayList(cart.map { it.id })))
            }
            "Register" -> RegisterScreen(Modifier.padding(padding), { user -> vm.onRegistered(user); tab = "Profile" }, { tab = "Profile" })
            "Edit Profile" -> if (state.authenticated && state.user != null) {
                EditProfileScreen(Modifier.padding(padding), state.user!!, state.message, vm::updateProfile)
            } else { LoginScreen(Modifier.padding(padding), state.loading, state.message, vm::login, { tab = "Register" }) }
            "Edit Listing" -> if (state.authenticated && editBook != null) {
                val book = editBook!!
                CreateListingScreen(Modifier.padding(padding), state.loading, state.message, state.user?.accountType == "shop", book) { title, author, description, price, condition, category, address, lat, lng, photo, stock -> vm.updateListing(book.id, title, author, description, price, condition, category, address, lat, lng, photo, stock) }
            } else Text("Choose your listing first.", modifier = Modifier.padding(padding))
            "My Listings" -> if (state.authenticated) {
                MyListingsScreen(Modifier.padding(padding), state.myListings, state.message, vm::deleteListing, { editBook = it; tab = "Edit Listing" })
            } else { LoginScreen(Modifier.padding(padding), state.loading, state.message, vm::login, { tab = "Register" }) }
            "Orders" -> if (state.authenticated) {
                OrdersScreen(Modifier.padding(padding), state.orders)
            } else { LoginScreen(Modifier.padding(padding), state.loading, state.message, vm::login, { tab = "Register" }) }
            "Exchanges" -> if (state.authenticated) {
                ExchangeScreen(Modifier.padding(padding), state.exchangeBrowse, state.exchanges, state.message, vm::createExchange, vm::respondExchange, vm::confirmExchange, state.user?.id, vm::cancelExchange)
            } else { LoginScreen(Modifier.padding(padding), state.loading, state.message, vm::login, { tab = "Register" }) }
            "Reservations" -> if (state.authenticated) {
                ReservationsScreen(Modifier.padding(padding), state.reservations, state.message, vm::respondToReservation)
            } else { LoginScreen(Modifier.padding(padding), state.loading, state.message, vm::login, { tab = "Register" }) }
            "Notifications" -> if (state.authenticated) {
                NotificationsScreen(Modifier.padding(padding), state.notifications, vm::markNotificationRead)
            } else { LoginScreen(Modifier.padding(padding), state.loading, state.message, vm::login, { tab = "Register" }) }
            "Profile" -> if (state.authenticated) {
                Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(24.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Your Profile", fontSize = 23.sp, fontWeight = FontWeight.Bold)
                    Text(state.user?.username ?: "")
                    Text(state.user?.email ?: "", color = Muted)
                    Spacer(Modifier.height(18.dp))
                    OutlinedButton(onClick = { tab = "Edit Profile" }, modifier = Modifier.fillMaxWidth()) { Text("Edit profile") }
                    OutlinedButton(onClick = { tab = "My Listings"; vm.loadMyListings() }, modifier = Modifier.fillMaxWidth()) { Text("My listings") }
                    OutlinedButton(onClick = { tab = "Orders"; vm.loadOrders() }, modifier = Modifier.fillMaxWidth()) { Text("My orders") }
                    OutlinedButton(onClick = { tab = "Reservations"; vm.loadReservations() }, modifier = Modifier.fillMaxWidth()) { Text("Reservations") }
                    OutlinedButton(onClick = { tab = "Exchanges"; vm.loadExchanges() }, modifier = Modifier.fillMaxWidth()) { Text("Book exchange") }
                    OutlinedButton(onClick = { tab = "Notifications"; vm.loadNotifications() }, modifier = Modifier.fillMaxWidth()) { Text("Notifications (" + state.notifications.unreadCount + ")") }
                    OutlinedButton(onClick = { tab = "Cart" }, modifier = Modifier.fillMaxWidth()) { Text("Cart (" + cart.size + ")") }
                    if (state.user?.accountType == "student") OutlinedButton(onClick = { tab = "Academic Management" }, modifier = Modifier.fillMaxWidth()) { Text("Academic requests and purchased books") }
                    if (state.user?.role == "admin") OutlinedButton(onClick = { tab = "Admin" }, modifier = Modifier.fillMaxWidth()) { Text("Admin dashboard") }
                    Button(onClick = vm::logout) { Text("Sign out") }
                }
            } else { LoginScreen(Modifier.padding(padding), state.loading, state.message, vm::login, { tab = "Register" }) }
            else -> if (state.authenticated) {
                AcademicResultsScreen(Modifier.padding(padding), state.academic, state.loading, { detail = it }, { tab = "Academic Management" })
            } else {
                Column(Modifier.fillMaxSize().padding(padding).padding(24.dp), verticalArrangement = Arrangement.Center) {
                    Text("Academic Book Finder", fontSize = 23.sp, fontWeight = FontWeight.Bold)
                    Text("Sign in to access your verified semester book matches.", color = Muted)
                }
            }
        }
    }
}







@Composable
private fun EditProfileScreen(
    modifier: Modifier,
    user: com.bookloop.app.data.UserDto,
    message: String?,
    onSave: (com.bookloop.app.data.ProfileUpdateRequest) -> Unit
) {
    var username by remember { mutableStateOf(user.username) }
    var email by remember { mutableStateOf(user.email) }
    val phone = user.phone
    var subjects by remember(user.id) { mutableStateOf(user.academicSubjects.joinToString("\n") { it.subject + " | " + it.subjectCode }) }
    var city by remember { mutableStateOf(user.city) }
    var college by remember { mutableStateOf(user.college) }
    var degree by remember { mutableStateOf(user.degree) }
    var course by remember { mutableStateOf(user.course) }
    var academicYear by remember { mutableStateOf(user.academicYear) }
    var year by remember { mutableStateOf(user.year?.toString() ?: "") }
    var semester by remember { mutableStateOf(user.semester?.toString() ?: "") }
    LazyColumn(modifier.fillMaxSize(), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
        item { Text("Edit Profile", fontSize = 23.sp, fontWeight = FontWeight.Bold, color = Navy) }
        item { OutlinedTextField(username, { username = it }, Modifier.fillMaxWidth(), label = { Text("Username") }, singleLine = true) }
        item { OutlinedTextField(email, { email = it }, Modifier.fillMaxWidth(), label = { Text("Email") }, singleLine = true) }
        item { OutlinedTextField(phone, {}, Modifier.fillMaxWidth(), label = { Text("Verified phone") }, readOnly = true, singleLine = true) }
        item { OutlinedTextField(city, { city = it }, Modifier.fillMaxWidth(), label = { Text("City") }, singleLine = true) }
        if (user.accountType == "student") {
            item { OutlinedTextField(college, { college = it }, Modifier.fillMaxWidth(), label = { Text("College") }, singleLine = true) }
            item { OutlinedTextField(degree, { degree = it }, Modifier.fillMaxWidth(), label = { Text("Degree") }, singleLine = true) }
            item { OutlinedTextField(course, { course = it }, Modifier.fillMaxWidth(), label = { Text("Course") }, singleLine = true) }
            item { OutlinedTextField(academicYear, { academicYear = it }, Modifier.fillMaxWidth(), label = { Text("Academic year") }, singleLine = true) }
            item { OutlinedTextField(year, { year = it }, Modifier.fillMaxWidth(), label = { Text("Year number") }, singleLine = true) }
            item { OutlinedTextField(semester, { semester = it }, Modifier.fillMaxWidth(), label = { Text("Semester") }, singleLine = true) }
            item { OutlinedTextField(subjects, { subjects = it }, Modifier.fillMaxWidth(), label = { Text("Subjects (one Subject | Code per line)") }, minLines = 3) }
        }
        item {
            Button(
                onClick = {
                    onSave(com.bookloop.app.data.ProfileUpdateRequest(
                        username, email, phone, city, college, degree, course, academicYear,
                        year.toIntOrNull(), semester.toIntOrNull(),
                        if (user.accountType == "student") subjects.lines().filter { it.isNotBlank() }.map { line -> SubjectPairDto(line.substringBefore("|").trim(), line.substringAfter("|", "").trim()) } else null
                    ))
                },
                enabled = username.length >= 3 && email.contains("@") && (user.accountType != "student" || subjects.lines().filter { it.isNotBlank() }.all { it.substringBefore("|").isNotBlank() && it.substringAfter("|", "").isNotBlank() }),
                modifier = Modifier.fillMaxWidth()
            ) { Text("Save profile") }
        }
        if (message != null) item { Text(message, color = Blue) }
        item { Text("Example: Database Management Systems | CS501", color = Muted, fontSize = 11.sp) }
    }
}

@Composable
private fun MyListingsScreen(
    modifier: Modifier,
    books: List<BookDto>,
    message: String?,
    onDelete: (String) -> Unit,
    onEdit: (BookDto) -> Unit
) {
    var pendingDelete by remember { mutableStateOf<BookDto?>(null) }
    LazyColumn(modifier.fillMaxSize(), contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text("My Listings", fontSize = 23.sp, fontWeight = FontWeight.Bold, color = Navy) }
        if (message != null) item { Text(message, color = Blue) }
        if (books.isEmpty()) item { Text("You have not listed any books yet.", color = Muted) }
        items(books, key = { it.id }) { book ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp)) {
                    BookCard(book, false) { }
                    Text("Status: ${book.status} · Stock: ${book.stock}", color = Muted, fontSize = 11.sp)
                    if (book.status == "Available") TextButton(onClick = { onEdit(book) }) { Text("Edit listing") }
                    TextButton(onClick = { pendingDelete = book }) { Text("Delete listing", color = Color(0xFFB3261E)) }
                }
            }
        }
    }
    pendingDelete?.let { book -> AlertDialog(onDismissRequest = { pendingDelete = null }, title = { Text("Delete listing?") }, text = { Text(book.title + " will be removed from the marketplace.") }, confirmButton = { TextButton(onClick = { pendingDelete = null; onDelete(book.id) }) { Text("Delete") } }, dismissButton = { TextButton(onClick = { pendingDelete = null }) { Text("Cancel") } }) }
}

@Composable
private fun OrdersScreen(modifier: Modifier, orders: List<com.bookloop.app.data.OrderDto>) {
    LazyColumn(modifier.fillMaxSize(), contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text("My Orders", fontSize = 23.sp, fontWeight = FontWeight.Bold, color = Navy) }
        if (orders.isEmpty()) item { Text("No orders found yet.", color = Muted) }
        items(orders, key = { it.id }) { order ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text("Order #${order.id.takeLast(8)}", fontWeight = FontWeight.Bold)
                    Text("₹${order.amountRupees} · ${order.status.uppercase()}", color = Blue, fontWeight = FontWeight.SemiBold)
                    order.items.forEach { Text("${it.title} · ₹${it.price}", color = Muted, fontSize = 12.sp) }
                    order.paidAt?.let { Text("Paid: $it", color = Muted, fontSize = 11.sp) }
                }
            }
        }
    }
}

@Composable
private fun ExchangeScreen(
    modifier: Modifier,
    browse: com.bookloop.app.data.ExchangeBrowseDto,
    exchanges: List<com.bookloop.app.data.ExchangeDto>,
    message: String?,
    onCreate: (String, String) -> Unit,
    onRespond: (String, Boolean) -> Unit,
    onConfirm: (String) -> Unit,
    currentUserId: String?,
    onCancel: (String) -> Unit
) {
    var requestedBook by remember { mutableStateOf<com.bookloop.app.data.BookDto?>(null) }
    var selectedOffer by remember { mutableStateOf("") }
    var showOfferPicker by remember { mutableStateOf(false) }
    LazyColumn(modifier.fillMaxSize(), contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text("Book Exchange", fontSize = 23.sp, fontWeight = FontWeight.Bold, color = Navy); Text("Swap books with another student.", color = Muted, fontSize = 12.sp) }
        if (message != null) item { Text(message, color = Blue) }
        item { Text("Your available books", fontWeight = FontWeight.Bold) }
        if (browse.myBooks.isEmpty()) item { Text("List a student-owned book first to offer an exchange.", color = Muted) }
        items(browse.myBooks, key = { "mine-${it.id}" }) { book ->
            Card(Modifier.fillMaxWidth()) {
                Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(Modifier.weight(1f)) { Text(book.title, fontWeight = FontWeight.Bold); Text("₹${book.price.toInt()}", color = Muted, fontSize = 12.sp) }
                    TextButton(onClick = { selectedOffer = book.id; showOfferPicker = true }) { Text(if (selectedOffer == book.id) "Selected" else "Offer this") }
                }
            }
        }
        item { Text("Books offered by other students", fontWeight = FontWeight.Bold) }
        if (browse.books.isEmpty()) item { Text("No exchange listings available right now.", color = Muted) }
        items(browse.books, key = { "other-${it.id}" }) { book ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp)) {
                    Text(book.title, fontWeight = FontWeight.Bold)
                    Text("by ${book.author} · ${book.seller?.username ?: "Student"}", color = Muted, fontSize = 12.sp)
                    Button(onClick = { requestedBook = book; showOfferPicker = true }, enabled = browse.myBooks.isNotEmpty()) { Text("Request exchange") }
                }
            }
        }
        item { Text("Your exchange offers", fontWeight = FontWeight.Bold) }
        if (exchanges.isEmpty()) item { Text("No exchange offers yet.", color = Muted) }
        items(exchanges, key = { "exchange-${it.id}" }) { exchange ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text("${exchange.offeredBook?.title ?: "Offered book"} ↔ ${exchange.requestedBook?.title ?: "Requested book"}", fontWeight = FontWeight.Bold)
                    Text("Status: ${exchange.status}", color = Muted, fontSize = 12.sp)
                    if (exchange.status == "Pending" && exchange.recipient?.id == currentUserId && currentUserId != null) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = { onRespond(exchange.id, true) }) { Text("Accept") }
                            OutlinedButton(onClick = { onRespond(exchange.id, false) }) { Text("Reject") }
                        }
                    } else if (exchange.status == "Pending") {
                        Text("Waiting for the other student", color = Muted, fontSize = 11.sp)
                        if (exchange.proposer?.id == currentUserId && currentUserId != null) TextButton(onClick = { onCancel(exchange.id) }) { Text("Cancel offer") }
                    }
                    if (exchange.status == "Accepted") {
                        Text("Confirm after you have physically exchanged both books.", color = Muted, fontSize = 11.sp)
                        Button(onClick = { onConfirm(exchange.id) }) { Text("Confirm received") }
                    }
                }
            }
        }
    }
    if (showOfferPicker) {
        AlertDialog(
            onDismissRequest = { showOfferPicker = false },
            title = { Text("Choose your book to offer") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    browse.myBooks.forEach { own ->
                        TextButton(onClick = {
                            selectedOffer = own.id
                            requestedBook?.let { onCreate(it.id, own.id) }
                            requestedBook = null
                            showOfferPicker = false
                        }) { Text(own.title) }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showOfferPicker = false }) { Text("Close") } }
        )
    }
}

@Composable
private fun ReservationsScreen(
    modifier: Modifier,
    data: com.bookloop.app.data.ReservationsDataDto,
    message: String?,
    onRespond: (String, Boolean) -> Unit
) {
    LazyColumn(modifier.fillMaxSize(), contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text("My Reservations", fontSize = 23.sp, fontWeight = FontWeight.Bold, color = Navy) }
        if (message != null) item { Text(message, color = Blue) }
        item { Text("Requests you sent", fontWeight = FontWeight.Bold) }
        if (data.sent.isEmpty()) item { Text("You have not requested any books yet.", color = Muted) }
        items(data.sent, key = { "sent-${it.id}" }) { reservation ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp)) {
                    Text(reservation.book?.title ?: "Book", fontWeight = FontWeight.Bold)
                    Text("Status: ${reservation.status}", color = Muted, fontSize = 12.sp)
                }
            }
        }
        item { Text("Requests received", fontWeight = FontWeight.Bold) }
        if (data.received.isEmpty()) item { Text("No requests received.", color = Muted) }
        items(data.received, key = { "received-${it.id}" }) { reservation ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(reservation.book?.title ?: "Book", fontWeight = FontWeight.Bold)
                    Text("From: ${reservation.buyer?.username ?: "BookLoop user"} · ${reservation.status}", color = Muted, fontSize = 12.sp)
                    if (reservation.status == "Pending") {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = { onRespond(reservation.id, true) }) { Text("Accept") }
                            OutlinedButton(onClick = { onRespond(reservation.id, false) }) { Text("Reject") }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NotificationsScreen(
    modifier: Modifier,
    data: com.bookloop.app.data.NotificationsDataDto,
    onRead: (String) -> Unit
) {
    LazyColumn(modifier.fillMaxSize(), contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Text("Notifications", fontSize = 23.sp, fontWeight = FontWeight.Bold, color = Navy)
            Text("${data.unreadCount} unread", color = Muted, fontSize = 12.sp)
        }
        if (data.notifications.isEmpty()) item { Text("You are all caught up.", color = Muted) }
        items(data.notifications, key = { it.id }) { notification ->
            Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = if (notification.readAt == null) Color(0xFFEAF3FC) else Color.White)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(notification.title, color = Navy, fontWeight = FontWeight.Bold)
                    Text(notification.message, color = Muted, fontSize = 12.sp)
                    if (notification.readAt == null) TextButton(onClick = { onRead(notification.id) }) { Text("Mark as read") }
                }
            }
        }
    }
}

@Composable
private fun AcademicResultsScreen(modifier: Modifier, academic: com.bookloop.app.data.AcademicDataDto?, loading: Boolean, onOpen: (BookDto) -> Unit, onManage: () -> Unit) {
    val context = LocalContext.current
    val api = remember(context) { ApiClient.create(context.applicationContext) }
    val scope = rememberCoroutineScope()
    var requesting by remember { mutableStateOf(false) }
    var requestMessage by remember { mutableStateOf("") }
    LazyColumn(modifier.fillMaxSize(), contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text("Academic Book Finder", fontSize = 23.sp, fontWeight = FontWeight.Bold, color = Navy); OutlinedButton(onClick = onManage) { Text("My requests and books") }; if (requestMessage.isNotBlank()) Text(requestMessage) }
        if (academic == null && loading) item { CircularProgressIndicator() }
        else if (academic == null) item { Text("Unable to load academic matches. Reopen this tab to retry.", color = Muted) }
        else if (!academic.profileComplete) item { Text(academic.message ?: "Complete your academic profile on BookLoop to see matches.", color = Muted) }
        else {
            academic.summary?.let { summary ->
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFEAF3FC))) {
                        Column(Modifier.padding(16.dp)) {
                            Text("${summary.available} / ${summary.required} books available", color = Blue, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                            Text("${summary.unavailable} subjects still need a book listing", color = Muted, fontSize = 12.sp)
                        }
                    }
                }
            }
            items(academic.subjects, key = { it.id }) { subject ->
                Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(subject.subject, color = Navy, fontWeight = FontWeight.Bold)
                        Text("${subject.subjectCode} · ${subject.title}", color = Muted, fontSize = 12.sp)
                        Text(if (subject.available) "Available" else "Not listed yet", color = if (subject.available) Color(0xFF26734D) else Muted, fontSize = 12.sp)
                        subject.listings.forEach { book -> TextButton(onClick = { onOpen(book) }) { Text("${book.title} · ₹${book.price}") } }
                        if (!subject.available) OutlinedButton(enabled = !requesting, onClick = {
                            scope.launch {
                                requesting = true
                                try { val result = api.requestAcademic(subject.id); check(result.success) { result.message ?: "Request failed" }; requestMessage = "Book request submitted." }
                                catch (e: kotlinx.coroutines.CancellationException) { throw e }
                                catch (e: Exception) { requestMessage = e.message ?: "Unable to request book" }
                                finally { requesting = false }
                            }
                        }) { Text("Request this book") }
                    }
                }
            }
        }
    }
}

@Composable
private fun NearbyScreen(
    modifier: Modifier, books: List<BookDto>, loading: Boolean, message: String?,
    onSearch: (Double, Double, Int) -> Unit, onWishlist: (BookDto) -> Unit, savedIds: Set<String>, onOpen: (BookDto) -> Unit
) {
    var latitude by remember { mutableStateOf("") }
    var longitude by remember { mutableStateOf("") }
    var radius by remember { mutableStateOf(10) }
    LazyColumn(modifier.fillMaxSize(), contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text("Nearby Book Radar", fontSize = 23.sp, fontWeight = FontWeight.Bold, color = Navy); Text("Find books around a pickup location.", color = Muted, fontSize = 12.sp) }
        item { DeviceLocationButton { lat, lng -> latitude = lat.toString(); longitude = lng.toString() } }
        item { OutlinedTextField(latitude, { latitude = it }, Modifier.fillMaxWidth(), label = { Text("Latitude") }, singleLine = true) }
        item { OutlinedTextField(longitude, { longitude = it }, Modifier.fillMaxWidth(), label = { Text("Longitude") }, singleLine = true) }
        item {
            Text("Search radius", fontWeight = FontWeight.SemiBold)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(1, 5, 10, 20, 50).forEach { value -> FilterChip(selected = radius == value, onClick = { radius = value }, label = { Text("${value} km") }) }
            }
        }
        item {
            val lat = latitude.toDoubleOrNull()
            val lng = longitude.toDoubleOrNull()
            Button(onClick = { onSearch(lat!!, lng!!, radius) }, enabled = !loading && lat != null && lat in -90.0..90.0 && lng != null && lng in -180.0..180.0, modifier = Modifier.fillMaxWidth()) {
                Text(if (loading) "Searching..." else "Find nearby books")
            }
        }
        if (message != null) item { Text(message, color = Blue) }
        if (books.isEmpty() && !loading) item { Text("Enter a pickup point and search to see nearby listings.", color = Muted) }
        items(books, key = { it.id }) { book ->
            Column {
                BookCard(book, savedIds.contains(book.id), onOpen = { onOpen(book) }) { onWishlist(book) }
                book.distanceKm?.let { Text(String.format(java.util.Locale.ROOT, "%.1f km away", it)) }
                if (book.addressLine.isNotBlank()) Text("Pickup: ${book.addressLine}", color = Muted, fontSize = 11.sp, modifier = Modifier.padding(start = 8.dp, top = 4.dp))
            }
        }
    }
}

@Composable
private fun CreateListingScreen(
    modifier: Modifier, loading: Boolean, message: String?,
    shop: Boolean, initial: BookDto?,
    onPublish: (String, String, String, String, String, String, String, String, String, Uri?, Int) -> Unit
) {
    var title by remember(initial?.id) { mutableStateOf(initial?.title ?: "") }
    var author by remember(initial?.id) { mutableStateOf(initial?.author ?: "") }
    var description by remember(initial?.id) { mutableStateOf(initial?.description ?: "") }
    var price by remember(initial?.id) { mutableStateOf(initial?.price?.toString() ?: "") }
    var stock by remember(initial?.id) { mutableStateOf(initial?.stock?.toString() ?: "1") }
    var condition by remember(initial?.id) { mutableStateOf(initial?.condition ?: "Good") }
    var category by remember(initial?.id) { mutableStateOf(initial?.category ?: "Other") }
    var address by remember(initial?.id) { mutableStateOf(initial?.addressLine ?: "") }
    var latitude by remember(initial?.id) { mutableStateOf(initial?.location?.latitude?.toString() ?: "") }
    var longitude by remember(initial?.id) { mutableStateOf(initial?.location?.longitude?.toString() ?: "") }
    var photo by remember { mutableStateOf<Uri?>(null) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { photo = it }
    LazyColumn(modifier.fillMaxSize(), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { Text(if (initial == null) "Sell a Book" else "Edit Listing", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Navy); Text("Add accurate details so another reader can find your book.", color = Muted, fontSize = 12.sp) }
        item { OutlinedTextField(title, { title = it }, Modifier.fillMaxWidth(), label = { Text("Book title") }, singleLine = true) }
        item { OutlinedTextField(author, { author = it }, Modifier.fillMaxWidth(), label = { Text("Author") }, singleLine = true) }
        item { OutlinedTextField(description, { description = it }, Modifier.fillMaxWidth(), label = { Text("Description") }, minLines = 3) }
        item { OutlinedTextField(price, { price = it }, Modifier.fillMaxWidth(), label = { Text("Price (₹)") }, singleLine = true) }
        if (shop) item { OutlinedTextField(stock, { stock = it }, Modifier.fillMaxWidth(), label = { Text("Available stock") }, singleLine = true) }
        item {
            Text("Condition", fontWeight = FontWeight.SemiBold)
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                listOf("New", "Like New", "Good", "Fair", "Poor").forEach { value -> FilterChip(selected = condition == value, onClick = { condition = value }, label = { Text(value, fontSize = 10.sp) }) }
            }
        }
        item { OutlinedTextField(category, { category = it }, Modifier.fillMaxWidth(), label = { Text("Category") }, singleLine = true) }
        item { OutlinedButton(onClick = { picker.launch("image/*") }, modifier = Modifier.fillMaxWidth()) { Text(if (photo == null) "Choose book photo" else "Photo selected ✓") } }
        item { OutlinedTextField(address, { address = it }, Modifier.fillMaxWidth(), label = { Text("Pickup address") }, minLines = 2) }
        item { DeviceLocationButton { lat, lng -> latitude = lat.toString(); longitude = lng.toString() } }
        item { OutlinedTextField(latitude, { latitude = it }, Modifier.fillMaxWidth(), label = { Text("Pickup latitude") }, singleLine = true) }
        item { OutlinedTextField(longitude, { longitude = it }, Modifier.fillMaxWidth(), label = { Text("Pickup longitude") }, singleLine = true) }
        item {
            Button(
                onClick = { onPublish(title, author, description, price, condition, category, address, latitude, longitude, photo, if (shop) stock.toInt() else 1) },
                enabled = !loading && title.isNotBlank() && author.isNotBlank() && description.isNotBlank() && (price.toDoubleOrNull()?.let { it >= 0 } == true) && (!shop || (stock.toIntOrNull()?.let { it in (if (initial == null) 1 else 0)..10000 } == true)) && address.length >= 3 && latitude.toDoubleOrNull()?.let { it in -90.0..90.0 } == true && longitude.toDoubleOrNull()?.let { it in -180.0..180.0 } == true,
                modifier = Modifier.fillMaxWidth()
            ) { Text(if (loading) "Saving..." else if (initial != null) "Update listing" else "Publish listing") }
        }
        if (message != null) item { Text(message, color = Blue) }
        item { Text("Use your current location or enter a different pickup point.", color = Muted, fontSize = 11.sp) }
    }
}

@Composable
private fun BookCard(book: BookDto, saved: Boolean, onOpen: (() -> Unit)? = null, onWishlist: () -> Unit) {
    Card(Modifier.fillMaxWidth().then(if (onOpen != null) Modifier.clickable { onOpen() } else Modifier), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            AsyncImage(book.imageUrl, book.title, Modifier.size(82.dp, 108.dp).background(Color(0xFFE6F0FA), RoundedCornerShape(10.dp)))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(book.title, color = Navy, fontWeight = FontWeight.Bold)
                Text("by ${book.author}", color = Muted, fontSize = 11.sp)
                Text(book.condition, color = Color(0xFF26734D), fontSize = 11.sp)
                Text("₹${book.price.toInt()}", color = Blue, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text("Seller: ${book.seller?.shopName?.takeIf { it.isNotBlank() } ?: book.seller?.username ?: "BookLoop seller"}", color = Muted, fontSize = 10.sp)
                TextButton(onClick = onWishlist) { Text(if (saved) "♥ Saved" else "♡ Save") }
            }
        }
    }
}

@Composable
private fun LoginScreen(modifier: Modifier, loading: Boolean, message: String?, onLogin: (String, String) -> Unit, onRegister: () -> Unit) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    Column(modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center) {
        Text("Welcome back", fontSize = 25.sp, fontWeight = FontWeight.Bold)
        Text("Sign in with your existing BookLoop account.", color = Muted)
        Spacer(Modifier.height(16.dp))
        OutlinedTextField(username, { username = it }, Modifier.fillMaxWidth(), label = { Text("Username or email") }, singleLine = true)
        OutlinedTextField(password, { password = it }, Modifier.fillMaxWidth(), label = { Text("Password") }, visualTransformation = PasswordVisualTransformation(), singleLine = true)
        Button(onClick = { onLogin(username, password) }, enabled = !loading && username.isNotBlank() && password.isNotBlank(), modifier = Modifier.fillMaxWidth()) {
            Text(if (loading) "Signing in..." else "Sign in")
        }
        message?.let { Text(it, color = Blue) }
        TextButton(onClick = onRegister) { Text("Create a student or bookshop account") }
    }
}

@Composable
private fun BookDetailScreen(modifier: Modifier, book: BookDto, authenticated: Boolean, userId: String?, saved: Boolean, inCart: Boolean, message: String?, onBack: () -> Unit, onSave: () -> Unit, onReserve: () -> Unit, onCart: () -> Unit) {
    val context = LocalContext.current
    val photos = (listOf(book.imageUrl) + book.images.map { it.url }).filter { it.isNotBlank() }.distinct()
    var index by remember(book.id) { mutableStateOf(0) }
    val own = userId != null && book.seller?.id == userId
    val available = book.status == "Available" && book.stock > 0 && !own
    LazyColumn(modifier.fillMaxSize(), contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { TextButton(onClick = onBack) { Text("← Back") } }
        if (photos.isNotEmpty()) item {
            AsyncImage(photos[index.coerceIn(0, photos.lastIndex)], book.title, Modifier.fillMaxWidth().height(270.dp))
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                photos.forEachIndexed { i, photo -> AsyncImage(photo, "Photo " + (i + 1), Modifier.size(58.dp).clickable { index = i }) }
            }
        }
        item { Text(book.title, fontSize = 26.sp, fontWeight = FontWeight.Bold); Text(book.author); Text("₹" + String.format(java.util.Locale.ROOT, "%.2f", book.price), color = Blue, fontSize = 24.sp) }
        item { Text(book.condition + " · " + book.category + " · " + book.status); Text("Stock: " + book.stock); Text(book.description) }
        item { Text("Seller", fontWeight = FontWeight.Bold); Text(book.seller?.shopName?.takeIf { it.isNotBlank() } ?: book.seller?.username.orEmpty()); Text("Pickup: " + book.addressLine) }
        book.location?.let { point -> item { OutlinedButton(onClick = { openPickupMap(context, point.latitude, point.longitude) }, modifier = Modifier.fillMaxWidth()) { Text("Open pickup location in Maps") } } }
        item { OutlinedButton(onClick = onSave, modifier = Modifier.fillMaxWidth()) { Text(if (saved) "Remove from wishlist" else "Save to wishlist") } }
        if (authenticated && available) item {
            Button(onClick = onCart, modifier = Modifier.fillMaxWidth()) { Text(if (inCart) "Remove from cart" else "Add to cart") }
            OutlinedButton(onClick = onReserve, modifier = Modifier.fillMaxWidth()) { Text("Request reservation") }
        }
        if (!authenticated) item { Text("Sign in to reserve or add books to your cart.") }
        if (message != null) item { Text(message, color = Blue) }
    }
}

@Composable
private fun CartScreen(modifier: Modifier, books: List<BookDto>, onRemove: (String) -> Unit, onOpen: (BookDto) -> Unit, message: String, authenticated: Boolean, onCheckout: () -> Unit) {
    LazyColumn(modifier.fillMaxSize(), contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text("Your Cart", fontSize = 25.sp, fontWeight = FontWeight.Bold) }
        if (books.isEmpty()) item { Text("Your cart is empty.") }
        items(books, key = { it.id }) { book ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp)) {
                    TextButton(onClick = { onOpen(book) }) { Text(book.title) }
                    Text("₹" + String.format(java.util.Locale.ROOT, "%.2f", book.price))
                    TextButton(onClick = { onRemove(book.id) }) { Text("Remove") }
                }
            }
        }
        item { Text("Estimated total: ₹" + String.format(java.util.Locale.ROOT, "%.2f", books.sumOf { it.price }), fontWeight = FontWeight.Bold) }
        item {
            if (BuildConfig.ENABLE_RAZORPAY_TEST) Button(onClick = onCheckout, enabled = authenticated && books.isNotEmpty() && books.size <= 20, modifier = Modifier.fillMaxWidth()) { Text("Pay with Razorpay (sandbox)") }
            else Text("Test checkout is disabled. Configure the backend sandbox credentials and ENABLE_RAZORPAY_TEST to test it.", color = Muted)
            if (message.isNotBlank()) Text(message)
        }
    }
}
