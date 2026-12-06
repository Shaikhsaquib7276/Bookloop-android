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
