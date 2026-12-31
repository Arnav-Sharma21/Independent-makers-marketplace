# Independent Makers Marketplace (Lab 03)

Spring Boot REST API for the **Independent Makers Marketplace**, extending Lab 02 with Jakarta Bean Validation, database-backed pagination across all collection endpoints, custom domain exceptions, and centralized error handling via `@RestControllerAdvice`.

- **Application Name:** `Independent Makers Marketplace`
- **Base Package:** `edu.sst.independentmakersmarketplace`
- **Entry Point:** `edu.sst.independentmakersmarketplace.IndependentMakersMarketplaceApplication`
- **Stack:** Java 21, Spring Boot 4.1.2, Spring Data JPA (Hibernate), Jakarta Bean Validation, PostgreSQL

---

## 1. Architecture & Package Layout

```text
edu.sst.independentmakersmarketplace
├── IndependentMakersMarketplaceApplication.java
├── controller
│   ├── SellerProfileController.java      # /api/profiles (@Validated)
│   └── ProductController.java            # /api/listings (@Validated)
├── service
│   ├── SellerProfileService.java
│   ├── ProductService.java
│   └── InputNormalizer.java
├── dto
│   ├── SellerProfileCreateRequest.java
│   ├── SellerProfileReplaceRequest.java
│   ├── SellerProfilePatchRequest.java
│   ├── SellerProfileResponse.java
│   ├── SellerProfilePageResponse.java
│   ├── ProductCreateRequest.java
│   ├── ProductReplaceRequest.java
│   ├── ProductPatchRequest.java
│   ├── ProductResponse.java
│   ├── ProductPageResponse.java
│   └── ErrorResponse.java
├── exception
│   ├── SellerProfileNotFoundException.java
│   ├── ProductNotFoundException.java
│   ├── DuplicateSellerProfileEmailException.java
│   ├── InvalidRequestException.java
│   └── GlobalExceptionHandler.java
├── repository
│   ├── SellerProfileRepository.java
│   └── ProductRepository.java
└── entity
    ├── SellerProfile.java
    └── Product.java
```

---

## 2. Database & Setup Instructions

### Prerequisites
- Java 21
- PostgreSQL 15+ (tested on PostgreSQL 18.7)
- Included Maven Wrapper (`./mvnw`)

### Database Setup

```sql
CREATE USER makers_user WITH PASSWORD 'makers_pass';
CREATE DATABASE independent_makers_marketplace OWNER makers_user;
CREATE DATABASE independent_makers_marketplace_test OWNER makers_user;
```

### Configuration

`src/main/resources/application.properties` supports environment-variable overrides:

| Property | Env Var | Default |
|---|---|---|
| `spring.datasource.url` | `DB_URL` | `jdbc:postgresql://localhost:5432/independent_makers_marketplace` |
| `spring.datasource.username` | `DB_USERNAME` | `makers_user` |
| `spring.datasource.password` | `DB_PASSWORD` | `makers_pass` |
| `server.port` | `SERVER_PORT` | `8080` |

### Run & Test

```bash
# Run locally
./mvnw spring-boot:run

# Run full test suite
./mvnw test
```

---

## 3. Validation Rules & PATCH Semantics

All string values are trimmed before length checks are evaluated:

| Field | Rule |
|---|---|
| `shopName` / `name` | Required, nonblank; **2 to 100** characters after trimming |
| `email` | Required, valid email format; at most **254** characters |
| `description` | Required, nonblank; **5 to 1000** characters after trimming |
| `makerCategories` / `categoryTags` | Array required; **0 to 10** tags, each nonblank and **1 to 40** characters after trimming |
| `sellerId` | Required on create/replace; **positive integer** |
| Path `id` / `ownerId` | **Positive integer** (`0`, negative, non-numeric → `400`) |
| Search `tag` | Required, nonblank; **1 to 40** characters after trimming |
| Query `page` / `size` | `page`: default `0`, min `0`; `size`: default `10`, range `1` to `100` |

**PATCH Behavior:**
- **Omitted fields** remain unchanged.
- **Empty `{}` body** is a valid no-op (`200 OK`).
- **Explicit `null`** on any required field (`shopName`, `email`, `description`, `makerCategories`, `name`, `categoryTags`, `sellerId`) returns **`400 Bad Request`** without modifying stored data.
- **Empty array `[]`** on `makerCategories` or `categoryTags` is allowed and clears all tags.

---

## 4. Pagination Format

All five collection routes return `SellerProfilePageResponse` or `ProductPageResponse` (sorted consistently by generated `id` ascending, paginated in PostgreSQL with distinct count queries for tag searches):

```json
{
  "content": [],
  "page": 0,
  "size": 10,
  "totalElements": 0,
  "totalPages": 0,
  "first": true,
  "last": true
}
```

- When there are **no matches**, `totalElements` is `0`, `totalPages` is `0`, and **both `first` and `last` are `true`** regardless of requested page index.
- Out-of-range pages for non-empty result sets return `200 OK` with empty `content` and accurate `totalElements`/`totalPages`.
- A syntactically valid `ownerId` that does not exist returns **`404 Not Found`** (not an empty page).

---

## 5. Error Response Format (`GlobalExceptionHandler`)

Every error returns `ErrorResponse`:

```json
{
  "status": 400,
  "message": "Validation failed",
  "path": "/api/profiles",
  "errors": {
    "shopName": "shopName must be between 2 and 100 characters after trimming"
  }
}
```

- `404` — `SellerProfileNotFoundException`, `ProductNotFoundException`, `NoResourceFoundException`
- `409` — `DuplicateSellerProfileEmailException`
- `400` — `InvalidRequestException`, `MethodArgumentNotValidException`, `ConstraintViolationException`, `HandlerMethodValidationException`, unreadable JSON, wrong parameter type, missing required query parameter/path variable
- `405` / `415` / `406` — preserved via specific framework handlers
- `500` — `catchAll` logs the cause server-side and returns `"Internal server error"` with `{}` (no internal details leaked)

---

## 6. Endpoints

### Seller Profiles (`/api/profiles`)

| Method | Path | Method Name | Return Type |
|---|---|---|---|
| `POST` | `/api/profiles` | `create` | `SellerProfileResponse` (`201`) |
| `GET` | `/api/profiles?page=0&size=10` | `findAll` | `SellerProfilePageResponse` (`200`) |
| `GET` | `/api/profiles/{id}` | `findById` | `SellerProfileResponse` (`200`) |
| `PUT` | `/api/profiles/{id}` | `replace` | `SellerProfileResponse` (`200`) |
| `PATCH` | `/api/profiles/{id}` | `patch` | `SellerProfileResponse` (`200`) |
| `GET` | `/api/profiles/search?tag=...&page=0&size=10` | `searchByTag` | `SellerProfilePageResponse` (`200`) |

### Product Listings (`/api/listings`)

| Method | Path | Method Name | Return Type |
|---|---|---|---|
| `POST` | `/api/listings` | `create` | `ProductResponse` (`201`) |
| `GET` | `/api/listings?page=0&size=10` | `findAll` | `ProductPageResponse` (`200`) |
| `GET` | `/api/listings/{id}` | `findById` | `ProductResponse` (`200`) |
| `PUT` | `/api/listings/{id}` | `replace` | `ProductResponse` (`200`) |
| `PATCH` | `/api/listings/{id}` | `patch` | `ProductResponse` (`200`) |
| `GET` | `/api/listings/search?tag=...&page=0&size=10` | `searchByTag` | `ProductPageResponse` (`200`) |
| `GET` | `/api/listings/by-owner/{ownerId}?page=0&size=10` | `findByOwnerId` | `ProductPageResponse` (`200`) |

---

## 7. Postman Collection

Import [`postman/Independent-Makers-Marketplace-Lab03.postman_collection.json`](postman/Independent-Makers-Marketplace-Lab03.postman_collection.json) for requests covering CRUD, pagination, tag search, owner lookups, empty/out-of-range pages, validation failures, duplicate email (`409`), missing resources (`404`), malformed requests (`400`), and framework errors (`405`/`415`).

---

## 8. Verification Results

- **Automated Test Suite (`./mvnw -o test`):** `Tests run: 7, Failures: 0, Errors: 0, Skipped: 0` against PostgreSQL 18.7 (`independent_makers_marketplace_test`):
  - `MarketplaceApiIntegrationTest`: 5 passed (walkthrough, all 5 paginated routes, out-of-range & empty `first`/`last` flags, trimmed field validation, `[]` tag clearing, empty PATCH no-op, explicit `null` rejection, `409`/`404`/`400`/`405`/`415`)
  - `GlobalExceptionHandlerTest`: 1 passed (simulated unexpected `IllegalStateException` → safe `500` `"Internal server error"` with `{}` and server-side log)
  - `MarketplaceRepositoryTest`: 1 passed (paged `findAll`, `findByEmailIgnoreCase`, `findDistinctByTag` with distinct counts, `findByOwner_Id`)
- **Live Server Verification:** Verified all 5 paginated endpoints, `404` unknown owner, `400` invalid ID/paging/trimmed fields/missing `tag`/explicit `null`, `409` duplicate email, `200` empty `{}` PATCH, `200` `[]` tag clearing & restore, `405` `DELETE`, and `415` `text/plain` against PostgreSQL.
