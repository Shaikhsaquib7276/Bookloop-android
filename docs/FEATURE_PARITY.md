# BookLoop Android feature parity checklist

Goal: reproduce the existing BookLoop MERN/EJS website as a native Kotlin Android app. The website remains the source of truth and both clients share the same backend and database.

Legend: Connected = Android screen/client path exists but still needs live/device verification. Backend only = server functionality exists but Android flow is missing. Not started = mobile flow/API is missing.

## Marketplace
| Website feature | Current status | Remaining work |
|---|---|---|
| Home and browse books | Connected | Verify live API and polish |
| Search | Partial | Debounce, suggestions and all query fields |
| Categories, condition and price filters | Partial | Load categories and add filter UI |
| Sorting and pagination | Backend only | Native controls and infinite scrolling |
| Book detail and image carousel | Backend only | Native detail screen and multiple-photo carousel |
| Related books | Not started | API and UI |
| Seller profile | Partial | Public profile API and screen |

## Accounts and profile
| Website feature | Current status | Remaining work |
|---|---|---|
| Login, session restore, logout | Connected | End-to-end validation |
| Firebase phone OTP registration | Backend only | Native Firebase Phone Auth and signup forms |
| Student/shop roles | Backend only | Role-aware signup and screens |
| Edit profile and profile photo | Not started | JSON profile API and upload |
| Academic profile and subject codes | Backend only | Profile editor |
| Public profile | Not started | Public user API and screen |
| Disabled account handling | Backend only | Client handling |

## Listings
| Website feature | Current status | Remaining work |
|---|---|---|
| Create listing | Connected | Verify upload, validation and live backend |
| Multiple listing photos | Partial | Multi-image picker |
| Shop stock | Not started | Role-aware stock field |
| My listings | Backend only | Native list |
| Edit/delete listing | Not started | Owner-checked APIs and screens |
| Reservations/status | Backend only | Seller inventory controls |

## Discovery and academic
| Website feature | Current status | Remaining work |
|---|---|---|
| Nearby Book Radar | Connected, manual coordinates | GPS permission, map, distance and pickup pin |
| Smart Semester Finder | Connected, read-only | Request flow and location-aware matching |
| Academic catalogue options/suggestions | Backend only | JSON APIs and UI |
| Request unavailable academic book | Not started | Create/list/cancel request |
| My academic books and relist | Not started | APIs and screens |
| Admin academic verification | Not started | Admin-only workflow |

## Transactions and community
| Website feature | Current status | Remaining work |
|---|---|---|
| Wishlist | Connected | Live validation |
| Cart | Not started | Persistent cart API and UI |
| Razorpay checkout | Backend only | Native checkout and verified payment flow |
| Cashfree checkout | Backend only | Native SDK if retained |
| Order history/status | Backend only | Buyer/seller order APIs and screens |
| Reservations | Not started | Request, accept, reject and status |
| Book exchange | Not started | Browse, propose, respond, cancel and confirm |
| Notifications | Not started | List, unread count and read state |
| Email notifications | Backend only | Preserve server delivery |

## Admin
| Website feature | Current status | Remaining work |
|---|---|---|
| Admin dashboard | Not started | Protected JSON summary and UI |
| User management | Not started | Admin list and activate/deactivate |
| Book moderation | Not started | Admin list/delete |
| Order management | Not started | Admin orders |
| Academic catalogue moderation | Not started | Verify/reject/delete |
| Analytics | Not started | Match existing dashboard metrics |

## Release and quality
- [x] Native Kotlin + Jetpack Compose foundation
- [x] Versioned API namespace alongside existing EJS routes
- [x] Mobile access and rotating refresh token backend
- [x] Retrofit/OkHttp and DataStore foundation
- [x] GitHub Actions debug APK workflow
- [ ] API and Android automated tests for critical flows
- [ ] Runtime location permission and map provider
- [ ] Secure token storage hardening and refresh retry
- [ ] Accessibility, loading/error/offline states
- [ ] Release signing and production build
- [ ] End-to-end physical device testing
- [ ] Verified release APK/AAB

A feature is not complete just because a screen or endpoint exists. Mark it complete only after the Android flow is wired to the correct API, authorization is enforced on the server, and the flow passes automated or documented manual testing. Payment success is always decided by the backend.
