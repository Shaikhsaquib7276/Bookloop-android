package com.bookloop.app.data

data class ApiEnvelope<T>(
    val success: Boolean = false,
    val message: String? = null,
    val data: T? = null
)

data class TokenPayload(
    val accessToken: String,
    val refreshToken: String,
    val tokenType: String = "Bearer",
    val expiresIn: Long = 3600,
    val user: UserDto
)

data class LoginRequest(val username: String, val password: String)
data class RefreshRequest(val refreshToken: String)
data class LogoutRequest(val refreshToken: String)

data class UserDto(
    val id: String,
    val username: String,
    val email: String,
    val phone: String = "",
    val city: String = "",
    val college: String = "",
    val degree: String = "",
    val course: String = "",
    val academicYear: String = "",
    val year: Int? = null,
    val semester: Int? = null,
    val accountType: String = "student",
    val shopName: String = "",
    val profileImageUrl: String = ""
)

data class BookDto(
    val id: String,
    val title: String,
    val author: String,
    val description: String = "",
    val price: Double,
    val condition: String = "Good",
    val category: String = "Other",
    val status: String = "Available",
    val stock: Int = 1,
    val sellerType: String = "student",
    val imageUrl: String = "",
    val images: List<BookImageDto> = emptyList(),
    val addressLine: String = "",
    val distanceKm: Double? = null,
    val seller: SellerDto? = null
)

data class BookImageDto(val url: String)

data class SellerDto(
    val id: String,
    val username: String = "",
    val city: String = "",
    val college: String = "",
    val accountType: String = "student",
    val shopName: String = ""
)

data class BooksPageDto(
    val books: List<BookDto> = emptyList(),
    val page: Int = 1,
    val limit: Int = 20,
    val total: Int = 0,
    val totalPages: Int = 1
)

data class BooksDataDto(val books: List<BookDto> = emptyList())
data class WishlistDataDto(val books: List<BookDto> = emptyList())

data class AcademicDataDto(
    val profileComplete: Boolean = false,
    val message: String? = null,
    val summary: AcademicSummaryDto? = null,
    val subjects: List<AcademicSubjectDto> = emptyList()
)

data class AcademicSummaryDto(
    val required: Int = 0,
    val available: Int = 0,
    val unavailable: Int = 0
)

data class AcademicSubjectDto(
    val id: String,
    val subject: String,
    val subjectCode: String = "",
    val title: String,
    val author: String = "",
    val edition: String = "",
    val type: String = "Prescribed",
    val available: Boolean = false,
    val listings: List<BookDto> = emptyList()
)

data class ReservationDto(
    val id: String,
    val status: String,
    val createdAt: String? = null,
    val book: BookDto? = null,
    val buyer: UserDto? = null,
    val seller: UserDto? = null
)
data class ReservationsDataDto(
    val sent: List<ReservationDto> = emptyList(),
    val received: List<ReservationDto> = emptyList()
)
data class ReservationDataDto(val reservation: ReservationDto)
data class NotificationDto(
    val id: String,
    val type: String = "system",
    val title: String,
    val message: String,
    val link: String = "/",
    val readAt: String? = null,
    val createdAt: String? = null
)
data class NotificationsDataDto(
    val notifications: List<NotificationDto> = emptyList(),
    val unreadCount: Int = 0
)
data class ProfileUpdateRequest(
    val username: String,
    val email: String,
    val phone: String = "",
    val city: String = "",
    val college: String = "",
    val degree: String = "",
    val course: String = "",
    val academicYear: String = "",
    val year: Int? = null,
    val semester: Int? = null
)

data class ExchangeDto(
    val id: String,
    val status: String,
    val proposerConfirmed: Boolean = false,
    val recipientConfirmed: Boolean = false,
    val offeredBook: BookDto? = null,
    val requestedBook: BookDto? = null,
    val proposer: UserDto? = null,
    val recipient: UserDto? = null
)
data class ExchangeBrowseDto(val books: List<BookDto> = emptyList(), val myBooks: List<BookDto> = emptyList())
data class ExchangeListDto(val exchanges: List<ExchangeDto> = emptyList())
data class ExchangeItemDto(val exchange: ExchangeDto)

data class OrderItemDto(val bookId: String, val title: String, val price: Double)
data class OrderDto(
    val id: String,
    val amountPaise: Int,
    val amountRupees: Double,
    val currency: String = "INR",
    val status: String,
    val paymentProvider: String = "razorpay",
    val createdAt: String? = null,
    val paidAt: String? = null,
    val items: List<OrderItemDto> = emptyList()
)
data class OrdersDataDto(val orders: List<OrderDto> = emptyList())
