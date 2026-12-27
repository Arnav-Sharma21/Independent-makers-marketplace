# Independent Makers Marketplace (Lab 02)

Spring Boot REST API for the **Independent Makers Marketplace**, built around two persisted modules — `SellerProfile` and `Product` — with strict DTO boundaries, JPA relationships backed by PostgreSQL, case-insensitive tag search, and full vs. partial update semantics.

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
│   ├── SellerProfileController.java      # /api/profiles
│   └── ProductController.java            # /api/listings
├── service
│   ├── SellerProfileService.java
│   ├── ProductService.java
│   └── InputNormalizer.java
├── dto
│   ├── SellerProfileCreateRequest.java
│   ├── SellerProfileReplaceRequest.java
│   ├── SellerProfilePatchRequest.java
│   ├── SellerProfileResponse.java
│   ├── ProductCreateRequest.java
│   ├── ProductReplaceRequest.java
│   ├── ProductPatchRequest.java
│   └── ProductResponse.java
├── repository
│   ├── SellerProfileRepository.java
│   └── ProductRepository.java
└── entity
    ├── SellerProfile.java
    └── Product.java
```

Entities remain strictly inside the persistence and service layers (`spring.jpa.open-in-view=false`). Controllers only accept request DTOs and return response DTOs.

---

## 2. Database & Setup Instructions

### Prerequisites
- Java 21
- PostgreSQL 15+ (tested on PostgreSQL 18.7)
- Included Maven Wrapper (`./mvnw`)

### Database Setup

Create the role and databases (development and test):

```sql
CREATE USER makers_user WITH PASSWORD 'makers_pass';
CREATE DATABASE independent_makers_marketplace OWNER makers_user;
CREATE DATABASE independent_makers_marketplace_test OWNER makers_user;
```

### Configuration

`src/main/resources/application.properties` uses environment-variable overrides with local PostgreSQL defaults:

| Property | Env Var | Default |
|---|---|---|
| `spring.datasource.url` | `DB_URL` | `jdbc:postgresql://localhost:5432/independent_makers_marketplace` |
| `spring.datasource.username` | `DB_USERNAME` | `makers_user` |
| `spring.datasource.password` | `DB_PASSWORD` | `makers_pass` |
| `server.port` | `SERVER_PORT` | `8080` |

### Relational Tables Created by JPA

- `seller_profiles` (`id` identity PK, `shop_name`, unique `email`, `description`)
- `seller_profile_categories` (`seller_profile_id` FK -> `seller_profiles.id`, `category`)
- `products` (`id` identity PK, `name`, `description`, `seller_id` FK -> `seller_profiles.id`)
- `product_category_tags` (`product_id` FK -> `products.id`, `tag`)

### Run Locally

```bash
./mvnw spring-boot:run
```

### Run Automated Tests

```bash
./mvnw test
```

---

## 3. DTO & Update Semantics Decisions

1. **Separate Operation DTOs:** Both `SellerProfile` and `Product` use dedicated `CreateRequest`, `ReplaceRequest`, `PatchRequest`, and `Response` DTOs in `edu.sst.independentmakersmarketplace.dto`. Generated `id` values are never accepted on write payloads and are always preserved during `PUT` and `PATCH`.
2. **Owner Representation (`sellerId`):** `Product` persists a `@ManyToOne(optional = false)` relationship (`owner`) mapped to column `seller_id`. DTOs expose `sellerId` (while `/api/listings/by-owner/{ownerId}` queries `findByOwner_Id` after verifying the profile exists).
3. **Email Normalization & Uniqueness:** Contact emails are trimmed and lowercased on write, checked via `findByEmailIgnoreCase`, and guarded by a database `UNIQUE` constraint (`uk_seller_profiles_email`). Duplicate emails return `409 Conflict` (while allowing a profile to keep its own email on `PUT`/`PATCH`).
4. **Tag Normalization & Search:** Tags/categories are trimmed, validated non-blank, and deduplicated case-insensitively on write. Search endpoints use bound JPQL parameters (`SELECT DISTINCT ... WHERE LOWER(t) = LOWER(:tag)`) so complete tags match case-insensitively and each record is returned once.
5. **Explicit `null` Handling in `PATCH` vs. `PUT`:**
   - **`PUT` (Full Replacement):** Replaces the full editable state. Required fields (`shopName`, `email`, `makerCategories`, `name`, `categoryTags`, `sellerId`) must be non-null and valid. Omitting optional `description` (or sending `null`) resets `description` to `null`.
   - **`PATCH` (Partial Update with Presence Tracking):** `SellerProfilePatchRequest` and `ProductPatchRequest` record whether each JSON key was actually present in the request payload:
     - **Omitted field:** Preserves the existing database value untouched.
     - **Explicit `null` on required fields** (`shopName`, `email`, `makerCategories`, `name`, `categoryTags`, `sellerId`): Rejected with **`400 Bad Request`**, leaving the stored record unchanged.
     - **Explicit `null` on optional `description`:** Explicitly clears `description` to `null` (whereas whitespace-only `"   "` is rejected with `400 Bad Request`).
6. **Lab 02 Scope Boundary:** Authentication, pagination, and a global `@RestControllerAdvice` error handler are intentionally omitted per Lab 02 instructions; HTTP `400`, `404`, and `409` responses are produced cleanly via `@Valid` and `ResponseStatusException`.

---

## 4. API Endpoints & Examples

### Seller Profiles (`/api/profiles`)

| Method | Path | Controller Method | Status Codes |
|---|---|---|---|
| `POST` | `/api/profiles` | `create` | `201`, `400`, `409` |
| `GET` | `/api/profiles` | `findAll` | `200` |
| `GET` | `/api/profiles/{id}` | `findById` | `200`, `404` |
| `PUT` | `/api/profiles/{id}` | `replace` | `200`, `400`, `404`, `409` |
| `PATCH` | `/api/profiles/{id}` | `patch` | `200`, `400`, `404`, `409` |
| `GET` | `/api/profiles/search?tag=...` | `searchByTag` | `200`, `400` |

### Product Listings (`/api/listings`)

| Method | Path | Controller Method | Status Codes |
|---|---|---|---|
| `POST` | `/api/listings` | `create` | `201`, `400`, `404` |
| `GET` | `/api/listings` | `findAll` | `200` |
| `GET` | `/api/listings/{id}` | `findById` | `200`, `404` |
| `PUT` | `/api/listings/{id}` | `replace` | `200`, `400`, `404` |
| `PATCH` | `/api/listings/{id}` | `patch` | `200`, `400`, `404` |
| `GET` | `/api/listings/search?tag=...` | `searchByTag` | `200`, `400` |
| `GET` | `/api/listings/by-owner/{ownerId}` | `findByOwnerId` | `200`, `404` |

### Sample Walkthrough (`curl`)

```bash
# 1. Create SellerProfile (201 Created)
curl -i -X POST http://localhost:8080/api/profiles \
  -H "Content-Type: application/json" \
  -d '{
    "shopName": "Clay Studio",
    "email": "clay@example.test",
    "description": "Makes ceramic kitchenware",
    "makerCategories": ["ceramics"]
  }'

# 2. Create Product under that profile (201 Created)
curl -i -X POST http://localhost:8080/api/listings \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Glazed tea mug",
    "description": "Handmade blue stoneware mug",
    "categoryTags": ["drinkware"],
    "sellerId": 1
  }'

# 3. Case-insensitive tag search (200 OK)
curl -i "http://localhost:8080/api/profiles/search?tag=CeRaMiCs"
curl -i "http://localhost:8080/api/listings/search?tag=DRINKWARE"

# 4. Retrieve listings by owner (200 OK; 404 if owner does not exist)
curl -i http://localhost:8080/api/listings/by-owner/1

# 5. PATCH single field (preserves email, description, makerCategories)
curl -i -X PATCH http://localhost:8080/api/profiles/1 \
  -H "Content-Type: application/json" \
  -d '{"shopName": "Clay Studio Co."}'

# 6. PATCH explicit null: clears optional description (200) vs rejects required field (400)
curl -i -X PATCH http://localhost:8080/api/listings/1 \
  -H "Content-Type: application/json" \
  -d '{"description": null}'

curl -i -X PATCH http://localhost:8080/api/listings/1 \
  -H "Content-Type: application/json" \
  -d '{"name": null}'
```

---

## 5. Postman Collection

Import [`postman/Independent-Makers-Marketplace-Lab02.postman_collection.json`](postman/Independent-Makers-Marketplace-Lab02.postman_collection.json) into Postman. It includes all CRUD, search, owner-lookup, PATCH explicit-`null`, and `400`/`404`/`409` verification requests.

---

## 6. Verification Results

- **Automated Test Suite (`./mvnw -o test`):**
  - `MarketplaceApiIntegrationTest`: 5 passed, 0 failed (covers sample walkthrough, mixed-case & complete-tag search, empty lists/searches, `PUT` vs `PATCH` preservation, explicit `null` handling, `409` email conflicts, `404` missing records/owners, `400` validation & malformed payloads).
  - `MarketplaceRepositoryTest`: 1 passed, 0 failed (verifies `findByEmailIgnoreCase`, `findDistinctByTag`, and `findByOwner_Id` directly against PostgreSQL).
- **Live PostgreSQL + Restart Persistence Verification:**
  - Created `Clay Studio` (`201`) and `Glazed tea mug` (`201`), verified mixed-case tag searches (`CeRaMiCs`, `DRINKWARE`) and `/api/listings/by-owner/1` (`200`).
  - Stopped and restarted the Spring Boot process; re-queried `GET /api/profiles` and `GET /api/listings` and confirmed persisted DTO records survived restart.
  - Verified live `PATCH` single-field update (`200`), `PATCH` explicit `null` on `description` (`200`) vs `name` (`400`), `PUT` full replace (`200`), `409` duplicate email, `404` unknown owner & missing profile, `200 []` non-matching tag search, and `400` invalid input.
