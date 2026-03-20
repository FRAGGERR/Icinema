# I-Cinema API Documentation

This document tracks all the implemented User Stories and their corresponding REST API endpoints for the I-Cinema backend.

---

## US 01: View Movies
**User Story:** As a User, I should be able to view the list of movies that are screening currently, so that I can book the movie I want.

### 1. Get All Active Movies
* **Description:** Retrieves a list of all movies currently available for booking (where `is_active` is true).
* **HTTP Method:** `GET`
* **Endpoint:** `http://localhost:8080/api/movies`
* **Query Parameters:** None
* **Request Body:** None
* **Response Status:** `200 OK` (or `204 No Content` if none are active)

### 2. Get Movie Details
* **Description:** Retrieves the details of a specific movie based on its unique ID.
* **HTTP Method:** `GET`
* **Endpoint:** `http://localhost:8080/api/movies/{id}`
* **Path Variables:** 
    * `id` *(Integer)* - The unique ID of the movie (e.g., 2001)
* **Query Parameters:** None
* **Request Body:** None
* **Response Status:** `200 OK` (if found) or `404 Not Found` (if not found)

---

## US 02: Search Movies
**User Story:** As a user, I should be able to search for a movie by its name so that I can quickly find the movie I am looking for and to book tickets for that movie.

### 1. Search & Filter Movies
* **Description:** Sweeps the movie list dynamically by name (partial match), genre, language, or rating, and prioritizes the highest-rated movies.
* **HTTP Method:** `GET`
* **Endpoint:** `http://localhost:8080/api/movies/search`
* **Path Variables:** None
* **Query Parameters:** *(All are optional and case-insensitive)*
    * `title` *(String)* - Partial or exact movie title (e.g., "leo" or "a")
    * `genre` *(String)* - Exact genre (e.g., "Action")
    * `language` *(String)* - Exact language (e.g., "English")
    * `minRating` *(Decimal)* - Minimum average rating (e.g., 4.5)
* **Request Body:** None
* **Response Status:** `200 OK` (matching movies) or `404 Not Found` (if no matching criteria)
* **Example Usage:** `http://localhost:8080/api/movies/search?title=a&genre=Action&language=English&minRating=4.5`

---

## US 03: Filter Movies
**User Story:** As a user, I want to be able to filter movies by rating, genre, or language so that I can find the movies that are most relevant to my interests and needs.

### 1. Filter Movies (Reuses US 02 Search Endpoint)
* **Description:** The search endpoint (`/api/movies/search`) naturally fulfills all the filtering requirements of this user story because its query parameters (`genre`, `language`, `minRating`) can be used independently of the `title` search.
* See **US 02** above for the endpoint details.

### 2. Get Available Filter Categories
* **Description:** Retrieves the distinct list of all genres and languages currently available in the database, along with hardcoded rating tiers, to populate the frontend filter dropdowns dynamically.
* **HTTP Method:** `GET`
* **Endpoint:** `http://localhost:8080/api/movies/filters`
* **Path Variables:** None
* **Query Parameters:** None
* **Request Body:** None
* **Response Status:** `200 OK` (returns a JSON object with `genres`, `languages`, and `ratings` arrays)
* **Example Output:** 
  ```json
  {
    "genres": ["Action", "Sci-Fi", "Comedy"],
    "languages": ["English", "Hindi", "Telugu"],
    "ratings": ["4+", "3+", "2+", "1+"]
  }
  ```

---

## US 04: View Movie details
**User Story:** As a user, I want to be able to view the details of a movie so that I can know more about it and decide whether I want to watch it.

### 1. View Movie Details
* **Description:** Retrieves all required details (Name, Image, Release Date, Genre, Rating, Censor Rating, Description) for the selected movie. This is fully handled by the endpoint built in US 01.
* See **US 01 > Get Movie Details** above for the endpoint details (`GET http://localhost:8080/api/movies/{id}`).

### 2. Add User Rating
* **Description:** Allows a user to submit a rating (1-5) for a specific movie from the details page. This recalculates and updates the movie's average rating.
* **HTTP Method:** `POST`
* **Endpoint:** `http://localhost:8080/api/movies/{id}/rating`
* **Path Variables:** 
    * `id` *(Integer)* - The unique ID of the movie
* **Query Parameters:** None
* **Request Body:** 
  ```json
  {
    "rating": 5
  }
  ```
* **Response Status:** `200 OK` (returns the updated Movie object), `400 Bad Request` (if rating is invalid), or `404 Not Found` (if movie doesn't exist)
* **Example Usage:** `POST http://localhost:8080/api/movies/2001/rating`

---

## US 05: Movie Booking
**User Story:** As a user, I should be able to book tickets for the movies of my preference from the movie details page. (Backend focus: the Screen Matrix).

### 1. Get Screen Matrix for Movie
* **Description:** Retrieves the "Screen Matrix"—a JSON map of all the theatres screening the chosen movie, paired with a list of available showtimes and screens. 
* **HTTP Method:** `GET`
* **Endpoint:** `http://localhost:8080/api/movies/{id}/shows`
* **Path Variables:** 
    * `id` *(Integer)* - The unique ID of the movie being booked
* **Query Parameters:** 
    * `date` *(String, format YYYY-MM-DD)* - *(Optional)* Filter shows exactly by date. If omitted, returns all.
* **Request Body:** None
* **Response Status:** `200 OK` (returns a grouped array of Theatres -> Shows), or `204 No Content` (if no shows are scheduled)
* **Example Usage:** `GET http://localhost:8080/api/movies/2001/shows?date=2026-02-25`

---

## US 06: Browse a movie showtime
**User Story:** As a user, I want to be able to browse and select a theater, shows, and seats so that I can book my tickets and enjoy my movie experience.

### 1. Check Seat Availability & Calculate Cost
* **Description:** Pre-booking endpoint. The user selects a specific show and the number of desired seats. The backend verifies if the seats physically exist in 'AVAILABLE' status for that show, computes the total initial cost, and gracefully returns required exact business exception strings if unavailable.
* **HTTP Method:** `GET`
* **Endpoint:** `http://localhost:8080/api/shows/{showId}/availability`
* **Path Variables:** 
    * `showId` *(Integer)* - The unique ID of the show being booked (from the matrix response)
* **Query Parameters:** 
    * `requestedSeats` *(Integer)* - The number of seats the user wants to book.
* **Request Body:** None
* **Response Status:** 
    * `200 OK`: Returns JSON containing `{ "showId": 1, "pricePerSeat": 180.00, "requestedSeats": 3, "availableSeats": 118, "totalCost": 540.00 }`
    * `400 Bad Request`: "Required number of seats are not available" OR "All seats are booked already"
* **Example Usage:** `GET http://localhost:8080/api/shows/1/availability?requestedSeats=3`

---

## US 07: Display and Select Seats
**User Story:** As a user, I want to be able to see a seating chart of the theatre that shows which seats are available...

### 1. View Seat Layout Map
* **Description:** Retrieves an array of all seats physically mapped to a specific show, including their precise base cost, Type (e.g. VIP, Economy), and exact Status (AVAILABLE / BOOKED) so the frontend can easily apply color coding.
* **HTTP Method:** `GET`
* **Endpoint:** `http://localhost:8080/api/shows/{showId}/seats`
* **Path Variables:** `showId` *(Integer)*
* **Request Body:** None
* **Example Usage:** `GET http://localhost:8080/api/shows/1/seats`

---

## US 08: View Booking Details
**User Story:** As a user, I should know the booking details like total price for seats and Convenience fee so that I can book the tickets.

### 1. Calculate Checkout Payment Exact Total
* **Description:** The user submits an array of seat IDs they successfully selected on the map. The backend mathematically totals their exact aggregate seat price, applies a dynamic ₹30.00 Convenience Fee per ticket, and exactly 18% GST across the subtotal to generate a final receipt structure.
* **HTTP Method:** `POST`
* **Endpoint:** `http://localhost:8080/api/shows/{showId}/calculate`
* **Path Variables:** `showId` *(Integer)*
* **Request Methods:** Supports TWO input ways. Pass the Seat IDs either in the JSON Body, OR in the URL Query Parameters:
    * **1. As JSON Body:** 
        ```json
        [1, 2, 3]
        ```
    * **2. As Query Parameters:** Append `?seatIds=1,2,3` to the URL.
* **Example Usage 1 (Body):** `POST http://localhost:8080/api/shows/1/calculate`
* **Example Usage 2 (Query):** `POST http://localhost:8080/api/shows/1/calculate?seatIds=1,2,3`

---

## US 09: Make Payment
**User Story:** As a user, I should be able to provide my card detail so that I can proceed with payment.

### 1. Final Checkout & Secure Payment
* **Description:** Secures the final booking computationally. Takes the user's selected Seat IDs and their precise Card Details. Strictly verifies the Card length (16-digit), CVV (3-digit), and Expiration Date validity. If valid, it computes the exact baseline cost and applies either a 10% (CREDIT) or 5% (DEBIT) discount, writes all records elegantly into the database natively, flips the map seats to 'BOOKED', and returns a digital receipt.
* **HTTP Method:** `POST`
* **Endpoint:** `http://localhost:8080/api/bookings`
* **Request Body (JSON):** 
    ```json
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
* **Response Status:**
    * `200 OK`: Returns the receipt JSON containing `{ "bookingId": 1, "transactionRef": "TXN-A1B2C3D4", "message": "Payment processed...", "finalAmountPaid": 486.00, "discountApplied": 54.00 }`
    * `400 Bad Request`: "Card number must be exactly 16 digits long." / "Seat 1 is already booked!"
* **Example Usage:** `POST http://localhost:8080/api/bookings`

---

## US 10: Rate the Movie
**User Story:** As a user, I want to be able to rate movies after watching them so that I can share my thoughts and experiences with other viewers and help them to make informed decisions about which movies to watch.

### 1. Submit Movie Rating
* **Description:** Secures a 1-5 star review for a specific movie, calculates the new runtime average strictly based on prior cumulative ratings, and inherently blocks double-ratings from the exact same user.
* **HTTP Method:** `POST`
* **Endpoint:** `http://localhost:8080/api/movies/{id}/rating`
* **Request Body (JSON):** 
    ```json
    {
      "userId": 1001,
      "rating": 5,
      "reviewComments": "Absolutely fantastic masterpiece!"
    }
    ```
* **Response Status:**
    * `200 OK`: `{ "message": "Rating submitted successfully!" }`
    * `400 Bad Request`: `{"message": "You have already rated this movie."}` / `{"message": "Rating must be between 1 and 5"}`
* **Example Usage:** `POST http://localhost:8080/api/movies/2001/rating`
