-- ============================================
-- Airline Reservation System - Database Setup
-- ============================================

CREATE DATABASE IF NOT EXISTS airline_reservation;
USE airline_reservation;

-- Users table
CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    phone VARCHAR(20),
    role ENUM('ADMIN', 'USER') DEFAULT 'USER',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Flights table
CREATE TABLE IF NOT EXISTS flights (
    id INT AUTO_INCREMENT PRIMARY KEY,
    flight_number VARCHAR(10) UNIQUE NOT NULL,
    airline VARCHAR(50) NOT NULL,
    source VARCHAR(50) NOT NULL,
    destination VARCHAR(50) NOT NULL,
    departure_date DATE NOT NULL,
    departure_time TIME NOT NULL,
    arrival_time TIME NOT NULL,
    total_seats INT NOT NULL DEFAULT 60,
    available_seats INT NOT NULL DEFAULT 60,
    price DECIMAL(10,2) NOT NULL,
    status ENUM('ACTIVE', 'CANCELLED') DEFAULT 'ACTIVE'
);

-- Bookings table
CREATE TABLE IF NOT EXISTS bookings (
    id INT AUTO_INCREMENT PRIMARY KEY,
    booking_ref VARCHAR(10) UNIQUE NOT NULL,
    user_id INT NOT NULL,
    flight_id INT NOT NULL,
    seat_number VARCHAR(5) NOT NULL,
    passenger_name VARCHAR(100) NOT NULL,
    booking_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    status ENUM('CONFIRMED', 'CANCELLED') DEFAULT 'CONFIRMED',
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (flight_id) REFERENCES flights(id) ON DELETE CASCADE
);

-- Insert default admin
INSERT INTO users (username, password, full_name, email, phone, role)
VALUES ('admin', 'admin123', 'System Admin', 'admin@airline.com', '1234567890', 'ADMIN');

-- Insert sample flights
INSERT INTO flights (flight_number, airline, source, destination, departure_date, departure_time, arrival_time, total_seats, available_seats, price) VALUES
('AI101', 'Air India', 'Delhi', 'Mumbai', CURDATE() + INTERVAL 1 DAY, '06:00:00', '08:15:00', 60, 60, 4500.00),
('AI202', 'Air India', 'Mumbai', 'Bangalore', CURDATE() + INTERVAL 2 DAY, '09:30:00', '11:00:00', 60, 60, 3800.00),
('6E303', 'IndiGo', 'Delhi', 'Kolkata', CURDATE() + INTERVAL 1 DAY, '14:00:00', '16:30:00', 60, 60, 5200.00),
('SG404', 'SpiceJet', 'Chennai', 'Hyderabad', CURDATE() + INTERVAL 3 DAY, '07:45:00', '09:00:00', 60, 60, 2800.00),
('UK505', 'Vistara', 'Bangalore', 'Delhi', CURDATE() + INTERVAL 2 DAY, '11:00:00', '13:45:00', 60, 60, 6500.00);
