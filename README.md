<p align="center">
  <h1 align="center">🎬 I-Cinema — Movie Ticket Booking Platform</h1>
  <p align="center">
    A production-grade <strong>Spring Boot REST API</strong> powering an end-to-end cinema ticket booking experience — from browsing movies, selecting seats, to secure card payments with JWT authentication.
  </p>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Java-8-orange?logo=java" alt="Java 8" />
  <img src="https://img.shields.io/badge/Spring_Boot-2.7.18-brightgreen?logo=spring-boot" alt="Spring Boot" />
  <img src="https://img.shields.io/badge/MySQL-8.x-blue?logo=mysql" alt="MySQL" />
  <img src="https://img.shields.io/badge/JWT-Auth-purple?logo=jsonwebtokens" alt="JWT" />
  <img src="https://img.shields.io/badge/Maven-Build-red?logo=apachemaven" alt="Maven" />
  <img src="https://img.shields.io/badge/License-MIT-yellow" alt="License" />
</p>

---

## 📑 Table of Contents

- [Overview](#-overview)
- [Key Features](#-key-features)
- [Tech Stack](#-tech-stack)
- [Architecture](#-architecture)
- [Database Schema](#-database-schema)
- [Getting Started](#-getting-started)
- [Configuration](#-configuration)
- [API Reference](#-api-reference)
- [Authentication](#-authentication)
- [Project Structure](#-project-structure)
- [User Stories Implemented](#-user-stories-implemented)
- [Contributing](#-contributing)
- [License](#-license)

---

## 🌟 Overview

**I-Cinema** is a backend REST API that simulates a real-world movie ticket booking platform (similar to BookMyShow / Paytm Movies). It covers the full lifecycle of a cinema booking:

1. **Browse & Search** movies by title, genre, language, or rating.
2. **View Showtimes** across multiple theatres, cities, and screens.
3. **Select Seats** from an interactive seat map with real-time availability.
4. **Calculate Pricing** including convenience fees, GST, and card-type discounts.
5. **Process Payments** with full card validation and booking confirmation.
6. **Rate & Review** movies after watching them.

All endpoints are **secured using JWT** (JSON Web Tokens) with BCrypt password hashing.

---

## ✨ Key Features

| Feature | Description |
|---------|-------------|
| 🎥 **Movie Catalog** | Browse all active movies with details like genre, language, censor rating, and user ratings |
| 🔍 **Smart Search & Filters** | Search by title (partial match), filter by genre, language, or minimum rating |
| 🏛️ **Multi-City Theatres** | 15 theatres across Chennai, Bangalore, Mumbai & Delhi with 31 screens |
| 📅 **Show Scheduling** | View showtimes grouped by theatre with date-based filtering |
| 💺 **Seat Map & Availability** | Visual seat layout with REGULAR & PREMIUM types, real-time AVAILABLE/BOOKED status |
| 💰 **Dynamic Pricing** | Seat-level pricing + ₹30 convenience fee/ticket + 18% GST |
| 💳 **Card Payment Processing** | Credit (10% discount) & Debit (5% discount) card support with full validation |
| 🔐 **JWT Authentication** | Stateless token-based auth with BCrypt password encoding |
| ⭐ **Movie Ratings** | 1–5 star rating system with dynamic average calculation & duplicate prevention |
| 📝 **Logging** | Log4j2 file-based logging for debugging and audit trails |

---

## 🛠 Tech Stack

| Layer | Technology |
|-------|-----------|
| **Language** | Java 8 |
| **Framework** | Spring Boot 2.7.18 |
| **Security** | Spring Security + JWT (jjwt 0.11.5) |
| **ORM** | Spring Data JPA / Hibernate |
| **Database** | MySQL 8.x |
| **Validation** | Spring Boot Starter Validation (JSR-380) |
| **Logging** | Log4j2 |
| **Build Tool** | Apache Maven |

---

## 🏗 Architecture

The application follows a classic **layered architecture**:

```
┌─────────────────────────────────────────────────────┐
│                    CLIENT (Postman / Frontend)       │
└───────────────────────┬─────────────────────────────┘
                        │ HTTP (REST)
┌───────────────────────▼─────────────────────────────┐
│              🔐 JWT Security Filter                  │
│         (JwtRequestFilter → SecurityConfig)          │
└───────────────────────┬─────────────────────────────┘
                        │
┌───────────────────────▼─────────────────────────────┐
│               📡 Controller Layer                    │
│   AuthController · MovieController                   │
│   ShowController · BookingController                 │
└───────────────────────┬─────────────────────────────┘
                        │
┌───────────────────────▼─────────────────────────────┐
│               ⚙️  Service Layer                      │
│   MovieService · ShowService · BookingService        │
│           (Interfaces + Impl)                        │
└───────────────────────┬─────────────────────────────┘
                        │
┌───────────────────────▼─────────────────────────────┐
│               💾 Repository Layer (JPA)              │
│   9 Spring Data Repositories                         │
└───────────────────────┬─────────────────────────────┘
                        │
┌───────────────────────▼─────────────────────────────┐
│               🗄️  MySQL Database                     │
│              12 Normalized Tables                    │
└─────────────────────────────────────────────────────┘
```

---

## 🗄 Database Schema

The application uses **12 normalized tables** with proper foreign key relationships:

```
┌──────────┐     ┌──────────────┐     ┌──────────┐
│  users   │────▶│ movie_ratings │◀────│  movies  │
└──────────┘     └──────────────┘     └──────────┘
     │                                      │
     │           ┌──────────┐               │
     │           │ theatres │               │
     │           └────┬─────┘               │
     │                │                     │
     │           ┌────▼─────┐               │
     │           │ screens  │               │
     │           └────┬─────┘               │
     │                │                     │
     │           ┌────▼─────┐          ┌────▼─────┐
     │           │  seats   │          │  shows   │
     │           └────┬─────┘          └────┬─────┘
     │                │                     │
     │           ┌────▼─────────────────────▼─────┐
     │           │       show_seat_status          │
     │           └────────────────────────────────-┘
     │
     ▼
┌──────────┐     ┌───────────────┐     ┌──────────┐
│ bookings │────▶│ booking_seats │     │ payments │
└──────────┘     └───────────────┘     └──────────┘
     │                                      ▲
     └──────────────────────────────────────┘
```

### Tables at a Glance

| Table | Purpose |
|-------|---------|
| `users` | Registered user accounts (BCrypt hashed passwords) |
| `movies` | Movie catalog with metadata and aggregated ratings |
| `movie_ratings` | Individual user ratings (unique per user-movie pair) |
| `theatres` | Cinema halls across multiple cities |
| `screens` | Screens within each theatre |
| `seats` | Seat layout per screen (REGULAR / PREMIUM) |
| `shows` | Movie showtimes mapped to screens |
| `show_seat_status` | Real-time seat availability per show (AVAILABLE / BOOKED) |
| `seat_locks` | Temporary seat locks during booking flow |
| `bookings` | Booking transactions with pricing breakdown |
| `booking_seats` | Seat-level line items for each booking |
| `payments` | Card payment records with transaction references |

---

## 🚀 Getting Started

### Prerequisites

| Requirement | Version |
|-------------|---------|
| **Java JDK** | 8 or higher |
| **Maven** | 3.6+ |
| **MySQL Server** | 8.x |

### 1. Clone the Repository

```bash
git clone https://github.com/FRAGGERR/Icinema.git
cd Icinema
```

### 2. Set Up the Database

Connect to your MySQL server and run the included SQL script to create the schema, tables, and seed data:

```bash
mysql -u root -p < infy/src/main/resources/TableScript.sql
```

> This creates the `icinemadb` schema with **12 tables**, **20 movies**, **5 users**, **15 theatres**, **31 screens**, **2,400+ seats**, and sample bookings/payments.

### 3. Configure Application Properties

Copy the properties file and fill in your local credentials:

```bash
cp infy/src/main/resources/application.properties infy/src/main/resources/application-local.properties
```

Edit `application.properties` with your database credentials:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/icinemadb
spring.datasource.username=your_db_user
spring.datasource.password=your_db_password
jwt.secret=your_jwt_secret_key_min_32_chars
```

### 4. Build & Run

```bash
cd infy
mvn clean install
mvn spring-boot:run
```

The server starts on **`http://localhost:8080`**.

---

## ⚙️ Configuration

| Property | Description | Default |
|----------|-------------|---------|
| `spring.datasource.url` | MySQL connection URL | `jdbc:mysql://localhost:3306/icinemadb` |
| `spring.datasource.username` | Database username | — |
| `spring.datasource.password` | Database password | — |
| `spring.jpa.hibernate.ddl-auto` | Schema management strategy | `update` |
| `spring.jpa.show-sql` | Log SQL queries to console | `true` |
| `spring.jpa.database-platform` | Hibernate dialect | `org.hibernate.dialect.MySQL8Dialect` |
| `server.port` | HTTP server port | `8080` |
| `jwt.secret` | Secret key for JWT signing (min 32 chars) | — |

> ⚠️ **Never commit real credentials.** Use environment variables or a `.properties` file excluded via `.gitignore`.

---

## 📡 API Reference

### Authentication

| Method | Endpoint | Auth | Description |
|--------|----------|------|-------------|
| `POST` | `/api/auth/login` | ❌ Public | Login and receive JWT token |

### Movies

| Method | Endpoint | Auth | Description |
|--------|----------|------|-------------|
| `GET` | `/api/movies` | ❌ Public | Get all active movies |
| `GET` | `/api/movies/{id}` | ❌ Public | Get movie details by ID |
| `GET` | `/api/movies/search` | ❌ Public | Search & filter movies |
| `GET` | `/api/movies/filters` | ❌ Public | Get available filter categories |
| `POST` | `/api/movies/{id}/rating` | 🔒 JWT | Submit a movie rating |

### Shows

| Method | Endpoint | Auth | Description |
|--------|----------|------|-------------|
| `GET` | `/api/movies/{id}/shows` | ❌ Public | Get theatre-show matrix for a movie |
| `GET` | `/api/shows/{showId}/availability` | ❌ Public | Check seat availability & cost |
| `GET` | `/api/shows/{showId}/seats` | ❌ Public | View seat layout map |
| `POST` | `/api/shows/{showId}/calculate` | ❌ Public | Calculate checkout total |

### Bookings

| Method | Endpoint | Auth | Description |
|--------|----------|------|-------------|
| `POST` | `/api/bookings` | 🔒 JWT | Create booking & process payment |

### Request / Response Examples

<details>
<summary><strong>🔑 Login</strong></summary>

**Request:**
```http
POST /api/auth/login
Content-Type: application/json

{
  "email": "akshay@gmail.com",
  "password": "password123"
}
```

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "message": "Authentication successful"
}
```
</details>

<details>
<summary><strong>🔍 Search Movies</strong></summary>

```http
GET /api/movies/search?title=leo&genre=Action&language=Tamil&minRating=4.0
```

**Response:** Array of matching Movie objects sorted by rating.
</details>

<details>
<summary><strong>💺 View Seat Layout</strong></summary>

```http
GET /api/shows/1/seats
```

**Response:** Array of seat objects with `seatNumber`, `seatType`, `seatPrice`, and `status` (AVAILABLE/BOOKED).
</details>

<details>
<summary><strong>💳 Create Booking with Payment</strong></summary>

**Request:**
```http
POST /api/bookings
Authorization: Bearer <your-jwt-token>
Content-Type: application/json

{
  "userId": 1001,
  "showId": 1,
  "seatIds": [1, 2, 3],
  "cardDetails": {
    "cardType": "CREDIT",
    "cardNumber": "1234567812345678",
    "expiryDate": "12/26",
    "cvv": "123"
  }
}
```

**Response:**
```json
{
  "bookingId": 1,
  "transactionRef": "TXN-A1B2C3D4",
  "message": "Payment processed successfully",
  "finalAmountPaid": 486.00,
  "discountApplied": 54.00
}
```
</details>

<details>
<summary><strong>⭐ Add Movie Rating</strong></summary>

**Request:**
```http
POST /api/movies/2001/rating
Authorization: Bearer <your-jwt-token>
Content-Type: application/json

{
  "userId": 1001,
  "rating": 5,
  "reviewComments": "Absolutely fantastic masterpiece!"
}
```

**Response:**
```json
{
  "message": "Rating submitted successfully!"
}
```
</details>

---

## 🔐 Authentication

The API uses **JWT (JSON Web Tokens)** for stateless authentication.

### How It Works

```
1. User sends POST /api/auth/login with email + password
2. Server validates credentials against BCrypt-hashed passwords
3. Server returns a signed JWT token
4. Client includes token in subsequent requests:
   Authorization: Bearer <token>
5. JwtRequestFilter intercepts and validates the token
6. Authenticated requests proceed to secured endpoints
```

### Security Rules

| Endpoint Pattern | Access Level |
|------------------|-------------|
| `POST /api/auth/login` | 🌐 Public |
| `GET /api/**` | 🌐 Public (all read operations) |
| `POST /api/bookings` | 🔒 Authenticated |
| `POST /api/movies/*/rating` | 🔒 Authenticated |
| All other endpoints | 🔒 Authenticated |

---

## 📁 Project Structure

```
Icinema/
├── .gitignore
├── README.md
└── infy/                              # Main Maven module
    ├── pom.xml                        # Dependencies & build config
    ├── logs/                          # Application log files
    └── src/
        ├── main/
        │   ├── java/com/icinema/
        │   │   ├── App.java                       # Spring Boot entry point
        │   │   ├── controller/
        │   │   │   ├── AuthController.java        # POST /api/auth/login
        │   │   │   ├── MovieController.java       # Movie CRUD + search + rating
        │   │   │   ├── ShowController.java        # Showtimes + seats + pricing
        │   │   │   └── BookingController.java     # Booking + payment
        │   │   ├── dto/
        │   │   │   ├── BookingConfirmationDTO.java
        │   │   │   ├── BookingPricingDTO.java
        │   │   │   ├── BookingRequestDTO.java
        │   │   │   ├── FilterOptionsDTO.java
        │   │   │   ├── LoginRequestDTO.java
        │   │   │   ├── LoginResponseDTO.java
        │   │   │   ├── PaymentDetailsDTO.java
        │   │   │   ├── RatingRequestDTO.java
        │   │   │   ├── SeatLayoutDTO.java
        │   │   │   ├── ShowAvailabilityDTO.java
        │   │   │   ├── ShowDTO.java
        │   │   │   └── TheatreShowsDTO.java
        │   │   ├── entity/
        │   │   │   ├── Booking.java
        │   │   │   ├── BookingSeat.java
        │   │   │   ├── Movie.java
        │   │   │   ├── MovieRating.java
        │   │   │   ├── Payment.java
        │   │   │   ├── Screen.java
        │   │   │   ├── Seat.java
        │   │   │   ├── Show.java
        │   │   │   ├── ShowSeatStatus.java
        │   │   │   ├── Theatre.java
        │   │   │   └── User.java
        │   │   ├── exception/
        │   │   │   └── GlobalExceptionHandler.java
        │   │   ├── repository/
        │   │   │   ├── BookingRepository.java
        │   │   │   ├── BookingSeatRepository.java
        │   │   │   ├── MovieRatingRepository.java
        │   │   │   ├── MovieRepository.java
        │   │   │   ├── PaymentRepository.java
        │   │   │   ├── SeatRepository.java
        │   │   │   ├── ShowRepository.java
        │   │   │   ├── ShowSeatStatusRepository.java
        │   │   │   └── UserRepository.java
        │   │   ├── security/
        │   │   │   ├── CustomUserDetailsService.java
        │   │   │   ├── JwtRequestFilter.java
        │   │   │   ├── JwtUtil.java
        │   │   │   └── SecurityConfig.java
        │   │   └── service/
        │   │       ├── BookingService.java
        │   │       ├── MovieService.java
        │   │       ├── ShowService.java
        │   │       └── impl/
        │   │           ├── BookingServiceImpl.java
        │   │           ├── MovieServiceImpl.java
        │   │           └── ShowServiceImpl.java
        │   └── resources/
        │       ├── application.properties         # App configuration
        │       ├── log4j2.xml                     # Logging configuration
        │       ├── TableScript.sql                # Full DB schema + seed data
        │       └── api_endpoints.md               # Detailed API documentation
        └── test/
            └── java/com/icinema/
                ├── AppTest.java
                └── HashGen.java                   # BCrypt hash generator utility
```

---

## 📋 User Stories Implemented

The application implements **10 user stories** covering the complete movie booking lifecycle:

| # | User Story | Status |
|---|-----------|--------|
| US 01 | **View Movies** — Browse the list of currently screening movies | ✅ |
| US 02 | **Search Movies** — Search movies by name with partial matching | ✅ |
| US 03 | **Filter Movies** — Filter by genre, language, or rating | ✅ |
| US 04 | **View Movie Details** — View detailed information and submit ratings | ✅ |
| US 05 | **Movie Booking** — View the theatre & screen matrix for a movie | ✅ |
| US 06 | **Browse Showtimes** — Check seat availability and calculate cost | ✅ |
| US 07 | **Display & Select Seats** — View the seat map with real-time status | ✅ |
| US 08 | **View Booking Details** — Calculate total with fees and taxes | ✅ |
| US 09 | **Make Payment** — Process secure card payment with discounts | ✅ |
| US 10 | **Rate the Movie** — Submit ratings with duplicate prevention | ✅ |

---

## 💰 Pricing Logic

The booking system applies a multi-tier pricing model:

```
Base Seat Price           (varies by seat type: REGULAR ₹150–180, PREMIUM ₹250)
  + Convenience Fee       (₹30.00 per ticket)
  + GST                   (18% on subtotal)
  - Card Discount         (CREDIT = 10% off, DEBIT = 5% off)
  ──────────────────────
  = Final Amount Paid
```

---

## 🤝 Contributing

1. Fork the repository
2. Create your feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

---

## 📄 License

This project is open source and available under the [MIT License](LICENSE).

---

<p align="center">
  Made with ❤️ by <a href="https://github.com/FRAGGERR">FRAGGERR</a>
</p>
