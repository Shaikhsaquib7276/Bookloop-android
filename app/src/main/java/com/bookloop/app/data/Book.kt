package com.bookloop.app.data
data class Book(
    val id: String, val title: String, val author: String,
    val price: Int, val originalPrice: Int, val condition: String,
    val category: String, val seller: String, val emoji: String
)
object DemoBooks {
    val all = listOf(
        Book("b1", "Clean Code", "Robert C. Martin", 320, 599, "Very Good", "Programming", "Aarav", "💻"),
        Book("b2", "The Java Handbook", "Patrick Naughton", 250, 450, "Good", "Programming", "Mariam", "☕"),
        Book("b3", "Database System Concepts", "Silberschatz", 420, 750, "Very Good", "Computer Science", "Rahul", "🗄️"),
        Book("b4", "Operating System Concepts", "Abraham Silberschatz", 380, 699, "Good", "Computer Science", "Zoya", "⚙️"),
        Book("b5", "Let Us C", "Yashavant Kanetkar", 180, 350, "Good", "Programming", "Ibrahim", "📘"),
        Book("b6", "Computer Networks", "Andrew S. Tanenbaum", 400, 720, "Like New", "Computer Science", "Neha", "🌐")
    )
}
