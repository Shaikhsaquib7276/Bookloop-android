package com.bookloop.app.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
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
                        tab = name
                        if (name == "Wishlist" && state.authenticated) vm.loadWishlist()
                        if (name == "Academic" && state.authenticated) vm.loadAcademic()
                    }, icon = { Icon(icon, null) }, label = { Text(name, fontSize = 10.sp) })
                }
            }
        }
    ) { padding ->
        when(tab) {
            "Home", "Explore" -> LazyColumn(
                Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text("BookLoop", color = Blue, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
                    Text("Books find new readers", color = Muted, fontSize = 12.sp)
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
                    BookCard(book, state.wishlist.any { it.id == book.id }) { vm.toggleWishlist(book) }
                }
            }
            "Nearby" -> NearbyScreen(Modifier.padding(padding), state.nearbyBooks, state.loading, state.message, vm::loadNearby, { book -> vm.toggleWishlist(book) }, state.wishlist.map { it.id }.toSet())
            "Sell" -> if (state.authenticated) {
                CreateListingScreen(Modifier.padding(padding), state.loading, state.message, vm::createBook)
            } else { LoginScreen(Modifier.padding(padding), state.loading, state.message, vm::login) }
            "Wishlist" -> if (state.authenticated) {
                LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    item { Text("Your Wishlist", fontSize = 23.sp, fontWeight = FontWeight.Bold) }
                    if (state.wishlist.isEmpty()) item { Text("No saved books yet.", color = Muted) }
                    items(state.wishlist, key = { it.id }) { BookCard(it, true) { vm.toggleWishlist(it) } }
                }
            } else { LoginScreen(Modifier.padding(padding), state.loading, state.message, vm::login) }
            "Edit Profile" -> if (state.authenticated && state.user != null) {\n                EditProfileScreen(Modifier.padding(padding), state.user!!, state.message, vm::updateProfile)\n            } else { LoginScreen(Modifier.padding(padding), state.loading, state.message, vm::login) }\n            "My Listings" -> if (state.authenticated) {
                MyListingsScreen(Modifier.padding(padding), state.myListings, state.message, vm::deleteListing)
            } else { LoginScreen(Modifier.padding(padding), state.loading, state.message, vm::login) }
            "Orders" -> if (state.authenticated) {
                OrdersScreen(Modifier.padding(padding), state.orders)
            } else { LoginScreen(Modifier.padding(padding), state.loading, state.message, vm::login) }
            "Exchanges" -> if (state.authenticated) {
                ExchangeScreen(Modifier.padding(padding), state.exchangeBrowse, state.exchanges, state.message, vm::createExchange, vm::respondExchange, vm::confirmExchange)
            } else { LoginScreen(Modifier.padding(padding), state.loading, state.message, vm::login) }
            "Reservations" -> if (state.authenticated) {
                ReservationsScreen(Modifier.padding(padding), state.reservations, state.message, vm::respondToReservation)
            } else { LoginScreen(Modifier.padding(padding), state.loading, state.message, vm::login) }
            "Notifications" -> if (state.authenticated) {
                NotificationsScreen(Modifier.padding(padding), state.notifications, vm::markNotificationRead)
            } else { LoginScreen(Modifier.padding(padding), state.loading, state.message, vm::login) }
            "Profile" -> if (state.authenticated) {
                Column(Modifier.fillMaxSize().padding(padding).padding(24.dp), verticalArrangement = Arrangement.Center) {
                    Text("Your Profile", fontSize = 23.sp, fontWeight = FontWeight.Bold)
                    Text(state.user?.username ?: "")
                    Text(state.user?.email ?: "", color = Muted)
                    Spacer(Modifier.height(18.dp))
                    Button(onClick = vm::logout) { Text("Sign out") }
                }
            } else { LoginScreen(Modifier.padding(padding), state.loading, state.message, vm::login) }
            else -> if (state.authenticated) {
                AcademicResultsScreen(Modifier.padding(padding), state.academic, state.loading)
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
    var phone by remember { mutableStateOf(user.phone) }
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
        item { OutlinedTextField(phone, { phone = it }, Modifier.fillMaxWidth(), label = { Text("Phone") }, singleLine = true) }
        item { OutlinedTextField(city, { city = it }, Modifier.fillMaxWidth(), label = { Text("City") }, singleLine = true) }
        if (user.accountType == "student") {
            item { OutlinedTextField(college, { college = it }, Modifier.fillMaxWidth(), label = { Text("College") }, singleLine = true) }
            item { OutlinedTextField(degree, { degree = it }, Modifier.fillMaxWidth(), label = { Text("Degree") }, singleLine = true) }
            item { OutlinedTextField(course, { course = it }, Modifier.fillMaxWidth(), label = { Text("Course") }, singleLine = true) }
            item { OutlinedTextField(academicYear, { academicYear = it }, Modifier.fillMaxWidth(), label = { Text("Academic year") }, singleLine = true) }
            item { OutlinedTextField(year, { year = it }, Modifier.fillMaxWidth(), label = { Text("Year number") }, singleLine = true) }
            item { OutlinedTextField(semester, { semester = it }, Modifier.fillMaxWidth(), label = { Text("Semester") }, singleLine = true) }
        }
        item {
            Button(
                onClick = {
                    onSave(com.bookloop.app.data.ProfileUpdateRequest(
                        username, email, phone, city, college, degree, course, academicYear,
                        year.toIntOrNull(), semester.toIntOrNull()
                    ))
                },
                enabled = username.length >= 3 && email.contains("@"),
                modifier = Modifier.fillMaxWidth()
            ) { Text("Save profile") }
        }
        if (message != null) item { Text(message, color = Blue) }
        item { Text("Academic subject names and subject codes can be managed from the website profile for now.", color = Muted, fontSize = 11.sp) }
    }
}

@Composable
private fun MyListingsScreen(
    modifier: Modifier,
    books: List<BookDto>,
    message: String?,
    onDelete: (String) -> Unit
) {
    LazyColumn(modifier.fillMaxSize(), contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text("My Listings", fontSize = 23.sp, fontWeight = FontWeight.Bold, color = Navy) }
        if (message != null) item { Text(message, color = Blue) }
        if (books.isEmpty()) item { Text("You have not listed any books yet.", color = Muted) }
        items(books, key = { it.id }) { book ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp)) {
                    BookCard(book, false) { }
                    Text("Status: ${book.status} · Stock: ${book.stock}", color = Muted, fontSize = 11.sp)
                    TextButton(onClick = { onDelete(book.id) }) { Text("Delete listing", color = Color(0xFFB3261E)) }
                }
            }
        }
    }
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
    onConfirm: (String) -> Unit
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
                    if (exchange.status == "Pending" && exchange.recipient?.id == null) {
                        Text("Waiting for the other student", color = Muted, fontSize = 11.sp)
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
private fun AcademicResultsScreen(modifier: Modifier, academic: com.bookloop.app.data.AcademicDataDto?, loading: Boolean) {
    LazyColumn(modifier.fillMaxSize(), contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text("Academic Book Finder", fontSize = 23.sp, fontWeight = FontWeight.Bold, color = Navy) }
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
                        subject.listings.forEach { book -> Text("${book.title} · ₹${book.price.toInt()}", color = Blue, fontSize = 12.sp) }
                    }
                }
            }
        }
    }
}

@Composable
private fun NearbyScreen(
    modifier: Modifier, books: List<BookDto>, loading: Boolean, message: String?,
    onSearch: (Double, Double, Int) -> Unit, onWishlist: (BookDto) -> Unit, savedIds: Set<String>
) {
    var latitude by remember { mutableStateOf("") }
    var longitude by remember { mutableStateOf("") }
    var radius by remember { mutableStateOf(10) }
    LazyColumn(modifier.fillMaxSize(), contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text("Nearby Book Radar", fontSize = 23.sp, fontWeight = FontWeight.Bold, color = Navy); Text("Find books around a pickup location.", color = Muted, fontSize = 12.sp) }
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
                BookCard(book, savedIds.contains(book.id)) { onWishlist(book) }
                if (book.addressLine.isNotBlank()) Text("Pickup: ${book.addressLine}", color = Muted, fontSize = 11.sp, modifier = Modifier.padding(start = 8.dp, top = 4.dp))
            }
        }
    }
}

@Composable
private fun CreateListingScreen(
    modifier: Modifier, loading: Boolean, message: String?,
    onPublish: (String, String, String, String, String, String, String, String, String, Uri?) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var author by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var condition by remember { mutableStateOf("Good") }
    var category by remember { mutableStateOf("Other") }
    var address by remember { mutableStateOf("") }
    var latitude by remember { mutableStateOf("") }
    var longitude by remember { mutableStateOf("") }
    var photo by remember { mutableStateOf<Uri?>(null) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { photo = it }
    LazyColumn(modifier.fillMaxSize(), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { Text("Sell a Book", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Navy); Text("Add accurate details so another reader can find your book.", color = Muted, fontSize = 12.sp) }
        item { OutlinedTextField(title, { title = it }, Modifier.fillMaxWidth(), label = { Text("Book title") }, singleLine = true) }
        item { OutlinedTextField(author, { author = it }, Modifier.fillMaxWidth(), label = { Text("Author") }, singleLine = true) }
        item { OutlinedTextField(description, { description = it }, Modifier.fillMaxWidth(), label = { Text("Description") }, minLines = 3) }
        item { OutlinedTextField(price, { price = it }, Modifier.fillMaxWidth(), label = { Text("Price (₹)") }, singleLine = true) }
        item {
            Text("Condition", fontWeight = FontWeight.SemiBold)
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                listOf("New", "Like New", "Good", "Fair", "Poor").forEach { value -> FilterChip(selected = condition == value, onClick = { condition = value }, label = { Text(value, fontSize = 10.sp) }) }
            }
        }
        item { OutlinedTextField(category, { category = it }, Modifier.fillMaxWidth(), label = { Text("Category") }, singleLine = true) }
        item { OutlinedButton(onClick = { picker.launch("image/*") }, modifier = Modifier.fillMaxWidth()) { Text(if (photo == null) "Choose book photo" else "Photo selected ✓") } }
        item { OutlinedTextField(address, { address = it }, Modifier.fillMaxWidth(), label = { Text("Pickup address") }, minLines = 2) }
        item { OutlinedTextField(latitude, { latitude = it }, Modifier.fillMaxWidth(), label = { Text("Pickup latitude") }, singleLine = true) }
        item { OutlinedTextField(longitude, { longitude = it }, Modifier.fillMaxWidth(), label = { Text("Pickup longitude") }, singleLine = true) }
        item {
            Button(
                onClick = { onPublish(title, author, description, price, condition, category, address, latitude, longitude, photo) },
                enabled = !loading && title.isNotBlank() && author.isNotBlank() && description.isNotBlank() && (price.toDoubleOrNull()?.let { it >= 0 } == true) && address.length >= 3 && latitude.toDoubleOrNull()?.let { it in -90.0..90.0 } == true && longitude.toDoubleOrNull()?.let { it in -180.0..180.0 } == true,
                modifier = Modifier.fillMaxWidth()
            ) { Text(if (loading) "Publishing..." else "Publish listing") }
        }
        if (message != null) item { Text(message, color = Blue) }
        item { Text("Pickup coordinates are required for Nearby Book Radar. Copy them from a map for now.", color = Muted, fontSize = 11.sp) }
    }
}

@Composable
private fun BookCard(book: BookDto, saved: Boolean, onWishlist: () -> Unit) {
    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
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
private fun LoginScreen(modifier: Modifier, loading: Boolean, message: String?, onLogin: (String, String) -> Unit) {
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
    }
}
