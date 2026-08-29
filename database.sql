-- Run this in MySQL Workbench once (File > New Query Tab, paste, click the lightning bolt)

CREATE DATABASE IF NOT EXISTS blooddb;
USE blooddb;

CREATE TABLE IF NOT EXISTS donors (
    id                 BIGINT AUTO_INCREMENT PRIMARY KEY,
    name               VARCHAR(100) NOT NULL,
    email              VARCHAR(150) NOT NULL UNIQUE,
    password           VARCHAR(100) NOT NULL,
    phone              VARCHAR(20)  NOT NULL,
    blood_group        VARCHAR(5)   NOT NULL,
    city               VARCHAR(100),
    age                INT,
    total_donations    INT DEFAULT 0,
    last_donation_date DATE,
    response_rate      INT DEFAULT 50,
    available          BIT(1) DEFAULT 1
);

-- Optional demo data so the search page is not empty
INSERT INTO donors (name, email, password, phone, blood_group, city, age, total_donations, last_donation_date, response_rate, available) VALUES
('Arun Kumar',  'arun@test.com',  '1234', '9876543210', 'O+',  'Chennai',   26, 4, DATE_SUB(CURDATE(), INTERVAL 150 DAY), 90, 1),
('Divya S',     'divya@test.com', '1234', '9876543211', 'A+',  'Coimbatore',24, 2, DATE_SUB(CURDATE(), INTERVAL 100 DAY), 70, 1),
('Mohan Raj',   'mohan@test.com', '1234', '9876543212', 'B+',  'Madurai',   31, 6, DATE_SUB(CURDATE(), INTERVAL 30 DAY),  80, 1),
('Priya R',     'priya@test.com', '1234', '9876543213', 'AB+', 'Chennai',   28, 1, NULL,                                  60, 1),
('Karthik V',   'karthik@test.com','1234','9876543214', 'O-',  'Salem',     35, 8, DATE_SUB(CURDATE(), INTERVAL 200 DAY), 95, 1);
