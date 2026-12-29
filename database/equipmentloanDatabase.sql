
CREATE DATABASE IF NOT EXISTS EquipmentLoanDB;
USE EquipmentLoanDB;

CREATE TABLE IF NOT EXISTS users (
    userId INT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL
);

CREATE TABLE IF NOT EXISTS equipment (
    equipmentId INT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    conditionStatus VARCHAR(50) NOT NULL,
    available BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS loans (
   loanId INT PRIMARY KEY AUTO_INCREMENT,
    borrowerId INT NOT NULL,
    equipmentId INT NOT NULL,
    requestDate DATE NOT NULL,
    dueDate DATE NOT NULL,
    returnDate DATE NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'Pending',
    FOREIGN KEY (borrowerId) REFERENCES users(userId),
    FOREIGN KEY (equipmentId) REFERENCES equipment(equipmentId)
);

INSERT IGNORE INTO users
(userId, name, username, password, role)
VALUES
(1, 'Admin User', 'admin', 'admin123', 'Admin'),
(2, 'Student One', 'student1', 'test123', 'Student'),
(3, 'Staff User', 'staff1', 'staff123', 'Staff');

INSERT IGNORE INTO equipment
(equipmentId, name, conditionStatus, available)
VALUES
(101, 'Laptop', 'Good', TRUE),
(102, 'Projector', 'Good', TRUE);

INSERT IGNORE INTO loans
(loanId, borrowerId, equipmentId, requestDate, dueDate, returnDate, status)
VALUES
(1, 2, 101, '2026-10-22', '2026-10-29', NULL, 'Pending'),
(2, 2, 102, '2026-10-22', '2026-10-25', NULL, 'Approved');

