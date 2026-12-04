package com.bookloop.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bookloop.app.data.Book
import com.bookloop.app.data.DemoBooks

private val Blue = Color(0xFF1769AA)
private val Ink = Color(0xFF17212B)
private val Muted = Color(0xFF718096)

@Composable
fun BookLoopApp() {
    var selectedTab by remember { mutableStateOf("Home") }
    var query by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("All") }
    val categories = listOf("All", "Programming", "Computer Science")
    val books = DemoBooks.all.filter {
        (query.isBlank() || it.title.contains(query, true) || it.author.contains(query, true)) &&
            (category == "All" || it.category == category)
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                val tabs = listOf(
                    Triple("Home", Icons.Default.Home, "Home"),
                    Triple("Explore", Icons.Default.Explore, "Explore"),
                    Triple("Academic", Icons.Default.School, "Academic"),
                    Triple("Wishlist", Icons.Default.Bookmark, "Wishlist"),
                    Triple("Profile", Icons.Default.Person, "Profile")
                )
                tabs.forEach { (label, icon, destination) ->
                    NavigationBarItem(
                        selected = selectedTab == destination,
                        onClick = { selectedTab = destination },
                        icon = { Icon(icon, contentDescription = label) },
                        label = { Text(label, fontSize = 10.sp) }
                    )
                }
            }
        }
    ) { padding ->
        when (selectedTab) {
            "Home", "Explore" -> HomeScreen(
                modifier = Modifier.padding(padding),
                query = query,
                onQueryChange = { query = it },
                category = category,
                onCategoryChange = { category = it },
                books = books
            )
            "Academic" -> PlaceholderScreen(
                Modifier.padding(padding),
                "Academic Book Finder",
                "Choose your course and semester to find matching textbooks. Live academic matching will be connected to the BookLoop backend."
            )
            "Wishlist" -> PlaceholderScreen(
                Modifier.padding(padding),
                "Your Wishlist",
                "Books you save will appear here after account and wishlist sync are connected."
            )
            else -> PlaceholderScreen(
                Modifier.padding(padding),
                "Your Profile",
                "Sign in to manage your student profile, listings and orders."
            )
        }
    }
}

@Composable
private fun HomeScreen(
    modifier: Modifier,
    query: String,
    onQueryChange: (String) -> Unit,
    category: String,
    onCategoryChange: (String) -> Unit,
    books: List<Book>
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 18.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(42.dp).background(Blue, CircleShape),
                    contentAlignment = Alignment.Center
                ) { Text("B", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.ExtraBold) }
                Spacer(Modifier.width(10.dp))
                Column {
                    Text("BookLoop", color = Ink, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                    Text("Books find new readers", color = Muted, fontSize = 11.sp)
                }
            }
        }
        item {
            Box(
                modifier = Modifier.fillMaxWidth()
                    .background(
                        Brush.linearGradient(listOf(Color(0xFF1769AA), Color(0xFF123D78))),
                        RoundedCornerShape(22.dp)
                    ).padding(20.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Buy less. Read more.", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Text("Discover affordable second-hand books from your student community.", color = Color(0xFFE1EEFF), fontSize = 13.sp)
                    Text("Find your next book  →", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                }
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Find your book", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(14.dp)).padding(horizontal = 14.dp, vertical = 13.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("⌕", color = Muted, fontSize = 22.sp)
                    Spacer(Modifier.width(8.dp))
                    BasicTextField(
                        value = query,
                        onValueChange = onQueryChange,
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyMedium.copy(color = Ink),
                        decorationBox = { inner ->
                            if (query.isEmpty()) Text("Search title or author...", color = Muted, fontSize = 13.sp)
                            inner()
                        }
                    )
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("All", "Programming", "Computer Science").forEach { item ->
                    FilterChip(
                        selected = category == item,
                        onClick = { onCategoryChange(item) },
                        label = { Text(item, fontSize = 11.sp) }
                    )
                }
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text("Recently listed", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text("Sample catalogue · Live listings coming soon", color = Muted, fontSize = 11.sp)
            }
        }
        if (books.isEmpty()) {
            item { Text("No sample books match your search.", color = Muted, modifier = Modifier.padding(vertical = 24.dp)) }
        } else {
            items(books, key = { it.id }) { book -> BookCard(book) }
        }
    }
}

@Composable
private fun BookCard(book: Book) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(modifier = Modifier.padding(13.dp), horizontalArrangement = Arrangement.spacedBy(13.dp)) {
            Box(
                modifier = Modifier.size(width = 82.dp, height = 108.dp)
                    .background(Color(0xFFE6F0FA), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(book.emoji, fontSize = 34.sp)
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(book.title, color = Ink, fontSize = 15.sp, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text("by ${book.author}", color = Muted, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(book.condition, color = Color(0xFF26734D), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(3.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("₹${book.price}", color = Blue, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                    Spacer(Modifier.weight(1f))
                    Text("Seller: ${book.seller}", color = Muted, fontSize = 10.sp)
                }
                Text("Original ₹${book.originalPrice}", color = Muted, fontSize = 10.sp)
            }
        }
    }
}

@Composable
private fun PlaceholderScreen(modifier: Modifier, title: String, description: String) {
    Column(
        modifier = modifier.fillMaxSize().padding(28.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("📚", fontSize = 48.sp)
        Spacer(Modifier.height(14.dp))
        Text(title, color = Ink, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text(description, color = Muted, fontSize = 14.sp, lineHeight = 21.sp)
    }
}
