/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Equipment_Loan_System;

/**
 *
 * @author Retaa
 */
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Date;
import java.time.LocalDate;

import java.util.InputMismatchException;

public class Borrower extends User {

    private List<Equipment> equipmentList;
    private List<Loan> loanList;
    private Scanner scanner;
    private Connection connection;

    public Borrower(int userId, String name, String username, String password, List<Equipment> equipmentList, List<Loan> loanList, Connection connection) {
        super(userId, name, username, password, "Borrower");
        this.equipmentList = equipmentList;
        this.loanList = loanList;
        this.connection = connection;
        this.scanner = new Scanner(System.in);
    }

    public void searchEquipment() {
        try {
            System.out.print("Enter equipment ID: ");
            int search = scanner.nextInt();
            scanner.nextLine();

            boolean found = false;

            for (Equipment equipment : equipmentList) {
                if (equipment.getID() == search) {
                    equipment.displayEquipment();
                    found = true;
                    break;
                }
            }

            if (!found) {
                System.out.println("Equipment not found.");
            }

        } catch (java.util.InputMismatchException e) {
            System.out.println("Invalid equipment ID. Enter a number.");
            scanner.nextLine();
        }
    }

    public void viewAvailableEquipment() {
        boolean found = false;

        for (Equipment equipment : equipmentList) {

            if (equipment.isAvailable() && !"Damaged".equalsIgnoreCase(equipment.getCondition())) {
                equipment.displayEquipment();
                found = true;
            }
        }

        if (!found) {
            System.out.println("No equipment is currently available.");
        }
    }

    public void requestLoan() {

        viewAvailableEquipment();

        System.out.print("Enter equipment ID: ");

        int equipmentId;

        try {
            equipmentId = scanner.nextInt();
            scanner.nextLine();
        } catch (InputMismatchException e) {
            System.out.println("Invalid equipment ID.");
            scanner.nextLine();
            return;
        }

        Equipment selectedEquipment = null;
        for (Equipment equipment : equipmentList) {
            if (equipment.getID() == equipmentId) {
                selectedEquipment = equipment;
                break;
            }
        }

        if (selectedEquipment == null) {
            System.out.println("Equipment not found.");
            return;
        }

        if (!selectedEquipment.isAvailable() || "Damaged".equalsIgnoreCase(selectedEquipment.getCondition()) || "Maintenance".equalsIgnoreCase(selectedEquipment.getStatus())) {

            System.out.println( "Equipment is not available for borrowing." );
            return;
        }

        for (Loan loan : loanList) {

            boolean sameBorrower = loan.getBorrowerId() == getUserId();

            boolean sameEquipment = loan.getEquipmentId() == equipmentId;

            boolean activeLoan = loan.getStatus().equalsIgnoreCase("Pending") || loan.getStatus().equalsIgnoreCase("Approved") || loan.getStatus().equalsIgnoreCase("Issued");

            if (sameBorrower && sameEquipment && activeLoan) {
                System.out.println("You already have an active request for this equipment.");
                return;
            }
        }

        System.out.print("Enter due date (YYYY-MM-DD): ");

        LocalDate dueDate;

        try {
            dueDate = LocalDate.parse(scanner.nextLine().trim());
        } catch (DateTimeParseException e) {
            System.out.println("Invalid date format. Please use YYYY-MM-DD.");
            return;
        }

        LocalDate requestDate = LocalDate.now();

        if (dueDate.isBefore(requestDate)) {
            System.out.println("Due date cannot be before the request date.");
            return;
        }

        String sql = "INSERT INTO loans "
                + "(borrowerId, equipmentId, requestDate, dueDate, status) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement ps = connection.prepareStatement(
                sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, getUserId());
            ps.setInt(2, equipmentId);
            ps.setDate(3, java.sql.Date.valueOf(requestDate));
            ps.setDate(4, java.sql.Date.valueOf(dueDate));
            ps.setString(5, "Pending");

            int rowsInserted = ps.executeUpdate();

            if (rowsInserted == 0) {
                System.out.println("Failed to save the borrowing request.");
                return;
            }

            try (ResultSet keys = ps.getGeneratedKeys()) {

                if (!keys.next()) {
                    System.out.println("Request saved, but the generated loan ID " + "could not be retrieved.");
                    return;
                }

                int newLoanId = keys.getInt(1);

                Loan newLoan = new Loan(newLoanId, getUserId(), equipmentId, requestDate, dueDate);

                loanList.add(newLoan);

                System.out.println("Borrowing request saved successfully!");
                System.out.println("Your request ID is: " + newLoanId);
                System.out.println("Your request is waiting for approval.");
            }

        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    public void viewCurrentLoans() {

        boolean found = false;

        for (Loan loan : loanList) {

            boolean belongsToBorrower = loan.getBorrowerId() == getUserId();

            boolean currentStatus = loan.getStatus().equals("Pending") || loan.getStatus().equals("Approved") || loan.getStatus().equals("Issued");

            if (belongsToBorrower && currentStatus) {
                displayLoan(loan);
                found = true;
            }
        }

        if (!found) {
            System.out.println("You have no current loans or requests." );
        }
    }

    public void viewHistory() {

        boolean found = false;

        for (Loan loan : loanList) {

            if (loan.getBorrowerId() == getUserId()) {
                displayLoan(loan);
                found = true;
            }
        }

        if (!found) {
            System.out.println("No borrowing history found.");
        }
    }

    private void displayLoan(Loan loan) {

        System.out.println("-------------------------");
        System.out.println("Loan ID: " + loan.getLoanId());
        System.out.println("Equipment ID: " + loan.getEquipmentId());
        System.out.println("Request Date: " + loan.getRequestDate());
        System.out.println("Due Date: " + loan.getDueDate());
        System.out.println("Return Date: " + loan.getReturnDate());
        System.out.println("Status: " + loan.getStatus());
        System.out.println("Overdue Days: " + loan.calculateOverdueDays());
        System.out.println("Note: " + loan.getNote());
    }

    public void cancelRequest() {

        System.out.print("Enter loan ID to cancel: ");

        int loanId;
        try {
            loanId = Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Invalid loan ID.");
            return;
        }

        for (Loan loan : loanList) {

            if (loan.getLoanId() == loanId && loan.getBorrowerId() == getUserId()) {

                if (!loan.getStatus().equalsIgnoreCase("Pending")) {
                    System.out.println("Only pending requests can be cancelled.");
                    return;
                }

                String sql = "UPDATE loans SET status = ? "
                        + "WHERE loanId = ? AND borrowerId = ? "
                        + "AND status = ?";

                try (PreparedStatement ps = connection.prepareStatement(sql)) {

                    ps.setString(1, "Cancelled");
                    ps.setInt(2, loanId);
                    ps.setInt(3, getUserId());
                    ps.setString(4, "Pending");
                    
                    int rowsUpdated = ps.executeUpdate();
                    if (rowsUpdated > 0) {
                        loan.cancelLoan();
                        System.out.println("Borrowing request cancelled successfully.");
                    } else {
                        System.out.println("Unable to cancel the request.");
                    }
                } catch (SQLException e) {
                    System.out.println("Database error: " + e.getMessage());
                }
                return;
            }
        }
        System.out.println("Request not found.");
    }

    @Override
    public void showMenu() {

        while (true) {

            System.out.println("\n===== Borrower Menu =====");

            System.out.println("Welcome, " + getName());

            System.out.println("1. Search Equipment");
            System.out.println("2. View Available Equipment");
            System.out.println("3. Request Loan");
            System.out.println("4. Cancel Pending Request");
            System.out.println("5. View Current Loans");
            System.out.println("6. View Borrowing History");
            System.out.println("7. Logout");
            System.out.print("Choose an option: ");
            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1":
                    searchEquipment();
                    break;
                case "2":
                    viewAvailableEquipment();
                    break;
                case "3":
                    requestLoan();
                    break;
                case "4":
                    cancelRequest();
                   break;
                case "5":
                    viewCurrentLoans();
                    break;
                case "6":
                    viewHistory();
                    break;
                case "7":
                    System.out.println("Logged out successfully.");
                    return;
                default:
                    System.out.println("Invalid choice. Try again.");
            }
        }
    }
}
