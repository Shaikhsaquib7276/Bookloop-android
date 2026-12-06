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
    val profileImageUrl: String = "",
    val role: String = "user",
    val isActive: Boolean = true,
    val academicSubjects: List<SubjectPairDto> = emptyList()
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
    val location: PickupPointDto? = null,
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
    val semester: Int? = null,
    val academicSubjects: List<SubjectPairDto>? = null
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

data class SubjectPairDto(val subject: String, val subjectCode: String)
data class PickupPointDto(val latitude: Double, val longitude: Double)
data class AcademicRecordDto(val id: String, val title: String, val subject: String = "", val subjectCode: String = "", val college: String = "", val course: String = "", val semester: Int? = null, val verificationStatus: String = "")
data class AcademicRequestDto(val id: String, val status: String, val academicBook: AcademicRecordDto? = null, val matchedBook: BookDto? = null)
data class AcademicRequestsDto(val requests: List<AcademicRequestDto> = emptyList())
data class OwnedAcademicBookDto(val id: String, val status: String, val titleSnapshot: String, val authorSnapshot: String = "", val pricePaid: Double, val book: BookDto? = null)
data class OwnedAcademicBooksDto(val books: List<OwnedAcademicBookDto> = emptyList())
data class AdminDashboardDto(val bookCount: Int, val userCount: Int, val orderCount: Int, val soldCount: Int, val revenue: Double)
data class AdminUsersDto(val users: List<UserDto> = emptyList())
data class AdminAcademicDto(val pending: List<AcademicRecordDto> = emptyList(), val verified: List<AcademicRecordDto> = emptyList(), val rejected: List<AcademicRecordDto> = emptyList())

data class RazorpayOrderRequest(val bookIds: List<String>)
data class RazorpayOrderDto(val orderId: String, val amount: Int, val currency: String, val keyId: String, val localOrderId: String)
data class RazorpayVerifyRequest(val razorpay_order_id: String, val razorpay_payment_id: String, val razorpay_signature: String)
data class RazorpayVerifyResult(val success: Boolean = false, val error: String? = null)
