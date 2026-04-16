-- ============================================================
--  Tourism Management System - Database Initialization Script
--  Database: tourismmanagementsystem
-- ============================================================

CREATE DATABASE IF NOT EXISTS tourismmanagementsystem
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE tourismmanagementsystem;

-- -------------------------------------------------------
-- Table: Account  (Authentication)
-- -------------------------------------------------------
CREATE TABLE IF NOT EXISTS Account (
    username    VARCHAR(50)  NOT NULL,
    name        VARCHAR(100) NOT NULL,
    password    VARCHAR(255) NOT NULL,
    sec_ques    VARCHAR(255) NOT NULL,
    sec_ans     VARCHAR(255) NOT NULL,
    PRIMARY KEY (username)
) ENGINE=InnoDB;

-- -------------------------------------------------------
-- Table: Customer
-- -------------------------------------------------------
CREATE TABLE IF NOT EXISTS Customer (
    name          VARCHAR(100) NOT NULL,
    id_proof_type VARCHAR(50)  NOT NULL,
    id_number     VARCHAR(50)  NOT NULL,
    gender        VARCHAR(10)  NOT NULL,
    country       VARCHAR(80)  NOT NULL,
    address       TEXT         NOT NULL,
    phone         VARCHAR(20)  NOT NULL,
    email         VARCHAR(100) NOT NULL,
    PRIMARY KEY (id_number),
    UNIQUE KEY uq_phone (phone),
    UNIQUE KEY uq_email (email)
) ENGINE=InnoDB;

-- -------------------------------------------------------
-- Table: Travel_Agent
-- -------------------------------------------------------
CREATE TABLE IF NOT EXISTS Travel_Agent (
    emp_id     VARCHAR(20)    NOT NULL,
    name       VARCHAR(100)   NOT NULL,
    department VARCHAR(80)    NOT NULL,
    phone      VARCHAR(20)    NOT NULL,
    email      VARCHAR(100)   NOT NULL,
    salary     DECIMAL(10,2)  NOT NULL DEFAULT 0.00,
    PRIMARY KEY (emp_id)
) ENGINE=InnoDB;

-- -------------------------------------------------------
-- Table: Tour_Packages
-- -------------------------------------------------------
CREATE TABLE IF NOT EXISTS Tour_Packages (
    package_id    INT           NOT NULL AUTO_INCREMENT,
    name          VARCHAR(150)  NOT NULL,
    duration      VARCHAR(50)   NOT NULL,
    cost_per_head DECIMAL(10,2) NOT NULL,
    inclusions    TEXT          NOT NULL,
    PRIMARY KEY (package_id)
) ENGINE=InnoDB;

-- -------------------------------------------------------
-- Table: Bookings
-- -------------------------------------------------------
CREATE TABLE IF NOT EXISTS Bookings (
    booking_id        INT          NOT NULL AUTO_INCREMENT,
    customer_id       VARCHAR(50)  NOT NULL,
    package_name      VARCHAR(150) NOT NULL,
    number_of_persons INT          NOT NULL DEFAULT 1,
    total_price       DECIMAL(10,2) NOT NULL,
    status            VARCHAR(30)  NOT NULL DEFAULT 'Pending',
    PRIMARY KEY (booking_id),
    FOREIGN KEY (customer_id) REFERENCES Customer(id_number)
        ON UPDATE CASCADE ON DELETE CASCADE
) ENGINE=InnoDB;

-- -------------------------------------------------------
-- Table: Payments
-- -------------------------------------------------------
CREATE TABLE IF NOT EXISTS Payments (
    transaction_id VARCHAR(50)   NOT NULL,
    customer_id    VARCHAR(50)   NOT NULL,
    package_name   VARCHAR(150)  NOT NULL,
    amount_paid    DECIMAL(10,2) NOT NULL,
    date           DATE          NOT NULL,
    PRIMARY KEY (transaction_id)
) ENGINE=InnoDB;

-- -------------------------------------------------------
-- Seed Data
-- -------------------------------------------------------

-- Default admin account  (password: admin123)
-- Plus some sample users to meet the 7 entry minimum
INSERT IGNORE INTO Account VALUES
    ('admin', 'Administrator', 'admin123', 'What is your pet name?', 'tommy'),
    ('user1', 'User One', 'pass1', 'Your childhood Name ?', 'user1'),
    ('user2', 'User Two', 'pass2', 'Your Lucky Number?', '7'),
    ('user3', 'User Three', 'pass3', 'Your child SuperHero?', 'batman'),
    ('user4', 'User Four', 'pass4', 'Your NickName?', 'user4'),
    ('user5', 'User Five', 'pass5', 'Your childhood Name ?', 'user5'),
    ('user6', 'User Six', 'pass6', 'Your Lucky Number?', '9'),
    ('user7', 'User Seven', 'pass7', 'Your childhood Name ?', 'user7');

-- Sample Customers
INSERT IGNORE INTO Customer VALUES
    ('Vikas', 'Aadhar Card', '229876589745', 'Male', 'India', 'Bangalore', '9809809576', 'vikas@vmail.com'),
    ('Raja', 'Passport', 'P0987654', 'Male', 'India', 'Bangalore', '9897909984', 'raja@vmail.com'),
    ('Gopi', 'PAN Card', 'PAN1234567', 'Male', 'India', 'Kolar', '7809087090', 'gopi@vmail.com'),
    ('Akash', 'Aadhar Card', '906895789687', 'Male', 'India', 'Mangalore', '7879096896', 'akash@vmail.com'),
    ('Mohan', 'Aadhar Card', '987089780988', 'Male', 'India', 'Bangalore', '7809809005', 'mohan@vmail.com'),
    ('Lakshmi', 'Voter ID', 'VOT8976543', 'Female', 'India', 'Mysore', '8876659766', 'lakshmi@vmail.com'),
    ('Naveen', 'Passport', 'P7654321', 'Male', 'India', 'Delhi', '8978987687', 'naveen@vmail.com');

-- Sample tour packages
INSERT IGNORE INTO Tour_Packages (name, duration, cost_per_head, inclusions) VALUES
    ('Golden Triangle Delhi-Agra-Jaipur', '6 Days / 5 Nights', 18500.00, 'Hotel, Breakfast, AC Transport, Guide, Entry Tickets'),
    ('Kerala Backwaters Bliss',           '5 Days / 4 Nights', 22000.00, 'Houseboat Stay, All Meals, Sightseeing, Airport Transfer'),
    ('Rajasthan Royal Heritage',          '8 Days / 7 Nights', 32000.00, 'Luxury Hotel, Breakfast & Dinner, Cultural Shows, Guide'),
    ('Goa Beach Paradise',                '4 Days / 3 Nights', 14000.00, 'Beach Resort, Breakfast, Water Sports, Sightseeing Tour'),
    ('Himalayan Adventure Manali',        '7 Days / 6 Nights', 25000.00, 'Hotel, All Meals, Trekking, Snow Activities, Transport'),
    ('Andaman Island Escape',             '6 Days / 5 Nights', 35000.00, 'Resort, All Meals, Scuba Diving, Ferry, Flight Transfer'),
    ('Varanasi Spiritual Journey',        '3 Days / 2 Nights', 9500.00,  'Hotel, Breakfast, Ganga Aarti, Boat Ride, City Tour'),
    ('Mysore & Coorg Coffee Trail',       '5 Days / 4 Nights', 17500.00, 'Hotel, Breakfast, Coffee Estate Visit, Palace Tour, Guide');

-- Sample Travel Agent
INSERT IGNORE INTO Travel_Agent VALUES
    ('EMP001', 'Ravi Sharma',   'Domestic Tours',       '9876543210', 'ravi@tourismo.com',  55000.00),
    ('EMP002', 'Priya Mehta',   'International Tours',  '9123456780', 'priya@tourismo.com', 62000.00),
    ('EMP003', 'Arjun Kapoor',  'Adventure Packages',   '9988776655', 'arjun@tourismo.com', 48000.00),
    ('EMP004', 'Mahesh G',      'International Tours',  '7897869876', 'mahesh@tourismo.com', 56000.00),
    ('EMP005', 'Rakesh C',      'Domestic Tours',       '8876659766', 'rakesh@tourismo.com', 45000.00),
    ('EMP006', 'Prakash K',     'Domestic Tours',       '9067976976', 'prakash@tourismo.com', 49000.00),
    ('EMP007', 'Naveen B M',    'Adventure Packages',   '8978987687', 'naveenb@tourismo.com', 50000.00);

-- Sample Bookings
INSERT IGNORE INTO Bookings (customer_id, package_name, number_of_persons, total_price, status) VALUES
    ('229876589745', 'Golden Triangle Delhi-Agra-Jaipur', 2, 37000.00, 'Confirmed'),
    ('P0987654', 'Kerala Backwaters Bliss', 2, 44000.00, 'Pending'),
    ('PAN1234567', 'Rajasthan Royal Heritage', 4, 128000.00, 'Confirmed'),
    ('906895789687', 'Goa Beach Paradise', 3, 42000.00, 'Confirmed'),
    ('987089780988', 'Himalayan Adventure Manali', 2, 50000.00, 'Pending'),
    ('VOT8976543', 'Andaman Island Escape', 2, 70000.00, 'Confirmed'),
    ('P7654321', 'Varanasi Spiritual Journey', 1, 9500.00, 'Pending');

-- Sample Payments
INSERT IGNORE INTO Payments VALUES
    ('TXN001', '229876589745', 'Golden Triangle Delhi-Agra-Jaipur', 37000.00, '2026-04-01'),
    ('TXN002', 'P0987654', 'Kerala Backwaters Bliss', 44000.00, '2026-04-02'),
    ('TXN003', 'PAN1234567', 'Rajasthan Royal Heritage', 128000.00, '2026-04-03'),
    ('TXN004', '906895789687', 'Goa Beach Paradise', 42000.00, '2026-04-04'),
    ('TXN005', '987089780988', 'Himalayan Adventure Manali', 50000.00, '2026-04-05'),
    ('TXN006', 'VOT8976543', 'Andaman Island Escape', 70000.00, '2026-04-06'),
    ('TXN007', 'P7654321', 'Varanasi Spiritual Journey', 9500.00, '2026-04-07');
