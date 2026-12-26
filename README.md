# Home Repair Service Hub

A Spring Boot REST API connecting homeowners with local repair services. Supports customer profiles and repair request listings with validation, pagination, and PostgreSQL persistence.

## Tech Stack

- Java 17
- Spring Boot 4.1.2 (Web MVC, Data JPA / Hibernate, Bean Validation)
- PostgreSQL

## Getting Started

1. **Create the database:**
   ```sql
   CREATE DATABASE homerepairservicehub;
   ```

2. **Configure environment variables:**
   Copy `.env.example` to `.env` and fill in your PostgreSQL credentials (`.env` is gitignored):
   ```properties
   DB_URL=jdbc:postgresql://localhost:5432/homerepairservicehub
   DB_USERNAME=postgres
   DB_PASSWORD=<your_password>
   ```

3. **Run the server:**
   ```bash
   ./mvnw spring-boot:run
   ```
   On Windows PowerShell:
   ```powershell
   .\mvnw.cmd spring-boot:run
   ```

The API runs at `http://localhost:8080`.

## API Overview

Collection endpoints support `page` (default `0`, min `0`) and `size` (default `10`, range `1–100`), sorted by ID ascending.

### Customer Profiles — `/api/profiles`

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `POST` | `/api/profiles` | Create a customer profile |
| `GET` | `/api/profiles?page=0&size=10` | List profiles (paginated) |
| `GET` | `/api/profiles/{id}` | Get a profile by ID |
| `PUT` | `/api/profiles/{id}` | Replace a profile |
| `PATCH` | `/api/profiles/{id}` | Partially update a profile |
| `GET` | `/api/profiles/search?tag=...&page=0&size=10` | Search profiles by area tag (case-insensitive) |

### Repair Requests — `/api/listings`

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `POST` | `/api/listings` | Create a repair request |
| `GET` | `/api/listings?page=0&size=10` | List repair requests (paginated) |
| `GET` | `/api/listings/{id}` | Get a repair request by ID |
| `PUT` | `/api/listings/{id}` | Replace a repair request |
| `PATCH` | `/api/listings/{id}` | Partially update a repair request |
| `GET` | `/api/listings/search?tag=...&page=0&size=10` | Search listings by category tag (case-insensitive) |
| `GET` | `/api/listings/by-owner/{ownerId}?page=0&size=10` | List requests for a customer (paginated) |

> On `PATCH`, omitted fields remain unchanged, explicit `null` is rejected (`400`), `[]` clears tags, and `{}` is a no-op.

### Error Format

Errors return a consistent JSON structure:
```json
{
  "status": 400,
  "message": "Validation failed",
  "path": "/api/profiles",
  "errors": {
    "email": "email must be a valid email address"
  }
}
```

### Example Requests

Create a profile:
```json
POST /api/profiles
{
  "name": "Sam Patel",
  "email": "sam@example.test",
  "description": "Customer in North District",
  "areaTags": ["north-district"]
}
```

Create a repair request:
```json
POST /api/listings
{
  "title": "Leaking kitchen tap",
  "description": "Kitchen tap leaks at the base",
  "categoryTags": ["plumbing"],
  "ownerId": 1
}
```

## API Collection

Import [HomeRepairServiceHub_Lab02.postman_collection.json](HomeRepairServiceHub_Lab02.postman_collection.json) into Postman to try the endpoints.
