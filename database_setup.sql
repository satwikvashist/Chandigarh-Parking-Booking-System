-- ============================================================
--  Chandigarh Parking Booking System (Prototype Schema)
--  Plain SQL only — compatible with MySQL 5.7+ and MySQL 8.x+
-- ============================================================

DROP DATABASE IF EXISTS parking_db;
CREATE DATABASE parking_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE parking_db;

-- -----------------------------------------------
-- 1. Table: locations (8 Chandigarh parking zones)
-- -----------------------------------------------
CREATE TABLE locations (
    location_id     INT AUTO_INCREMENT PRIMARY KEY,
    location_name   VARCHAR(100) NOT NULL,
    total_spots     INT NOT NULL,
    available_spots INT NOT NULL
);

-- -----------------------------------------------
-- 2. Table: users (registered app users)
-- -----------------------------------------------
CREATE TABLE users (
    user_id    INT AUTO_INCREMENT PRIMARY KEY,
    full_name  VARCHAR(100) NOT NULL,
    email      VARCHAR(100) UNIQUE NOT NULL,
    phone      VARCHAR(15)  NOT NULL,
    password   VARCHAR(255) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- -----------------------------------------------
-- 3. Table: bookings (parking slot reservations)
-- -----------------------------------------------
CREATE TABLE bookings (
    booking_id     INT AUTO_INCREMENT PRIMARY KEY,
    user_id        INT NOT NULL,
    location_id    INT NOT NULL,
    vehicle_number VARCHAR(20) NOT NULL,
    vehicle_type   VARCHAR(30) NOT NULL,
    booking_date   DATE NOT NULL,
    start_time     TIME NOT NULL,
    end_time       TIME NOT NULL,
    spot_number    INT NOT NULL,
    status         VARCHAR(20) NOT NULL DEFAULT 'Active',
    booked_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id)     REFERENCES users(user_id)         ON DELETE CASCADE,
    FOREIGN KEY (location_id) REFERENCES locations(location_id) ON DELETE CASCADE
);

-- -----------------------------------------------
-- Seed Data: Chandigarh Locations (225 total spots)
-- Note: Sector 26 starts Almost Full (1/5 free) for live demo
-- -----------------------------------------------
INSERT INTO locations (location_name, total_spots, available_spots) VALUES
('Sector 17 - Plaza',        30, 28),
('Sector 22 - Market',       25, 24),
('Sector 35 - Shopping Hub', 20, 20),
('Sector 43 - ISBT',         40, 40),
('Sector 8 - Elante Mall',   50, 49),
('Sector 26 - Grain Market',  5,  1),
('Rock Garden Parking',      35, 35),
('Sukhna Lake Parking',      20, 19);

-- -----------------------------------------------
-- Seed Data: Demo Users (Demo login: satwik@chd.in / 1234)
-- -----------------------------------------------
INSERT INTO users (full_name, email, phone, password) VALUES
('Satwik Vashist', 'satwik@chd.in', '9876543210', '1234'),
('Aarav Sharma',   'aarav@chd.in',  '9811122233', '1234');

-- -----------------------------------------------
-- Seed Data: Sample Bookings (matches available_spots above)
-- -----------------------------------------------
INSERT INTO bookings (user_id, location_id, vehicle_number, vehicle_type,
                      booking_date, start_time, end_time, spot_number, status) VALUES
(1, 1, 'CH01AB1024', 'Four Wheeler',  CURDATE(),                        '09:00:00', '12:00:00', 1, 'Active'),
(2, 1, 'CH01CD4455', 'Two Wheeler',   CURDATE(),                        '10:00:00', '13:00:00', 2, 'Active'),
(1, 2, 'CH01AB1024', 'Four Wheeler',  DATE_ADD(CURDATE(), INTERVAL 1 DAY), '14:00:00', '17:00:00', 1, 'Active'),
(1, 3, 'CH01XY7788', 'Two Wheeler',   CURDATE(),                        '08:00:00', '10:00:00', 1, 'Cancelled'),
(1, 5, 'CH01AB1024', 'Four Wheeler',  DATE_ADD(CURDATE(), INTERVAL 2 DAY), '16:00:00', '20:00:00', 1, 'Active'),
(1, 6, 'CH01GH2201', 'Heavy Vehicle', CURDATE(),                        '07:00:00', '11:00:00', 1, 'Active'),
(1, 6, 'CH01JK9912', 'Four Wheeler',  CURDATE(),                        '11:00:00', '15:00:00', 2, 'Active'),
(2, 6, 'PB65AA3011', 'Four Wheeler',  CURDATE(),                        '09:30:00', '12:30:00', 3, 'Active'),
(2, 6, 'HR05BH9910', 'Two Wheeler',   CURDATE(),                        '13:00:00', '16:00:00', 4, 'Active'),
(1, 8, 'CH01XY7788', 'Two Wheeler',   DATE_ADD(CURDATE(), INTERVAL 1 DAY), '06:30:00', '09:00:00', 1, 'Active');

-- -----------------------------------------------
-- Quick Verification
-- -----------------------------------------------
SELECT location_id, location_name, total_spots, available_spots FROM locations;
SELECT user_id, full_name, email FROM users;
SELECT booking_id, user_id, location_id, vehicle_number, booking_date, spot_number, status FROM bookings;
