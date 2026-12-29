/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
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
import java.util.List;
import java.util.Scanner;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Date;
import java.sql.DriverManager;

public class Staff extends User {

    private Connection connection;
    private List<Loan> requests;
    private List<Equipment> equipmentList;

    public Staff(int userId, String name, String username, String password, String role, List<Loan> requests, List<Equipment> equipmentList) {
        super(userId, name, username, password, role);
        this.requests = requests;
        this.equipmentList = equipmentList;
        this.connection = null;
    }

    public Staff(int userId, String name, String username, String password, String role, List<Loan> requests, List<Equipment> equipmentList, Connection connection) {
        this(userId, name, username, password, role, requests, equipmentList);
        this.connection = connection;
    }

    
    private boolean ensureConnection() {
        try {
            if (connection != null && !connection.isClosed()) return true;
            System.out.print("MySQL password for Staff operations: ");
            String password = new Scanner(System.in).nextLine();
            connection = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/EquipmentLoanDB", "root", password);
            return true;
        } catch (SQLException e) {
            System.out.println("Database connection failed: " + e.getMessage());
            return false;
        }
    }

    private Equipment findEquipment(int equipmentId) {
        for (Equipment equipment : equipmentList) {
            if (equipment.getID() == equipmentId) {
                return equipment;
            }
        }
        return null;
    }

   
    public void viewPendingRequests() {
        boolean found = false;

        for (Loan request : requests) {
            if ("Pending".equals(request.getStatus())) {
                found = true;

                System.out.println("Request ID: " + request.getLoanId()+
                        "\nBorrower ID: " + request.getBorrowerId()+
                        "\nEquipment ID: "+ + request.getEquipmentId()+
                         "\nRequest Date: " + request.getRequestDate()+
                        "\nStatus: " + request.getStatus());
                System.out.println("----------------------");
            }
        }

        if (!found) {
            System.out.println( "There aren't any pending requests.");
        }
    }

    
    private boolean updateLoanStatus(Loan request, String oldStatus, String newStatus) {
        if (!ensureConnection()) {
            System.out.println("Database connection is not available.");
            return false;
        }
        String sql = "UPDATE loans SET status = ? WHERE loanId = ? AND status = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, newStatus);
            ps.setInt(2, request.getLoanId());
            ps.setString(3, oldStatus);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
            return false;
        }
    }

    public void approveRequest(Loan request) {
        if (request == null || !"Pending".equals(request.getStatus())) {
            System.out.println("Only pending requests can be approved.");
            return;
        }
        if (updateLoanStatus(request, "Pending", "Approved")) {
            request.approveLoan();
            System.out.println("Request " + request.getLoanId() + " has been approved.");
        } else {
            System.out.println("Approval was not saved. Check the database record.");
        }
    }

    public void issueEquipment(Loan request) {
        if (request == null || !"Approved".equals(request.getStatus())) {
            System.out.println("Request not found or not approved.");
            return;
        }
        Equipment equipment = findEquipment(request.getEquipmentId());
        if (equipment == null || !equipment.isAvailable() ||
                "Damaged".equalsIgnoreCase(equipment.getCondition()) ||
                "Maintenance".equalsIgnoreCase(equipment.getStatus())) {
            System.out.println("Equipment is not available.");
            return;
        }
        if (!ensureConnection()) { System.out.println("Database connection is not available."); return; }
        boolean oldAutoCommit = true;
        try {
            oldAutoCommit = connection.getAutoCommit();
            connection.setAutoCommit(false);
            try (PreparedStatement loanPs = connection.prepareStatement(
                    "UPDATE loans SET status = 'Issued' WHERE loanId = ? AND status = 'Approved'");
                 PreparedStatement eqPs = connection.prepareStatement(
                    "UPDATE equipment SET available = ? WHERE equipmentId = ? AND available = ? AND conditionStatus <> 'Damaged'")) {
                loanPs.setInt(1, request.getLoanId());
                eqPs.setBoolean(1, false);
                eqPs.setInt(2, equipment.getID());
                eqPs.setBoolean(3, true);
                if (loanPs.executeUpdate() != 1 || eqPs.executeUpdate() != 1) {
                    connection.rollback();
                    System.out.println("Issue failed: database records are not available.");
                    return;
                }
                connection.commit();
                request.issueLoan();
                equipment.borrow();
                System.out.println("Equipment issued successfully!");
            }
        } catch (SQLException e) {
            try { connection.rollback(); } catch (SQLException ignored) { }
            System.out.println("Database error: " + e.getMessage());
        } finally {
            try { connection.setAutoCommit(oldAutoCommit); } catch (SQLException ignored) { }
        }
    }

    public void recordReturn(Loan request, boolean goodCondition) {
        if (request == null || !"Issued".equals(request.getStatus())) {
            System.out.println("Only issued loans can be returned.");
            return;
        }
        Equipment equipment = findEquipment(request.getEquipmentId());
        if (equipment == null) { System.out.println("Equipment not found."); return; }
        LocalDate today = LocalDate.now();
        if (!request.validateDates(request.getRequestDate(), request.getDueDate(), today)) {
            System.out.println("Invalid return date."); return;
        }
        if (!ensureConnection()) { System.out.println("Database connection is not available."); return; }
        boolean oldAutoCommit = true;
        try {
            oldAutoCommit = connection.getAutoCommit();
            connection.setAutoCommit(false);
            try (PreparedStatement loanPs = connection.prepareStatement(
                    "UPDATE loans SET status = 'Returned', returnDate = ? WHERE loanId = ? AND status = 'Issued'");
                 PreparedStatement eqPs = connection.prepareStatement(
                    "UPDATE equipment SET available = ?, conditionStatus = ? WHERE equipmentId = ?")) {
                loanPs.setDate(1, Date.valueOf(today));
                loanPs.setInt(2, request.getLoanId());
                boolean available = goodCondition && !"Damaged".equalsIgnoreCase(equipment.getCondition());
                String condition = goodCondition ? equipment.getCondition() : "Damaged";
                eqPs.setBoolean(1, available);
                eqPs.setString(2, condition);
                eqPs.setInt(3, equipment.getID());
                if (loanPs.executeUpdate() != 1 || eqPs.executeUpdate() != 1) {
                    connection.rollback();
                    System.out.println("Return failed: database records not found.");
                    return;
                }
                connection.commit();
                request.returnLoan();
               if (goodCondition) {
                      equipment.returnEquipment();
                  request.setNote("Equipment returned in good condition.");
                 } else {
                       equipment.setStatus("Maintenance");
                       request.setNote("Equipment returned in damaged condition. Maintenance required.");
                         }
                System.out.println("Equipment returned successfully!");
                System.out.println("Return Date: " + request.getReturnDate());
                System.out.println("Equipment status: " + equipment.getStatus());
            }
        } catch (SQLException e) {
            try { connection.rollback(); } catch (SQLException ignored) { }
            System.out.println("Database error: " + e.getMessage());
        } finally {
            try { connection.setAutoCommit(oldAutoCommit); } catch (SQLException ignored) { }
        }
    }

    public void updateEquipmentStatus(Equipment eq, String status) {
        if (eq == null || status == null ||
                !(status.equalsIgnoreCase("Available") || status.equalsIgnoreCase("Unavailable") || status.equalsIgnoreCase("Maintenance"))) {
            System.out.println("Invalid equipment or status."); return;
        }
        if (status.equalsIgnoreCase("Available")) {
            for (Loan request : requests) {
                if (request.getEquipmentId() == eq.getID() && "Issued".equals(request.getStatus())) {
                    System.out.println("Cannot set equipment as Available while issued."); return;
                }
            }
        }
        if (!ensureConnection()) { System.out.println("Database connection is not available."); return; }
        String condition = status.equalsIgnoreCase("Maintenance") ? "Damaged" : eq.getCondition();
        boolean available = status.equalsIgnoreCase("Available");
        if (available && "Damaged".equalsIgnoreCase(condition)) {
            System.out.println("Repair the damaged equipment before making it available."); return;
        }
        try (PreparedStatement ps = connection.prepareStatement(
                "UPDATE equipment SET available = ?, conditionStatus = ? WHERE equipmentId = ?")) {
            ps.setBoolean(1, available);
            ps.setString(2, condition);
            ps.setInt(3, eq.getID());
            if (ps.executeUpdate() == 1) {
                eq.setStatus(status);
                System.out.println("Equipment status updated successfully: " + eq.getStatus());
            } else System.out.println("Equipment not found in database.");
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

 
    @Override
    public void showMenu() {
        Scanner input = new Scanner(System.in);
        int choice = 0;

        while (choice != 6) {
           System.out.println("\n===== Staff Menu =====\n"
        + "1. View Pending Requests\n"
        + "2. Approve Request\n"
        + "3. Issue Equipment\n"
        + "4. Record Return\n"
        + "5. Update Equipment Status\n"
        + "6. Exit\n"
        + "Enter your choice: ");
            if (!input.hasNextInt()) {
                System.out.println("Please enter a valid number.");
                input.nextLine();
                continue;
            }

            choice = input.nextInt();

            switch (choice) {
                case 1:
                    viewPendingRequests();
                    break;

                case 2: {
                    System.out.print("Enter request ID: ");
                    if (!input.hasNextInt()) {
                        System.out.println("Invalid request ID.");
                        input.nextLine();
                        break;
                    }

                    int id = input.nextInt();
                    Loan request = findLoan(id);
                    approveRequest(request);
                    break;
                }

                case 3: {
                    System.out.print("Enter request ID: ");
                    if (!input.hasNextInt()) {
                        System.out.println("Invalid request ID.");
                        input.nextLine();
                        break;
                    }

                    int id = input.nextInt();
                    Loan request = findLoan(id);
                    issueEquipment(request);
                    break;
                }

                case 4: {
                    System.out.print("Enter request ID: ");
                    if (!input.hasNextInt()) {
                        System.out.println("Invalid request ID.");
                        input.nextLine();
                        break;
                    }

                    int id = input.nextInt();
                    Loan request = findLoan(id);

                    if (request == null) {
                        System.out.println("Request not found.");
                        break;
                    }

                    System.out.print(
                            "Is the equipment in good condition? (y/n): ");
                    String answer = input.next();

                    if (answer.equalsIgnoreCase("y")) {
                        recordReturn(request, true);
                    } else if (answer.equalsIgnoreCase("n")) {
                        recordReturn(request, false);
                    } else {
                        System.out.println(
                                "Invalid input. Enter y or n.");
                    }
                    break;
                }

                case 5: {
                    System.out.print("Enter equipment ID: ");
                    if (!input.hasNextInt()) {
                        System.out.println("Invalid equipment ID.");
                        input.nextLine();
                        break;
                    }

                    int id = input.nextInt();
                    Equipment equipment = findEquipment(id);

                    if (equipment == null) {
                        System.out.println("Equipment not found.");
                        break;
                    }

                    System.out.print("Enter new status: ");
                    String status = input.next();

                    updateEquipmentStatus(equipment, status);
                    break;
                }

                case 6:
                    System.out.println("Exiting Staff Menu.");
                    break;

                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    private Loan findLoan(int loanId) {
        for (Loan request : requests) {
            if (request.getLoanId() == loanId) {
                return request;
            }
        }
        return null;
    }
}