DROP SCHEMA IF EXISTS icinemadb;

CREATE SCHEMA icinemadb;
USE icinemadb;

-- =========================
-- TABLE: users
-- Purpose: Stores registered user account details
-- =========================
CREATE TABLE users (
    user_id INT AUTO_INCREMENT,
    full_name VARCHAR(150) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    phone BIGINT NOT NULL,
    password VARCHAR(255) NOT NULL,
    CONSTRAINT ps_user_id_pk PRIMARY KEY (user_id)
);

-- =========================
-- TABLE: movies
-- Purpose: Stores movie master data available on the platform
-- =========================
CREATE TABLE movies (
    movie_id INT AUTO_INCREMENT,
    title VARCHAR(150) NOT NULL,
    image_url VARCHAR(255),
    description VARCHAR(500),
    genre VARCHAR(50) NOT NULL,
    language VARCHAR(50),
    censor_rating VARCHAR(10),
    release_date DATE,
    avg_rating DECIMAL(2,1) DEFAULT 0.0,
    rating_count INT DEFAULT 0,
    is_active BOOLEAN DEFAULT TRUE,
    CONSTRAINT ps_movie_id_pk PRIMARY KEY (movie_id)
);

-- =========================
-- TABLE: movie_ratings
-- Purpose: Stores user ratings and reviews for movies
-- =========================
CREATE TABLE movie_ratings (
    rating_id INT AUTO_INCREMENT,
    movie_id INT REFERENCES movies(movie_id),
    user_id INT REFERENCES users(user_id),
    rating INT NOT NULL,
    review VARCHAR(500),
    rated_at DATE,
    rating_date DATE,
    review_comments VARCHAR(500),
    
    CONSTRAINT ps_rating_id_pk PRIMARY KEY (rating_id),
    CONSTRAINT chk_movie_rating CHECK (rating BETWEEN 1 AND 5),
    CONSTRAINT uq_movie_user UNIQUE (movie_id, user_id)
);

-- =========================
-- TABLE: theatres
-- Purpose: Stores theatre / cinema hall details
-- =========================
CREATE TABLE theatres (
    theatre_id INT AUTO_INCREMENT,
    name VARCHAR(150) NOT NULL,
    location VARCHAR(200),
    city VARCHAR(100) NOT NULL,
    CONSTRAINT ps_theatre_id_pk PRIMARY KEY (theatre_id)
);

-- =========================
-- TABLE: screens
-- Purpose: Stores screens inside each theatre
-- =========================
CREATE TABLE screens (
    screen_id INT AUTO_INCREMENT,
    theatre_id INT REFERENCES theatres(theatre_id),
    screen_name VARCHAR(50) NOT NULL,
    total_seats INT NOT NULL,
    CONSTRAINT ps_screen_id_pk PRIMARY KEY (screen_id)
);

-- =========================
-- TABLE: shows
-- Purpose: Stores movie show timings for a specific screen and date
-- =========================
CREATE TABLE shows (
    show_id INT AUTO_INCREMENT,
    movie_id INT REFERENCES movies(movie_id),
    screen_id INT REFERENCES screens(screen_id),
    show_date DATE NOT NULL,
    show_time TIME NOT NULL,
    base_price DECIMAL(10,2) NOT NULL,
    status VARCHAR(20) DEFAULT 'ACTIVE',
  
    CONSTRAINT ps_show_id_pk PRIMARY KEY (show_id)
);

-- =========================
-- TABLE: seats
-- Purpose: Stores seat layout and pricing for each screen
-- =========================
CREATE TABLE seats (
    seat_id INT AUTO_INCREMENT,
    screen_id INT REFERENCES screens(screen_id),
    
    seat_number VARCHAR(10) NOT NULL,
    seat_type VARCHAR(30),
    seat_price DECIMAL(10,2) NOT NULL,
    
    CONSTRAINT ps_seat_id_pk PRIMARY KEY (seat_id),
    CONSTRAINT uq_screen_seat UNIQUE (screen_id, seat_number)
);

-- =========================
-- TABLE: show_seat_status
-- Purpose: Tracks availability status of seats for each show
-- =========================
CREATE TABLE show_seat_status (
    show_seat_id INT AUTO_INCREMENT,
    show_id INT REFERENCES shows(show_id),
    seat_id INT REFERENCES seats(seat_id),
    
    status VARCHAR(20) DEFAULT 'AVAILABLE',
    
    CONSTRAINT ps_show_seat_id_pk PRIMARY KEY (show_seat_id),
    CONSTRAINT uq_show_seat UNIQUE (show_id, seat_id)
);

-- =========================
-- TABLE: seat_locks
-- Purpose: Temporarily locks seats during booking flow
-- =========================
CREATE TABLE seat_locks (
    lock_id INT AUTO_INCREMENT,
    show_id INT REFERENCES shows(show_id),
    seat_id INT REFERENCES seats(seat_id),
    locked_by INT REFERENCES users(user_id),
    locked_at DATE,
    locked_until DATE,
    CONSTRAINT ps_lock_id_pk PRIMARY KEY (lock_id),
    CONSTRAINT uq_lock UNIQUE (show_id, seat_id)
);

-- =========================
-- TABLE: bookings
-- Purpose: Stores booking transactions made by users
-- =========================
CREATE TABLE bookings (
    booking_id INT AUTO_INCREMENT,
    user_id INT REFERENCES users(user_id),
    show_id INT REFERENCES shows(show_id),
    booking_status VARCHAR(20) DEFAULT 'PENDING',
    booking_date DATE,
    total_seat_price DECIMAL(10,2) DEFAULT 0,
    convenience_fee DECIMAL(10,2) DEFAULT 0,
    gst_amount DECIMAL(10,2) DEFAULT 0,
    discount_amount DECIMAL(10,2) DEFAULT 0,
    final_amount DECIMAL(10,2) DEFAULT 0,
    CONSTRAINT ps_booking_id_pk PRIMARY KEY (booking_id)
);

-- =========================
-- TABLE: booking_seats
-- Purpose: Stores seat-level details for each booking
-- =========================
CREATE TABLE booking_seats (
    booking_seat_id INT AUTO_INCREMENT,
    booking_id INT REFERENCES bookings(booking_id),
    seat_id INT REFERENCES seats(seat_id),
    seat_price DECIMAL(10,2) NOT NULL,
    CONSTRAINT ps_booking_seat_id_pk PRIMARY KEY (booking_seat_id),
    CONSTRAINT uq_booking_seat UNIQUE (booking_id, seat_id)
);

-- =========================
-- TABLE: payments
-- Purpose: Stores payment information for bookings
-- =========================
CREATE TABLE payments (
    payment_id INT AUTO_INCREMENT,
    booking_id INT REFERENCES bookings(booking_id),
    payment_method VARCHAR(20) NOT NULL,
    transaction_ref VARCHAR(100) UNIQUE,
    card_last4 VARCHAR(4),
    paid_amount DECIMAL(10,2) NOT NULL,
    payment_status VARCHAR(20) DEFAULT 'SUCCESS',
    paid_date DATE,
    CONSTRAINT ps_payment_id_pk PRIMARY KEY (payment_id)
);


-- =========================================================================================================================================================
-- ============================================================= INSERT COMMANDS ===========================================================================
-- =========================================================================================================================================================

-- =========================
-- INSERT INTO users
-- =========================
INSERT INTO users VALUES
(1001, 'Akshay', 'akshay@gmail.com', 9876543210, '$2a$10$uZRTgGlmOfduW1//9YYCdOAL4H909Uj2qcX3kbY5dwE8iEGq/jRom'),
(1002, 'Harith', 'harith@gmail.com', 8765432198, '$2a$10$uZRTgGlmOfduW1//9YYCdOAL4H909Uj2qcX3kbY5dwE8iEGq/jRom'),
(1003, 'Vikram', 'vikram@gmail.com', 7654321987, '$2a$10$uZRTgGlmOfduW1//9YYCdOAL4H909Uj2qcX3kbY5dwE8iEGq/jRom'),
(1004, 'Hardik', 'hardik@gmail.com', 6543219876, '$2a$10$uZRTgGlmOfduW1//9YYCdOAL4H909Uj2qcX3kbY5dwE8iEGq/jRom'),
(1005, 'Rohit', 'rohit@gmail.com', 9123456789, '$2a$10$uZRTgGlmOfduW1//9YYCdOAL4H909Uj2qcX3kbY5dwE8iEGq/jRom');


-- =========================
-- INSERT INTO movies
-- =========================
INSERT INTO movies (movie_id, title, image_url, description, genre, language, censor_rating, release_date, avg_rating, rating_count, is_active) VALUES
(2001, 'Leo', '/images/leo.jpg', 'High-octane action thriller', 'Action', 'Tamil', 'UA', '2023-10-19', 4.3, 1200, TRUE),
(2002, 'Interstellar', '/images/interstellar.jpg', 'Exploration and time dilation', 'Sci-Fi', 'English', 'U', '2014-11-07', 4.8, 3000, TRUE),
(2003, 'KGF Chapter 2', '/images/kgf-2.jpg', 'Gangster action drama', 'Action', 'Kannada', 'UA', '2022-04-14', 4.6, 2800, TRUE),
(2004, 'Inception', '/images/inception.jpg', 'Mind-bending sci-fi thriller', 'Sci-Fi', 'English', 'UA', '2010-07-16', 4.7, 4200, TRUE),
(2005, 'Vikram', '/images/vikram.jpg', 'Espionage action drama', 'Action', 'Tamil', 'UA', '2022-06-03', 4.6, 2000, TRUE),
(2006, 'Dune: Part Two', '/images/Dune_2.jpg', 'Epic sci-fi continuation', 'Sci-Fi', 'English', 'UA', '2024-03-01', 4.7, 1800, TRUE),
(2007, 'Deadpool & Wolverine', '/images/Deadpool_Wolverine.jpg', 'Marvel multiverse chaos', 'Action', 'English', 'A', '2024-07-26', 4.6, 1600, TRUE),
(2008, 'Furiosa', '/images/Furiosa.jpg', 'Mad Max universe origin story', 'Action', 'English', 'UA', '2024-05-24', 4.5, 1400, TRUE),
(2009, 'Billa', '/images/Billa.jpg', 'Gangster Drama', 'Action', 'Tamil', 'UA', '2024-05-10', 4.4, 1300, TRUE),
(2010, 'Godzilla x Kong', '/images/Godzilla_Kong.jpg', 'Titan showdown', 'Action', 'English', 'UA', '2024-03-29', 4.3, 1500, TRUE),
(2011, 'Avengers', '/images/Avengers.jpg', 'Earth’s mightiest heroes unite', 'Action', 'English', 'UA', '2012-05-04', 4.8, 5000, TRUE),
(2012, 'Vidamuyarachi', '/images/Vidamuyarachi.jpg', 'High-octane action thriller', 'Action', 'Tamil', 'UA', '2015-05-01', 4.4, 4200, TRUE),
(2013, 'Dhurandhar', '/images/Dhurandhar.jpg', 'Action-Crime Thriller ', 'Action', 'Hindi', 'UA', '2019-04-26', 4.9, 9000, TRUE),
(2014, 'Oppenheimer', '/images/Oppenheimer.jpg', 'Birth of the atomic bomb', 'Drama', 'English', 'UA', '2023-07-21', 4.8, 3500, TRUE),
(2015, 'The Batman Part II', '/images/Batman.jpg', 'Gotham darker than ever', 'Action', 'English', 'UA', '2025-10-03', 4.5, 900, TRUE),
(2016, 'Avatar 3', '/images/Avatar.jpg', 'New worlds of Pandora', 'Sci-Fi', 'English', 'UA', '2025-12-19', 4.6, 1100, TRUE),
(2017, 'Mission Impossible 8', '/images/MissionImpossible.jpg', 'Ethan Hunt final mission', 'Action', 'English', 'UA', '2025-05-23', 4.7, 1700, TRUE),
(2018, 'Joker: Folie à Deux', '/images/Joker.jpg', 'Psychological chaos continues', 'Drama', 'English', 'A', '2024-10-04', 4.4, 1400, TRUE),
(2019, 'Inside Out 2', '/images/InsideOut.jpg', 'New emotions unlocked', 'Animation', 'English', 'U', '2024-06-14', 4.6, 2000, TRUE),
(2020, 'Fantastic Four', '/images/FantasticFour.jpg', 'Marvel reboot', 'Action', 'English', 'UA', '2025-07-25', 4.3, 800, TRUE);

-- =========================
-- INSERT INTO movie_ratings
-- =========================
INSERT INTO movie_ratings VALUES
(3001, 2001, 1001, 5, 'Excellent movie', CURRENT_DATE, NULL, NULL),
(3002, 2001, 1002, 4, 'Very good', CURRENT_DATE, NULL, NULL),
(3003, 2002, 1003, 5, 'Masterpiece', CURRENT_DATE, NULL, NULL),
(3004, 2003, 1004, 4, 'Mass entertainer', CURRENT_DATE, NULL, NULL),
(3005, 2004, 1005, 5, 'Brilliant', CURRENT_DATE, NULL, NULL),
(3006, 2006, 1001, 5, 'Visually stunning', CURRENT_DATE, NULL, NULL),
(3007, 2007, 1002, 4, 'Pure Marvel madness', CURRENT_DATE, NULL, NULL),
(3008, 2008, 1003, 4, 'Strong action', CURRENT_DATE, NULL, NULL),
(3009, 2009, 1004, 4, 'Solid reboot', CURRENT_DATE, NULL, NULL),
(3010, 2010, 1005, 4, 'Fun monster movie', CURRENT_DATE, NULL, NULL),
(3011, 2011, 1001, 5, 'Iconic', CURRENT_DATE, NULL, NULL),
(3012, 2012, 1002, 4, 'Good sequel', CURRENT_DATE, NULL, NULL),
(3013, 2013, 1003, 5, 'Perfect finale', CURRENT_DATE, NULL, NULL),
(3014, 2014, 1004, 5, 'Outstanding biopic', CURRENT_DATE, NULL, NULL),
(3015, 2015, 1005, 4, 'Dark and gritty', CURRENT_DATE, NULL, NULL),
(3016, 2016, 1001, 5, 'Visually immersive', CURRENT_DATE, NULL, NULL),
(3017, 2017, 1002, 5, 'Classic MI thrill', CURRENT_DATE, NULL, NULL),
(3018, 2018, 1003, 4, 'Disturbing but great', CURRENT_DATE, NULL, NULL),
(3019, 2019, 1004, 5, 'Emotional and fun', CURRENT_DATE, NULL, NULL),
(3020, 2020, 1005, 4, 'Decent reboot', CURRENT_DATE, NULL, NULL);

-- =========================
-- NEW THEATRES (ADDITIONAL DATA)
-- =========================
INSERT INTO theatres VALUES
(4001, 'PVR Phoenix Mall', 'Velachery', 'Chennai'),
(4002, 'INOX Marina Mall', 'OMR', 'Chennai'),
(4003, 'SPI Palazzo', 'Vadapalani', 'Chennai'),
(4004, 'AGS Cinemas', 'T Nagar', 'Chennai'),
(4005, 'Sathyam Cinemas', 'Royapettah', 'Chennai'),
(4006, 'PVR Orion Mall', 'Rajajinagar', 'Bangalore'),
(4007, 'INOX Garuda Mall', 'Magrath Road', 'Bangalore'),
(4008, 'Cinepolis Forum', 'Koramangala', 'Bangalore'),
(4009, 'PVR Vega City', 'Bannerghatta', 'Bangalore'),
(4010, 'PVR Juhu', 'Juhu', 'Mumbai'),
(4011, 'INOX R-City', 'Ghatkopar', 'Mumbai'),
(4012, 'Cinepolis Andheri', 'Andheri West', 'Mumbai'),
(4013, 'PVR Saket', 'Saket', 'Delhi'),
(4014, 'INOX Nehru Place', 'Nehru Place', 'Delhi'),
(4015, 'Cinepolis Rohini', 'Rohini', 'Delhi');

-- =========================
-- NEW SCREENS (MAPPED TO NEW THEATRES)
-- =========================
INSERT INTO screens VALUES
-- PVR Phoenix Mall
(5001, 4001, 'Screen 1', 120),
(5002, 4001, 'Screen 2', 120),
(5003, 4001, 'Screen 3', 120),

-- INOX Marina Mall
(5004, 4002, 'Screen 1', 120),
(5005, 4002, 'Screen 2', 120),

-- SPI Palazzo
(5006, 4003, 'Screen 1', 120),
(5007, 4003, 'Screen 2', 120),

-- AGS Cinemas
(5008, 4004, 'Screen 1', 120),
(5009, 4004, 'Screen 2', 120),
(5010, 4004, 'Screen 3', 120),

-- Sathyam Cinemas
(5011, 4005, 'Screen 1', 120),

-- Bangalore theatres
(5012, 4006, 'Screen 1', 120),
(5013, 4006, 'Screen 2', 120),

(5014, 4007, 'Screen 1', 120),
(5015, 4007, 'Screen 2', 120),

(5016, 4008, 'Screen 1', 120),
(5017, 4008, 'Screen 2', 120),

(5018, 4009, 'Screen 1', 120),
(5019, 4009, 'Screen 2', 120),

-- Mumbai theatres
(5020, 4010, 'Screen 1', 120),
(5021, 4010, 'Screen 2', 120),

(5022, 4011, 'Screen 1', 120),
(5023, 4011, 'Screen 2', 120),

(5024, 4012, 'Screen 1', 120),
(5025, 4012, 'Screen 2', 120),

-- Delhi theatres
(5026, 4013, 'Screen 1', 120),
(5027, 4013, 'Screen 2', 120),

(5028, 4014, 'Screen 1', 120),
(5029, 4014, 'Screen 2', 120),

(5030, 4015, 'Screen 1', 120),
(5031, 4015, 'Screen 2', 120);


-- =========================
-- NEW SHOWS (CONTINUING FROM 6006)
-- =========================
INSERT INTO shows
(movie_id, screen_id, show_date, show_time, base_price, status)
VALUES
(2001, 5001, '2026-02-25', '18:30:00', 180.00, 'ACTIVE'),
(2002, 5002, '2026-02-25', '21:00:00', 220.00, 'ACTIVE'),
(2003, 5003, '2026-02-26', '19:00:00', 200.00, 'ACTIVE'),
(2004, 5004, '2026-02-26', '16:30:00', 210.00, 'ACTIVE'),
(2005, 5005, '2026-02-27', '20:00:00', 190.00, 'ACTIVE'),

(2006, 5006, '2026-02-16', '10:00:00', 250.00, 'ACTIVE'),
(2007, 5007, '2026-02-16', '14:00:00', 250.00, 'ACTIVE'),
(2008, 5008, '2026-02-16', '18:00:00', 250.00, 'ACTIVE'),
(2009, 5009, '2026-02-17', '10:00:00', 250.00, 'ACTIVE'),
(2010, 5010, '2026-02-17', '14:00:00', 250.00, 'ACTIVE'),

(2011, 5011, '2026-02-17', '18:00:00', 300.00, 'ACTIVE'),
(2012, 5012, '2026-02-18', '10:00:00', 300.00, 'ACTIVE'),
(2013, 5013, '2026-02-18', '14:00:00', 300.00, 'ACTIVE'),
(2014, 5014, '2026-02-18', '18:00:00', 250.00, 'ACTIVE'),
(2015, 5015, '2026-02-19', '10:00:00', 250.00, 'ACTIVE'),

(2016, 5016, '2026-02-19', '14:00:00', 300.00, 'ACTIVE'),
(2017, 5017, '2026-02-19', '18:00:00', 250.00, 'ACTIVE'),
(2018, 5018, '2026-02-20', '10:00:00', 250.00, 'ACTIVE'),
(2019, 5019, '2026-02-20', '14:00:00', 200.00, 'ACTIVE'),
(2020, 5020, '2026-02-20', '18:00:00', 250.00, 'ACTIVE');


-- =========================
-- TEMP TABLE: seat_rows
-- =========================
CREATE TEMPORARY TABLE seat_rows (
    row_label CHAR(1),
    seat_count INT,
    seat_type VARCHAR(20),
    seat_price DECIMAL(10,2)
);

INSERT INTO seat_rows VALUES
('A',8,'REGULAR',150.00), ('B',8,'REGULAR',150.00), ('C',8,'REGULAR',150.00),
('D',8,'REGULAR',150.00), ('E',8,'REGULAR',150.00), ('F',8,'REGULAR',150.00),
('G',8,'REGULAR',150.00), ('H',8,'REGULAR',150.00), ('I',8,'REGULAR',180.00),
('J',8,'REGULAR',180.00), ('K',8,'REGULAR',180.00), ('L',8,'REGULAR',180.00),
('M',6,'PREMIUM',250.00), ('N',6,'PREMIUM',250.00),
('O',6,'PREMIUM',250.00), ('P',6,'PREMIUM',250.00);

-- =========================
-- TEMP TABLE: seat_numbers
-- =========================
CREATE TEMPORARY TABLE seat_numbers (n INT);

INSERT INTO seat_numbers VALUES
(1),(2),(3),(4),(5),(6),(7),(8);

-- =========================
-- TEMP TABLE: screen_list
-- =========================
CREATE TEMPORARY TABLE screen_list (screen_id INT);

INSERT INTO screen_list VALUES
(5001),(5002),(5003),(5004),(5005),
(5006),(5007),(5008),(5009),(5010),
(5011),(5012),(5013),(5014),(5015),
(5016),(5017),(5018),(5019),(5020);

-- =========================
-- INSERT SEATS FOR ALL SCREENS
-- =========================
INSERT INTO seats (screen_id, seat_number, seat_type, seat_price)
SELECT
    s.screen_id,
    CONCAT(r.row_label, n.n) AS seat_number,
    r.seat_type,
    r.seat_price
FROM screen_list s
JOIN seat_rows r
JOIN seat_numbers n
  ON n.n <= r.seat_count;

-- =========================
-- CLEANUP TEMP TABLES
-- =========================
DROP TEMPORARY TABLE seat_rows;
DROP TEMPORARY TABLE seat_numbers;
DROP TEMPORARY TABLE screen_list;


-- =========================
-- SHOW SEAT STATUS	
-- =========================
  
INSERT INTO show_seat_status (show_id, seat_id, status)
SELECT
    sh.show_id,
    st.seat_id,
    'AVAILABLE'
FROM shows sh
JOIN seats st
  ON st.screen_id = sh.screen_id
LEFT JOIN show_seat_status ss
  ON ss.show_id = sh.show_id
 AND ss.seat_id = st.seat_id
WHERE ss.show_seat_id IS NULL;

	-- =========================
-- SHOW SEAT LOCK
-- =========================
INSERT INTO seat_locks VALUES
(9001, 1, 3, 1001,CURRENT_DATE,DATE_ADD(CURRENT_DATE,INTERVAL 1 DAY)),
(9002, 2, 4, 1002,CURRENT_DATE,DATE_ADD(CURRENT_DATE,INTERVAL 1 DAY));

-- =========================
-- BOOKINGS
-- =========================
INSERT INTO bookings
(user_id, show_id, booking_status, booking_date,
 total_seat_price, convenience_fee, gst_amount, discount_amount, final_amount)
VALUES
(1001, 1, 'CONFIRMED', CURRENT_DATE, 360, 30, 18, 20, 388),
(1002, 2, 'CONFIRMED', CURRENT_DATE, 200, 25, 10, 15, 220),
(1003, 3, 'PENDING',   CURRENT_DATE, 300, 30, 15,  0, 345),
(1004, 4, 'CONFIRMED', CURRENT_DATE, 250, 25, 12, 10, 277),
(1005, 5, 'FAILED',    CURRENT_DATE, 190, 20,  9,  0, 219);

-- =========================
-- BOOKINGS_SEATS
-- =========================
INSERT INTO booking_seats
(booking_id, seat_id, seat_price)
VALUES
(1, 1, 180),
(1, 2, 180),
(2, 3, 180),
(3, 4, 200),
(4, 5, 300);

-- ===============================
-- PAYMENTS
-- ===============================
INSERT INTO payments
(booking_id, payment_method, transaction_ref, card_last4,
 paid_amount, payment_status, paid_date)
VALUES
(1, 'CREDIT', 'TXN0001', '1234', 388, 'SUCCESS', CURRENT_DATE),
(2, 'DEBIT',  'TXN0002', '5678', 220, 'SUCCESS', CURRENT_DATE),
(3, 'CREDIT', 'TXN0003', '9876', 345, 'PENDING', CURRENT_DATE),
(4, 'DEBIT',  'TXN0004', '4321', 277, 'SUCCESS', CURRENT_DATE),
(5, 'CREDIT', 'TXN0005', '2468', 219, 'FAILED',  CURRENT_DATE);

COMMIT;

-- 1. users
SELECT * FROM users LIMIT 5;

-- 2. movies
SELECT * FROM movies LIMIT 5;

-- 3. movie_ratings
SELECT * FROM movie_ratings LIMIT 5;

-- 4. theatres
SELECT * FROM theatres LIMIT 5;

-- 5. screens
SELECT * FROM screens LIMIT 5;

-- 6. shows
SELECT * FROM shows LIMIT 5;

-- 7. seats
SELECT * FROM seats LIMIT 5;

-- 8. show_seat_status
SELECT * FROM show_seat_status LIMIT 5;

-- 9. seat_locks
SELECT * FROM seat_locks LIMIT 5;

-- 10. bookings
SELECT * FROM bookings LIMIT 5;

-- 11. booking_seats
SELECT * FROM booking_seats LIMIT 5;

-- 12. payments
SELECT * FROM payments LIMIT 5;

COMMIT;