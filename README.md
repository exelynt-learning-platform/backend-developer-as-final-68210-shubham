# Secure RESTful API for Resource Booking

[![Java Version](https://img.shields.io/badge/Java-17-orange.svg)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5.14-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Security](https://img.shields.io/badge/Security-JWT%20%2B%20Spring%20Security-blue.svg)](https://spring.io/projects/spring-security)
[![Database](https://img.shields.io/badge/Database-MySQL-blue)](https://www.mysql.com/)

A production-ready, secure RESTful API built with **Spring Boot 3.5.14**, **Java 17**, and **Spring Security with JWT Authentication**. This backend application provides a full-featured Resource Booking system supporting dynamic resource management, automated user authentication, fine-grained Role-Based Access Control (RBAC), multi-criteria reservation filtering, pagination, and sorting.

---

## Table of Contents
1. [Key Features](#key-features)
2. [Technology Stack & Dependencies](#technology-stack--dependencies)
3. [Project Architecture & Package Structure](#project-architecture--package-structure)
4. [Role-Based Access Control (RBAC) Matrix](#role-based-access-control-rbac-matrix)
5. [Prerequisites](#prerequisites)
6. [Database Setup & Seed Accounts](#database-setup--seed-accounts)
7. [Environment Configuration](#environment-configuration)
8. [Build & Execution Guide](#build--execution-guide)
9. [API Reference & Workflow](#api-reference--workflow)
10. [Filtering, Pagination & Sorting](#filtering-pagination--sorting)
11. [Swagger / OpenAPI Documentation](#swagger--openapi-documentation)
12. [Error & Exception Handling](#error--exception-handling)

---

## Key Features

- **JWT Authentication & Security:** Secure stateless JWT authentication using HMAC-SHA256 (`io.jsonwebtoken:jjwt`).
- **User Registration & Login:** Public `/auth/signup` and `/auth/login` endpoints returning JWT Bearer tokens.
- **Role-Based Access Control (RBAC):** Strict segregation between `ADMIN` and `USER` roles enforced via `@PreAuthorize` and Spring Security HTTP security filter chains.
- **Resource Management (CRUD):**
    - Full CRUD operations for `ADMIN` (Rooms, Vehicles, Equipment).
    - Read-only lookup capabilities for `USER`.
- **Reservation Lifecycle:**
    - Reservations created by authenticated `USER` or `ADMIN`.
    - Identity auto-bound directly from the verified JWT claim (never accepted from request payload).
    - Status management: `PENDING`, `CONFIRMED`, `CANCELLED`.
    - Precise monetary calculations using `BigDecimal` (10, 2 scale).
- **Advanced Dynamic Filtering & Pagination:**
    - Filter reservations by `status`, `minPrice`, and `maxPrice`.
    - Full support for `page`, `size`, and flexible multi-field `sort`.
    - Data isolation: Regular users can only access their own reservations, while administrators can query all reservations across the platform.
- **Database Seeding:** Automatically creates default administrator and regular user accounts on startup.
- **API Documentation:** Interactive OpenAPI 3 / Swagger UI interface for live endpoint testing.

---

## Technology Stack & Dependencies

| Layer / Aspect | Technology / Library | Version |
| :--- | :--- | :--- |
| **Language** | Java Development Kit (JDK) | `17` |
| **Framework** | Spring Boot | `3.5.14` |
| **Security** | Spring Security, JJWT (`jjwt-api`, `jjwt-impl`, `jjwt-jackson`) | `0.12.6` |
| **Database & ORM** | MySQL, Spring Data JPA / Hibernate | `8.0+` |
| **Validation** | Jakarta Bean Validation (`spring-boot-starter-validation`) | Integrated |
| **API Docs** | Springdoc OpenAPI UI (`springdoc-openapi-starter-webmvc-ui`) | `2.6.0` |
| **Build Tool** | Apache Maven | `3.8+` |
| **Utilities** | Project Lombok | Integrated |

---

## Project Architecture & Package Structure

The project follows a standard layered architecture adhering to Spring Boot best practices.

```
com.bookingapi / com.booking-api
│
├── config/
│   ├── DataInitializer.java          # Database seeder for default ADMIN and USER
    ├── SecurityConfig.java           # Spring Security filter chain & password encoders
│   └── OpenApiConfig.java            # Swagger / OpenAPI Security scheme setup
│
├── controller/
│   ├── AuthController.java           # Authentication endpoints (/auth/signup, /auth/login)
│   ├── ResourceController.java       # Resource CRUD endpoints (/resources)
│   └── ReservationController.java    # Reservation management endpoints (/reservations)
│
├── dto/
│   ├── AuthResponse.java             # JWT token payload response
│   ├── ErrorResponse.java            # Standardized API error payload
│   ├── LoginRequest.java             # Authentication request body
│   ├── ReservationRequest.java       # Reservation creation payload
│   ├── ReservationResponse.java      # Reservation detailed payload
│   ├── ReservationStatusUpdateRequest.java # Status update payload
│   ├── ResourceRequest.java          # Resource creation/update payload
│   ├── ResourceResponse.java         # Resource detailed payload
│   └── SignupRequest.java            # User signup request body
│
├── entity/
│   ├── Reservation.java              # Reservation JPA Entity
│   ├── ReservationStatus.java        # Enum (PENDING, CONFIRMED, CANCELLED)
│   ├── Resource.java                 # Resource JPA Entity
│   ├── Role.java                     # Enum (ADMIN, USER)
│   └── User.java                     # User JPA Entity
│
├── exception/
│   ├── BadRequestException.java      # 400 Custom Exception
│   ├── GlobalExceptionHandler.java   # @RestControllerAdvice handling global exceptions
│   ├── ResourceNotFoundException.java# 404 Custom Exception
│   └── UnauthorizedException.java    # 401/403 Custom Exception
│
├── repository/
│   ├── ReservationRepository.java    # JPA & Specification repository for Reservation
│   ├── ResourceRepository.java       # JPA repository for Resource
│   └── UserRepository.java           # JPA repository for User
│
├── security/
│   ├── CustomUserDetailsService.java # Integrates DB users with Spring Security
│   ├── JwtAuthenticationFilter.java  # Custom per-request JWT Filter
│   └── JwtUtils.java                 # Token generation, parsing, and validation
│
├── service/
│   ├── impl
│      ├── AuthServiceImpl.java
│      ├── ReservationServiceImpl.java
│      ├── ResourceServiceImpl.java
│   ├── AuthService.java              # User registration and token logic
│   ├── ReservationService.java       # Reservation business logic & specification queries
│   └── ResourceService.java          # Resource business logic
│
└── BookingApplication.java           # Main Application Entry Point
```

---

## Role-Based Access Control (RBAC) Matrix

| Endpoint | Method | Allowed Roles | Description |
| :--- | :--- | :--- | :--- |
| `/auth/signup` | `POST` | Public | Register a new user (`USER` or `ADMIN`) |
| `/auth/login` | `POST` | Public | Authenticate user and obtain JWT token |
| `/v3/api-docs/**` | `GET` | Public | OpenAPI specification endpoints |
| `/swagger-ui/**` | `GET` | Public | Interactive API documentation |
| `/resources` | `GET` | `USER`, `ADMIN` | List all available resources (Paginated) |
| `/resources/{id}` | `GET` | `USER`, `ADMIN` | Get specific resource details by ID |
| `/resources` | `POST` | `ADMIN` | Create a new bookable resource |
| `/resources/{id}` | `PUT` | `ADMIN` | Update resource details |
| `/resources/{id}` | `DELETE` | `ADMIN` | Delete a resource |
| `/reservations` | `POST` | `USER`, `ADMIN` | Create reservation (User ID extracted from JWT) |
| `/reservations` | `GET` | `USER`, `ADMIN` | View reservations (Filtered/Paginated; User views self, Admin views all) |
| `/reservations/{id}` | `GET` | `USER`, `ADMIN` | View reservation details (Owner or Admin only) |
| `/reservations/{id}/status` | `PUT` | `ADMIN` | Update reservation status (`PENDING`, `CONFIRMED`, `CANCELLED`) |
| `/reservations/{id}` | `DELETE` | `ADMIN` | Delete/Cancel reservation permanently |

---

## Prerequisites

Before building and running the application, ensure you have installed:
- **Java Development Kit (JDK) 17** or higher.
- **Apache Maven 3.8+**.
- **MySQL Server 8.0+** running on `localhost:3306` (or configurable host).

---

## Database Setup & Seed Accounts

### 1. Database Creation
The application defaults to creating the database `booking_db` automatically if it does not exist (`createDatabaseIfNotExist=true`). Alternatively, execute manually in MySQL:

```sql
CREATE DATABASE IF NOT EXISTS booking_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

### 2. Automatic Seed Accounts
Upon launch, `DataInitializer` populates the database with default accounts if they are not already present:

| Account Type | Username  | Password     | Assigned Role |
| :--- |:----------|:-------------| :--- |
| Administrator | `admin`   | `admin123`   | `ROLE_ADMIN` |
| Standard User | `Shubham` | `Shubham123` | `ROLE_USER` |

---

## Environment Configuration

Configuration variables can be customized in `src/main/resources/application.yml` or overridden via environment variables:

```yaml
server:
  port: 8080

spring:
  datasource:
    url: ${DB_URL}
    username: ${DB_USERNAME}
    password: ${DB_PASSWORD}
    driver-class-name: com.mysql.cj.jdbc.Driver
  jpa:
    hibernate:
      ddl-auto: update
    show-sql: true
    properties:
      hibernate:
        format_sql: true
        dialect: org.hibernate.dialect.MySQLDialect

jwt:
  secret: ${JWT_SECRET:9a8b7c6d5e4f3a2b1c0d9e8f7a6b5c4d3e2f1a0b9c8d7e6f5a4b3c2d1e0f9a8b}
  expiration-ms: ${JWT_EXPIRATION_MS:86400000}
```

### Supported Environment Variables
- `DB_URL`: JDBC Database Connection String.
- `DB_USERNAME`: MySQL user name.
- `DB_PASSWORD`: MySQL user password.
- `JWT_SECRET`: 256-bit Secret Key for signing JWT tokens.
- `JWT_EXPIRATION_MS`: JWT Expiration time in milliseconds (default: 86400000 ms = 24h).

---

## Build & Execution Guide

### Step 1: Clone the Repository
```bash
git clone https://github.com/shubhambabar-dev/resource-booking-system-api.git
cd booking-api
```

### Step 2: Configure Environment Variables (Optional)
On Linux/macOS:
```bash
export DB_USERNAME=root
export DB_PASSWORD=yourpassword
export JWT_SECRET=your_custom_secure_256_bit_secret_key_string_here
```

On Windows (Command Prompt):
```cmd
set DB_USERNAME=root
set DB_PASSWORD=yourpassword
set JWT_SECRET=your_custom_secure_256_bit_secret_key_string_here
```

### Step 3: Build the Project
Compile the code, run tests, and package into an executable JAR:
```bash
mvn clean package
```

### Step 4: Run the Application
Run via Maven Spring Boot plugin:
```bash
mvn spring-boot:run
```
Or execute the packaged JAR directly:
```bash
java -jar target/booking-api-1.0.0.jar
```

---

## API Reference & Workflow

### 1. User Registration & Authentication

#### **Endpoint:** `POST /auth/signup`
**Request Body:**
```json
{
  "username": "john_doe",
  "password": "securepassword123",
  "role": "USER"
}
```

**Response (201 Created):**
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJqb2huX2RvZSIsImlhdCI6MTY5...",
  "type": "Bearer",
  "username": "john_doe",
  "role": "USER"
}
```

#### **Endpoint:** `POST /auth/login`
**Request Body:**
```json
{
  "username": "admin",
  "password": "admin123"
}
```

**Response (200 OK):**
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJhZG1pbiIsImlhdCI6MTY5...",
  "type": "Bearer",
  "username": "admin",
  "role": "ADMIN"
}
```

---

### 2. Managing Resources (`ADMIN` only for mutations)

#### **Endpoint:** `POST /resources`
*Requires `Authorization: Bearer <ADMIN_JWT_TOKEN>`*

**Request Body:**
```json
{
  "name": "Conference Room A",
  "type": "Room",
  "description": "Equipped with 4K projector, whiteboards, and seating for 12.",
  "available": true
}
```

**Response (201 Created):**
```json
{
  "id": 1,
  "name": "Conference Room A",
  "type": "Room",
  "description": "Equipped with 4K projector, whiteboards, and seating for 12.",
  "available": true
}
```

---

### 3. Creating Reservations

#### **Endpoint:** `POST /reservations`
*Requires `Authorization: Bearer <USER_OR_ADMIN_JWT_TOKEN>`*
*(Note: User identity is extracted directly from the authentication header)*

**Request Body:**
```json
{
  "resourceId": 1,
  "startTime": "2026-09-01T09:00:00",
  "endTime": "2026-09-01T11:00:00",
  "totalPrice": 150.00
}
```

**Response (201 Created):**
```json
{
  "id": 1,
  "userId": 2,
  "username": "user",
  "resourceId": 1,
  "resourceName": "Conference Room A",
  "startTime": "2026-09-01T09:00:00",
  "endTime": "2026-09-01T11:00:00",
  "totalPrice": 150.00,
  "status": "PENDING"
}
```

---

### 4. Updating Reservation Status (`ADMIN` only)

#### **Endpoint:** `PUT /reservations/1/status`
*Requires `Authorization: Bearer <ADMIN_JWT_TOKEN>`*

**Request Body:**
```json
{
  "status": "CONFIRMED"
}
```

**Response (200 OK):**
```json
{
  "id": 1,
  "userId": 2,
  "username": "user",
  "resourceId": 1,
  "resourceName": "Conference Room A",
  "startTime": "2026-09-01T09:00:00",
  "endTime": "2026-09-01T11:00:00",
  "totalPrice": 150.00,
  "status": "CONFIRMED"
}
```

---

## Filtering, Pagination & Sorting

The `GET /reservations` endpoint supports full dynamic criteria filtering, multi-field sorting, and page-based pagination.

### Query Parameters

| Parameter | Type | Default | Description |
| :--- | :--- | :--- | :--- |
| `status` | Enum (`PENDING`, `CONFIRMED`, `CANCELLED`) | *Optional* | Filter by reservation status |
| `minPrice` | Decimal | *Optional* | Filter by minimum total price |
| `maxPrice` | Decimal | *Optional* | Filter by maximum total price |
| `page` | Integer | `0` | Page index (0-based) |
| `size` | Integer | `10` | Number of items per page |
| `sort` | String | `id,asc` | Field name and direction (`fieldName,asc|desc`) |

### Example Queries

1. **Filter PENDING reservations priced between $100 and $500 sorted by totalPrice descending:**
   ```
   GET /reservations?status=PENDING&minPrice=100.00&maxPrice=500.00&page=0&size=5&sort=totalPrice,desc
   ```

2. **Sort by start time ascending:**
   ```
   GET /reservations?page=0&size=10&sort=startTime,asc
   ```

---

## Swagger / OpenAPI Documentation

Interactive documentation is integrated using Springdoc OpenAPI. Access the endpoints while the server is running:

- **Swagger UI Interactive Explorer:** [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
- **OpenAPI 3 JSON Spec:** [http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs)

### Authorizing Requests in Swagger UI
1. Click the **Authorize** button in the top right corner of Swagger UI.
2. Enter your JWT token in the value box (e.g. `eyJhbGciOiJIUzI1NiJ9...`).
3. Click **Authorize** and close the modal. All subsequent requests executed through Swagger will include the authorization header.

---

## Error & Exception Handling

The application provides standardized JSON responses for invalid requests, missing resources, and authorization failures.

### Error Response Format
```json
{
  "status": 400,
  "message": "Validation failed",
  "timestamp": "2026-08-27T16:12:05",
  "errors": {
    "totalPrice": "Total price must be greater than 0",
    "resourceId": "Resource ID is required"
  }
}
```

### HTTP Status Codes
- `200 OK` - Request succeeded.
- `201 Created` - Resource created successfully.
- `204 No Content` - Resource deleted successfully.
- `400 Bad Request` - Input validation failure or business rule violation.
- `401 Unauthorized` - Authentication required or invalid/expired JWT token.
- `403 Forbidden` - User lacks required roles/permissions.
- `404 Not Found` - Requested entity does not exist.
- `500 Internal Server Error` - Unexpected server error.
