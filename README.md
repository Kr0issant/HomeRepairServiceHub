# Home Repair Service Hub — Lab 02

Spring Boot REST API for **Home Repair Service Hub** (`edu.sst.homerepairservicehub`). Lab 02 implements two persisted modules — `CustomerProfile` and `RepairRequest` — with DTO boundaries, Spring Data JPA repositories, and PostgreSQL persistence.

## Setup & Database

- **Stack:** Java 17, Spring Boot 4.1.2, Spring Data JPA / Hibernate, PostgreSQL
- **Database:** `homerepairservicehub`

1. Create the PostgreSQL database:
   ```sql
   CREATE DATABASE homerepairservicehub;
   ```
2. Copy `.env.example` to `.env` in the repository root (`.env` is gitignored) and set your PostgreSQL credentials:
   ```properties
   DB_URL=jdbc:postgresql://localhost:5432/homerepairservicehub
   DB_USERNAME=postgres
   DB_PASSWORD=<your_password>
   ```
3. Run the application:
   ```bash
   ./mvnw spring-boot:run
   ```
   (On Windows PowerShell: `.\mvnw.cmd spring-boot:run`)

## Endpoints

### Customer Profiles (`/api/profiles`)
| Method | Path | Service Method | Success Status |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/profiles` | `create` | `201 Created` |
| `GET` | `/api/profiles` | `findAll` | `200 OK` |
| `GET` | `/api/profiles/{id}` | `findById` | `200 OK` |
| `PUT` | `/api/profiles/{id}` | `replace` | `200 OK` |
| `PATCH` | `/api/profiles/{id}` | `patch` | `200 OK` |
| `GET` | `/api/profiles/search?tag={tag}` | `searchByTag` | `200 OK` |

### Repair Requests (`/api/listings`)
| Method | Path | Service Method | Success Status |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/listings` | `create` | `201 Created` |
| `GET` | `/api/listings` | `findAll` | `200 OK` |
| `GET` | `/api/listings/{id}` | `findById` | `200 OK` |
| `PUT` | `/api/listings/{id}` | `replace` | `200 OK` |
| `PATCH` | `/api/listings/{id}` | `patch` | `200 OK` |
| `GET` | `/api/listings/search?tag={tag}` | `searchByTag` | `200 OK` |
| `GET` | `/api/listings/by-owner/{ownerId}` | `findByOwnerId` | `200 OK` |

### Error Statuses
- `400 Bad Request` — Blank/missing required fields, invalid email format, blank tag values, or blank search query.
- `404 Not Found` — Missing profile, listing, or referenced owner.
- `409 Conflict` — Duplicate contact email (case-insensitive).
- Empty lists and searches return `200 OK` with `[]`.

## DTO Contracts & Update Rules

- **CustomerProfile DTOs:** `CustomerProfileCreateRequest`, `CustomerProfileReplaceRequest`, `CustomerProfilePatchRequest`, `CustomerProfileResponse`
  - Request fields: `name`, `email`, `description`, `areaTags` (`List<String>`). `id` is server-generated and excluded from write DTOs.
  - Response fields: `id`, `name`, `email`, `description`, `areaTags`.
- **RepairRequest DTOs:** `RepairRequestCreateRequest`, `RepairRequestReplaceRequest`, `RepairRequestPatchRequest`, `RepairRequestResponse`
  - Request fields: `title`, `description`, `categoryTags` (`List<String>`), `ownerId` (`Long`). `id` is server-generated and excluded from write DTOs.
  - Response fields: `id`, `title`, `description`, `categoryTags`, `ownerId`. The owning customer is represented by `ownerId` rather than a nested entity graph.
- **PUT vs PATCH semantics:**
  - `PUT` replaces the full editable state of the resource while preserving its generated `id`.
  - `PATCH` updates only non-null supplied fields. **Omitted and explicit `null` values are left unchanged** on the existing entity (so nullable clears are ignored). A non-null `areaTags` or `categoryTags` list replaces the existing tag list.
  - Duplicate tags (case-insensitive) are deduplicated on write, preserving first-seen casing.

## Sample Walkthrough

1. Create profile (`POST /api/profiles`):
   ```json
   {
     "name": "Sam Patel",
     "email": "sam@example.test",
     "description": "Customer in North District",
     "areaTags": ["north-district"]
   }
   ```
2. Create listing (`POST /api/listings`):
   ```json
   {
     "title": "Leaking kitchen tap",
     "description": "Kitchen tap leaks at the base",
     "categoryTags": ["plumbing"],
     "ownerId": 1
   }
   ```
3. Search and lookup:
   - `GET /api/profiles/search?tag=NoRtH-dIsTrIcT`
   - `GET /api/listings/search?tag=PlUmBiNg`
   - `GET /api/listings/by-owner/1`

## Verification Results

Verified end-to-end against local PostgreSQL 19.0 (`homerepairservicehub`):
- Compilation (`.\mvnw.cmd compile`) passed across 17 source files.
- `GET /api/profiles` initially returned `200 OK` with `[]`.
- `POST /api/profiles` (Sam Patel) returned `201 Created`; duplicate email (`SAM@example.test`) returned `409 Conflict`; invalid email and blank name returned `400 Bad Request`.
- `GET /api/profiles/{id}` returned `200 OK` (`404` for unknown ID).
- `GET /api/profiles/search?tag=NoRtH-dIsTrIcT` matched 1 profile; unknown tag returned `200 OK` with `[]`.
- `PUT /api/profiles/{id}` replaced editable fields and tags; `PATCH /api/profiles/{id}` with explicit `"name": null` kept `Sam Patel` unchanged while updating `description`.
- `POST /api/listings` (Leaking kitchen tap) returned `201 Created`; unknown owner returned `404 Not Found`; blank title returned `400 Bad Request`.
- `GET /api/listings/{id}` returned `200 OK` (`404` for unknown ID).
- `GET /api/listings/search?tag=PlUmBiNg` matched 1 listing; unknown tag returned `200 OK` with `[]`.
- `GET /api/listings/by-owner/{ownerId}` returned `200 OK` with 1 listing (`404` for unknown owner).
- `PUT` and `PATCH` on `/api/listings/{id}` verified full replacement and partial update preservation.
- Postman collection included at `HomeRepairServiceHub_Lab02.postman_collection.json`.
