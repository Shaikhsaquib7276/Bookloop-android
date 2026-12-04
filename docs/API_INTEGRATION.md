# BookLoop Android API integration plan

## Current website architecture

The existing BookLoop website uses Express routes, EJS-rendered pages, Passport local authentication and server sessions. Several routes return HTML or redirects. A native Android app must not treat those web routes as JSON APIs.

## Recommended mobile API namespace

Add a versioned namespace to the existing Express backend without changing the website routes:

| Area | Proposed endpoint | Purpose |
|---|---|---|
| Auth | POST /api/v1/auth/register | Create an account and return JSON |
| Auth | POST /api/v1/auth/login | Authenticate a mobile user |
| Auth | POST /api/v1/auth/refresh | Rotate refresh token |
| Auth | POST /api/v1/auth/logout | Revoke refresh token |
| Books | GET /api/v1/books | Search, filter and paginate listings |
| Books | GET /api/v1/books/:id | Listing details |
| Wishlist | GET /api/v1/me/wishlist | Current user's saved books |
| Wishlist | PUT /api/v1/me/wishlist/:bookId | Add or remove a saved book |
| Profile | GET /api/v1/me | Current user's profile |
| Academic | GET /api/v1/academic/options | College, course and semester options |
| Academic | GET /api/v1/academic/books | Verified academic listings |
| Nearby | GET /api/v1/books/nearby | Search around coordinates and radius |
| Cart | GET /api/v1/me/cart | Current user's cart |

These are proposals, not existing live endpoints.

## API contract rules

- Return JSON for success and error responses; never redirect mobile API requests to HTML login pages.
- Use consistent response envelopes and HTTP status codes.
- Validate IDs, pagination, filters and request bodies on the server.
- Enforce listing ownership and seller/admin roles in backend middleware.
- Never trust client-supplied prices, seller IDs, ownership or payment status.
- Keep payment order creation and payment verification on the server.
- Use HTTPS in production.

## Authentication

Choose and document one mobile authentication design before implementation: short-lived access tokens with rotating, revocable refresh tokens, or carefully managed secure session cookies. Do not embed the existing session secret, database URI or payment secrets in the APK.

## Implementation sequence

1. Finalize JSON response shapes for books and authentication.
2. Add /api/v1 routes alongside existing EJS routes.
3. Test API endpoints independently.
4. Add Retrofit DTOs, API service, repository and ViewModel to this Android app.
5. Replace demo books with live API data.
6. Add sign-in, secure token storage, wishlist and cart.
7. Add selling, academic finder, nearby search and payments after their API contracts are tested.
