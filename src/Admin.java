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
import java.io.FileWriter;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Admin extends User {

    private List<User> users;
    private List<Equipment> equipmentList;
    private List<Loan> loanList;
    private Connection con;
    private Scanner scanner;
    private Thread reportThread;
    private String reportContent;
    private volatile boolean reportReady;

    public Admin(int userId, String name, String username, String password,
            List<User> users, List<Equipment> equipmentList,
            List<Loan> loanList, Connection con) {
        super(userId, name, username, password, "Admin");
        this.users = users;
        this.equipmentList = equipmentList;
        this.loanList = loanList;
        this.con = con;
        this.scanner = new Scanner(System.in);
        this.reportContent = "";
        this.reportReady = false;
    }

    // 1. Add User
    public void addUser() {
        System.out.println("\n--- Add User ---");
        System.out.print("Enter user ID: ");
        int id = readInt();
        if (findUser(id) != null) {
            System.out.println("User ID already exists.");
            return;
        }
        System.out.print("Enter name: ");
        String name = scanner.nextLine().trim();
        System.out.print("Enter username: ");
        String username = scanner.nextLine().trim();
        System.out.print("Enter password: ");
        String password = scanner.nextLine();
        if (name.isEmpty() || username.isEmpty() || password.isEmpty()) {
            System.out.println("All fields are required.");
            return;
        }
        System.out.println("1. Borrower");
        System.out.println("2. Staff");
        System.out.print("Choose role: ");
        int choice = readInt();
        String role;
        if (choice == 1) {
            role = "Borrower";
        } else if (choice == 2) {
            role = "Staff";
        } else {
            System.out.println("Invalid role.");
            return;
        }
        String sql = "INSERT INTO users "
                + "(userId, name, username, password, role) "
                + "VALUES (?, ?, ?, ?, ?)";
        try ( PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setString(2, name);
            ps.setString(3, username);
            ps.setString(4, password);
            ps.setString(5, role);
            ps.executeUpdate();
            User newUser;
            if (choice == 1) {
                newUser = new Borrower(
                        id, name, username, password,
                        equipmentList, loanList,con);
                
            } else {
                newUser = new Staff(
                        id, name, username, password, "Staff",
                        (ArrayList<Loan>) loanList,
                        (ArrayList<Equipment>) equipmentList);
            }
            users.add(newUser);
            System.out.println("User added successfully.");
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    // 2. Update User
    public void updateUser() {
        System.out.print("Enter user ID: ");
        int id = readInt();
        User user = findUser(id);
        if (user == null) {
            System.out.println("User not found.");
            return;
        }
        System.out.println("Current name: " + user.getName());
        System.out.print("Enter new name: ");
        String newName = scanner.nextLine().trim();
        if (newName.isEmpty()) {
            System.out.println("Name cannot be empty.");
            return;
        }
        String sql = "UPDATE users SET name = ? WHERE userId = ?";
        try ( PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, newName);
            ps.setInt(2, id);
            if (ps.executeUpdate() > 0) {
                user.setName(newName);
                System.out.println("User updated successfully.");
            } else {
                System.out.println("User not found in database.");
            }
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    // 3. Add Equipment
    public void addEquipment() {
        System.out.print("Enter equipment ID: ");
        int id = readInt();
        if (findEquipment(id) != null) {
            System.out.println("Equipment ID already exists.");
            return;
        }
        System.out.print("Enter equipment name: ");
        String name = scanner.nextLine().trim();
        System.out.print("Enter condition (Good/Damaged): ");
        String condition = scanner.nextLine().trim();
        if (name.isEmpty()
                || (!condition.equalsIgnoreCase("Good")
                && !condition.equalsIgnoreCase("Damaged"))) {
            System.out.println("Invalid name or condition.");
            return;
        }
        boolean available = condition.equalsIgnoreCase("Good");
        String sql = "INSERT INTO equipment "
                + "(equipmentId, name, conditionStatus, available) "
                + "VALUES (?, ?, ?, ?)";
        try ( PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setString(2, name);
            ps.setString(3, condition);
            ps.setBoolean(4, available);
            ps.executeUpdate();
            Equipment equipment
                    = new Equipment(id, name, condition, available);
            equipmentList.add(equipment);
            System.out.println("Equipment added successfully.");
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    // 4. Update Equipment
    public void updateEquipment() {
        System.out.print("Enter equipment ID: ");
        int id = readInt();
        Equipment equipment = findEquipment(id);
        if (equipment == null) {
            System.out.println("Equipment not found.");
            return;
        }
        System.out.println("1. Update condition");
        System.out.println("2. Update status");
        System.out.print("Choose option: ");
        int choice = readInt();
        if (choice == 1) {
            System.out.print("Enter condition (Good/Damaged): ");
            String condition = scanner.nextLine().trim();
            if (!condition.equalsIgnoreCase("Good")
                    && !condition.equalsIgnoreCase("Damaged")) {
                System.out.println("Invalid condition.");
                return;
            }
            String sql = "UPDATE equipment "
                    + "SET conditionStatus = ? WHERE equipmentId = ?";
            try ( PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, condition);
                ps.setInt(2, id);
                ps.executeUpdate();
                equipment.updateCondition(condition);
                System.out.println("Condition updated successfully.");
            } catch (SQLException e) {
                System.out.println("Database error: " + e.getMessage());
            }
        } else if (choice == 2) {
            System.out.print(
                    "Enter status (Available/Unavailable/Maintenance): ");
            String status = scanner.nextLine().trim();
            if (!status.equalsIgnoreCase("Available")
                    && !status.equalsIgnoreCase("Unavailable")
                    && !status.equalsIgnoreCase("Maintenance")) {
                System.out.println("Invalid status.");
                return;
            }
            boolean available = status.equalsIgnoreCase("Available");
            String sql = "UPDATE equipment SET available = ? "
                    + "WHERE equipmentId = ?";
            try ( PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setBoolean(1, available);
                ps.setInt(2, id);
                ps.executeUpdate();
                equipment.setStatus(status);
                System.out.println("Status updated successfully.");
            } catch (SQLException e) {
                System.out.println("Database error: " + e.getMessage());
            }
        } else {
            System.out.println("Invalid option.");
        }
    }

    // 5. Generate Report using a separate Thread
    public void generateReport() {
        if (reportThread != null && reportThread.isAlive()) {
            System.out.println("Report is already being generated.");
            return;
        }
        reportReady = false;
        reportContent = "";
        reportThread = new Thread(() -> {
            try {
                StringBuilder report = new StringBuilder();
                report.append(
                        "Loan ID,Borrower ID,Equipment ID,"
                        + "Request Date,Due Date,Return Date,"
                        + "Status,Overdue Days\n");
                for (Loan loan : loanList) {
                    report.append(loan.getLoanId()).append(",");
                    report.append(loan.getBorrowerId()).append(",");
                    report.append(loan.getEquipmentId()).append(",");
                    report.append(loan.getRequestDate()).append(",");
                    report.append(loan.getDueDate()).append(",");
                    report.append(
                            loan.getReturnDate() == null
                            ? "" : loan.getReturnDate()).append(",");
                    report.append(loan.getStatus()).append(",");
                    report.append(loan.calculateOverdueDays()).append("\n");
                }
                reportContent = report.toString();
                reportReady = true;
                System.out.println("\nReport generated successfully.");
            } catch (Exception e) {
                reportReady = false;
                System.out.println(
                        "\nError generating report: " + e.getMessage());
            }
        });
        reportThread.start();
        System.out.println(
                "Report generation started. You can continue using the menu.");
    }

    // 6. Export Report using File I/O
    public void exportReport() {
        if (reportThread == null) {
            System.out.println("Generate a report first.");
            return;
        }
        if (reportThread.isAlive()) {
            System.out.println(
                    "Report is still generating. Please try again later.");
            return;
        }
        if (!reportReady) {
            System.out.println(
                    "Report is unavailable. Generate it again.");
            return;
        }
        System.out.print(
                "Enter file name (press Enter for loan_report.csv): ");
        String fileName = scanner.nextLine().trim();
        if (fileName.isEmpty()) {
            fileName = "loan_report.csv";
        } else if (!fileName.toLowerCase().endsWith(".csv")) {
            fileName += ".csv";
        }
        try ( FileWriter writer = new FileWriter(fileName)) {
            writer.write(reportContent);
            System.out.println(
                    "Report exported successfully: " + fileName);
        } catch (IOException e) {
            System.out.println(
                    "Error exporting report: " + e.getMessage());
        }
    }

    // 7. Show Admin Menu
    @Override
    public void showMenu() {
        int choice;
        do {
            System.out.println("\n===== Admin Menu =====");
            System.out.println("1. Add User");
            System.out.println("2. Update User");
            System.out.println("3. Add Equipment");
            System.out.println("4. Update Equipment");
            System.out.println("5. Generate Report");
            System.out.println("6. Export Report");
            System.out.println("7. View Users");
            System.out.println("8. View Equipment");
            System.out.println("9. View Loans");
            System.out.println("0. Logout");
            System.out.print("Choose an option: ");
            choice = readInt();
            switch (choice) {
                case 1:
                    addUser();
                    break;
                case 2:
                    updateUser();
                    break;
                case 3:
                    addEquipment();
                    break;
                case 4:
                    updateEquipment();
                    break;
                case 5:
                    generateReport();
                    break;
                case 6:
                    exportReport();
                    break;
                case 7:
                    for (User user : users) {
                        System.out.println(
                                user.getUserId() + " - "
                                + user.getName() + " - "
                                + user.getRole());
                    }
                    break;
                case 8:
                    for (Equipment equipment : equipmentList) {
                        equipment.displayEquipment();
                        System.out.println("--------------------");
                    }
                    break;
                case 9:
                    for (Loan loan : loanList) {
                        System.out.println(
                                "Loan ID: " + loan.getLoanId()
                                + ", Borrower ID: " + loan.getBorrowerId()
                                + ", Equipment ID: " + loan.getEquipmentId()
                                + ", Status: " + loan.getStatus());
                    }
                    break;
                case 0:
                    System.out.println("Logging out...");
                    break;
                default:
                    System.out.println("Invalid option.");
            }
        } while (choice != 0);
    }

    private User findUser(int id) {
        for (User user : users) {
            if (user.getUserId() == id) {
                return user;
            }
        }
        return null;
    }

    private Equipment findEquipment(int id) {
        for (Equipment equipment : equipmentList) {
            if (equipment.getID() == id) {
                return equipment;
            }
        }
        return null;
    }

    private int readInt() {
        while (true) {
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.print("Enter a valid number: ");
            }
        }
    }
}