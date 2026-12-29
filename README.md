# Equipment Loan System

A console-based Java application backed by MySQL for managing equipment and borrowing requests. Developed as a team project for CS 313 (Advanced Programming).

## Features
- Role-based menus for Admin, Staff and Borrower
- Equipment management and search
- Loan request, approval, issue and return
- Report generation on a separate thread, with CSV export
- Input validation and exception handling
- JUnit 5 tests

## My Contribution
I worked on `Staff.java` and `Loanable.java`.

## Tech Stack
Java (JDK 21), MySQL, JDBC (MySQL Connector/J), JUnit 5, NetBeans

## Project Files
- [Source code](src/)
- [Database script](database/)
- [Project report](docs/Project_Report.pdf)
- [Class diagram](docs/class-diagram.png)

## How to Run
1. Run the SQL script in `database/` using MySQL Workbench.
2. Open the project in NetBeans and add MySQL Connector/J to the libraries.
3. Run `EquipmentLoan.java` and enter your MySQL password when asked.

Demo accounts (sample data only):

| Role | Username | Password |
|---|---|---|
| Admin | admin | admin123 |
| Staff | staff1 | staff123 |
| Borrower | student1 | test123 |

## Screenshots

### Main Menu
![Main Menu](screenshots/01-main-menu.png)

### Admin Menu
![Admin Menu](screenshots/02-admin-menu.png)

### Staff Menu
![Staff Menu](screenshots/03-staff-menu.png)

### Borrower Menu
![Borrower Menu](screenshots/04-borrower-menu.png)

### Equipment Management
![Equipment Management](screenshots/05-equipment-management.png)

### Borrowing Request
![Borrowing Request](screenshots/06-borrowing-request.png)

### Report Generation
![Report Generation](screenshots/07-report-generation.png)

### JUnit Testing
![JUnit Testing](screenshots/08-junit-testing.png)
