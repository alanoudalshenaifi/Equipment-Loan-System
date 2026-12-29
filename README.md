# Equipment Loan System

A Java-based Equipment Loan Management System integrated with MySQL, developed to organize equipment inventory, borrowing requests, loan approvals, and return operations through a role-based console application.

## Overview

The Equipment Loan System provides an organized platform for managing equipment borrowing operations. It allows users to access different functionalities according to their roles while maintaining equipment and loan records in a MySQL database.

The project demonstrates the practical application of Object-Oriented Programming, database connectivity, file handling, exception handling, multithreading, and unit testing.

## Key Features

- User management and role-based access.
- Equipment registration and management.
- Equipment search and availability tracking.
- Borrowing request submission and cancellation.
- Loan request approval and equipment issuance.
- Equipment return management.
- Loan status and borrowing history tracking.
- Report generation and file export.
- Input validation and exception handling.
- Database integration using JDBC.
- Multithreaded report generation.
- Unit testing using JUnit.

## User Roles

### Administrator (Admin)
- Add and update users.
- Add and update equipment.
- View users, equipment, and loan records.
- Generate and export reports.

### Staff
- View pending borrowing requests.
- Approve borrowing requests.
- Issue equipment.
- Record equipment returns.
- Update equipment status.

### Borrower (Student)
- Search for equipment.
- View available equipment.
- Submit borrowing requests.
- Cancel pending requests.
- View current loans and borrowing history.

## Technologies Used

| Technology | Purpose |
|---|---|
| Java 21 | Application development |
| MySQL | Database management |
| JDBC | Database connectivity |
| NetBeans IDE | Development environment |
| JUnit 5 | Unit testing |
| Java Collections & Generics | Data management |
| Java Multithreading | Background report generation |
| Java File I/O | Report exporting |

## Object-Oriented Programming Concepts

The project applies several object-oriented programming concepts, including:

- Inheritance
- Abstraction
- Interfaces
- Polymorphism
- Composition
- Collections and Generics
- Exception Handling

## Database

MySQL is used to store and manage the system's data, including:

- User information and roles.
- Equipment records and availability.
- Borrowing requests and loan details.

JDBC is used to perform database operations between the Java application and MySQL.

## Testing

JUnit tests were implemented to verify borrowing date validation.

The testing process included:
- Valid borrowing dates.
- Invalid borrowing dates where the due date is earlier than the request date.

Both documented test cases passed successfully.

## My Contribution

As a team member, my assigned responsibilities included:

- Implementing the `Staff.java` class.
- Working on the `Loanable.java` interface.
- Contributing to the staff-related equipment loan management functionality.

## Setup and Installation

### Requirements

- Java JDK 21
- NetBeans IDE
- MySQL Server
- MySQL Workbench
- MySQL Connector/J

### How to Run

1. Clone or download this repository.
2. Open MySQL Workbench.
3. Execute the project's SQL script to create the database and tables.
4. Open the project in NetBeans IDE.
5. Ensure that MySQL Server is running.
6. Add the MySQL Connector/J library to the project.
7. Verify the database connection settings.
8. Locate the main class: `EquipmentLoan.java`.
9. Run the project.

**Note:** Configure database credentials locally. Do not publish passwords or sensitive connection details in the repository.

## Project Scope

This project was developed as an academic team project to demonstrate the integration of Java programming concepts and relational database management in a practical equipment loan management application.

## Future Improvements

- Develop a graphical user interface (GUI).
- Implement password hashing and enhanced authentication.
- Add automated email notifications.
- Introduce advanced reporting and usage statistics.
- Improve database validation and management.

## Acknowledgment

Developed collaboratively as part of an academic software development project.

