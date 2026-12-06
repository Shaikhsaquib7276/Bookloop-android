package com.bookloop.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bookloop.app.data.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.CancellationException

private fun <T> ApiEnvelope<T>.checked(): T {
    check(success) { message ?: "The server rejected this request." }
    return data ?: error("Empty server response")
}
private fun ApiEnvelope<*>.checkAction() {
    check(success) { message ?: "The server rejected this request." }
}

@Composable
fun AcademicManagementScreen(modifier: Modifier, onOpen: (BookDto) -> Unit) {
    val context = LocalContext.current
    val api = remember(context) { ApiClient.create(context.applicationContext) }
    val scope = rememberCoroutineScope()
    var requests by remember { mutableStateOf<List<AcademicRequestDto>>(emptyList()) }
    var owned by remember { mutableStateOf<List<OwnedAcademicBookDto>>(emptyList()) }
    var message by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var reload by remember { mutableStateOf(0) }
    var confirmRelist by remember { mutableStateOf<OwnedAcademicBookDto?>(null) }
    LaunchedEffect(reload) {
        busy = true
        try {
            requests = api.academicRequests().checked().requests
            owned = api.ownedAcademicBooks().checked().books
        } catch (e: CancellationException) { throw e }
        catch (e: Exception) { message = e.message ?: "Unable to load academic books" }
        finally { busy = false }
    }
    LazyColumn(modifier.fillMaxSize(), contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { Text("My Academic Books", fontSize = 24.sp, fontWeight = FontWeight.Bold) }
        item { OutlinedButton(enabled = !busy, onClick = { reload++ }) { Text("Refresh") } }
        if (busy) item { LinearProgressIndicator(Modifier.fillMaxWidth()) }
        if (message.isNotBlank()) item { Text(message) }
        item { Text("Book requests", fontWeight = FontWeight.Bold) }
        if (!busy && requests.isEmpty()) item { Text("No academic requests found.") }
        items(requests, key = { "request-" + it.id }) { request ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp)) {
                    Text(request.academicBook?.title ?: "Academic book", fontWeight = FontWeight.Bold)
                    Text(request.status)
                    request.matchedBook?.let { book -> TextButton(onClick = { onOpen(book) }) { Text("Open matched listing") } }
                }
            }
        }
        item { Text("Purchased academic books", fontWeight = FontWeight.Bold) }
        if (!busy && owned.isEmpty()) item { Text("No purchased academic books found.") }
        items(owned, key = { "owned-" + it.id }) { book ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp)) {
                    Text(book.titleSnapshot, fontWeight = FontWeight.Bold)
                    Text(book.status + " · ₹" + book.pricePaid)
                    if (book.status == "Owned") OutlinedButton(enabled = !busy, onClick = { confirmRelist = book }) { Text("Relist book") }
                }
            }
        }
    }
    confirmRelist?.let { book ->
        AlertDialog(onDismissRequest = { confirmRelist = null }, title = { Text("Relist this book?") }, text = { Text("This will create an available marketplace listing. Review its pickup details before selling.") },
            confirmButton = { TextButton(onClick = {
                confirmRelist = null
                scope.launch {
                    busy = true
                    try {
                        api.relistAcademic(book.id).checked()
                        message = "Book relisted. Review it in My Listings."
                        reload++
                    } catch (e: CancellationException) { throw e }
                    catch (e: Exception) { message = e.message ?: "Relisting failed" }
                    finally { busy = false }
                }
            }) { Text("Relist") } }, dismissButton = { TextButton(onClick = { confirmRelist = null }) { Text("Cancel") } })
    }
}

@Composable
fun AdminManagementScreen(modifier: Modifier, currentUserId: String) {
    val context = LocalContext.current
    val api = remember(context) { ApiClient.create(context.applicationContext) }
    val scope = rememberCoroutineScope()
    var section by remember { mutableStateOf("Dashboard") }
    var dashboard by remember { mutableStateOf<AdminDashboardDto?>(null) }
    var users by remember { mutableStateOf<List<UserDto>>(emptyList()) }
    var books by remember { mutableStateOf<List<BookDto>>(emptyList()) }
    var orders by remember { mutableStateOf<List<OrderDto>>(emptyList()) }
    var academic by remember { mutableStateOf<AdminAcademicDto?>(null) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    var reload by remember { mutableStateOf(0) }
    var confirmation by remember { mutableStateOf<Pair<String, suspend () -> Unit>?>(null) }
    LaunchedEffect(section, reload) {
        busy = true
        try {
            when (section) {
                "Dashboard" -> dashboard = api.adminDashboard().checked()
                "Users" -> users = api.adminUsers().checked().users
                "Books" -> books = api.adminBooks().checked().books
                "Orders" -> orders = api.adminOrders().checked().orders
                "Academic" -> academic = api.adminAcademic().checked()
            }
        } catch (e: CancellationException) { throw e }
        catch (e: Exception) { message = e.message ?: "Admin request failed" }
        finally { busy = false }
    }
    LazyColumn(modifier.fillMaxSize(), contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
        item { Text("Admin Dashboard", fontSize = 24.sp, fontWeight = FontWeight.Bold) }
        item {
            listOf("Dashboard", "Users", "Books", "Orders", "Academic").forEach { value ->
                FilterChip(selected = section == value, enabled = !busy, onClick = { section = value; message = "" }, label = { Text(value) })
            }
        }
        item { OutlinedButton(enabled = !busy, onClick = { reload++ }) { Text("Refresh") } }
        if (busy) item { LinearProgressIndicator(Modifier.fillMaxWidth()) }
        if (message.isNotBlank()) item { Text(message) }
        when (section) {
            "Dashboard" -> dashboard?.let { d ->
                item { Text("Users: " + d.userCount); Text("Books: " + d.bookCount); Text("Sold: " + d.soldCount); Text("Orders: " + d.orderCount); Text("Revenue: ₹" + d.revenue) }
            }
            "Users" -> items(users, key = { it.id }) { user ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp)) {
                        Text(user.username, fontWeight = FontWeight.Bold)
                        Text(user.email)
                        Text(user.role + " · " + if (user.isActive) "Active" else "Suspended")
                        if (user.id != currentUserId) TextButton(enabled = !busy, onClick = {
                            confirmation = ("Change account status for " + user.username + "?") to suspend { api.adminToggleUser(user.id).checkAction() }
                        }) { Text(if (user.isActive) "Suspend" else "Activate") }
                    }
                }
            }
            "Books" -> items(books, key = { it.id }) { book ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp)) {
                        Text(book.title, fontWeight = FontWeight.Bold)
                        Text(book.status + " · ₹" + book.price)
                        TextButton(enabled = !busy, onClick = {
                            confirmation = ("Permanently remove " + book.title + "?") to suspend { api.adminDeleteBook(book.id).checkAction() }
                        }) { Text("Remove listing") }
                    }
                }
            }
            "Orders" -> items(orders, key = { it.id }) { order ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp)) {
                        Text("Order " + order.id.takeLast(8), fontWeight = FontWeight.Bold)
                        Text(order.status + " · ₹" + order.amountRupees)
                        order.items.forEach { Text(it.title) }
                    }
                }
            }
            "Academic" -> academic?.let { data ->
                items(data.pending + data.verified + data.rejected, key = { it.id }) { record ->
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(12.dp)) {
                            Text(record.title, fontWeight = FontWeight.Bold)
                            Text(record.college + " · " + record.course)
                            Text(record.subject + " · " + record.subjectCode + " · " + record.verificationStatus)
                            if (record.verificationStatus == "pending") {
                                Row {
                                    TextButton(enabled = !busy, onClick = {
                                        confirmation = ("Verify " + record.title + "?") to suspend { api.adminVerifyAcademic(record.id).checkAction() }
                                    }) { Text("Verify") }
                                    TextButton(enabled = !busy, onClick = {
                                        confirmation = ("Reject " + record.title + "?") to suspend { api.adminRejectAcademic(record.id).checkAction() }
                                    }) { Text("Reject") }
                                }
                            }
                            TextButton(enabled = !busy, onClick = {
                                confirmation = ("Archive " + record.title + "?") to suspend { api.adminArchiveAcademic(record.id).checkAction() }
                            }) { Text("Archive") }
                        }
                    }
                }
            }
        }
    }
    confirmation?.let { action ->
        AlertDialog(onDismissRequest = { confirmation = null }, title = { Text("Confirm action") }, text = { Text(action.first) },
            confirmButton = { TextButton(onClick = {
                confirmation = null
                scope.launch {
                    busy = true
                    try { action.second(); message = "Action completed"; reload++ }
                    catch (e: CancellationException) { throw e }
                    catch (e: Exception) { message = e.message ?: "Action failed" }
                    finally { busy = false }
                }
            }) { Text("Confirm") } }, dismissButton = { TextButton(onClick = { confirmation = null }) { Text("Cancel") } })
    }
}
