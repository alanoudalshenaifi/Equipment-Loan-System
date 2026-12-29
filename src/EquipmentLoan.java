/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package Equipment_Loan_System;

/**
 *
 * @author Retaa
 */
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class EquipmentLoan<T> {

    static Scanner input = new Scanner(System.in);
    static List<User> users = new ArrayList<>();
    static ArrayList<Equipment> equipmentList = new ArrayList<>();
    static ArrayList<Loan> loanList = new ArrayList<>();
    private List<T> items = new ArrayList<>();

    public void addItem(T item) {
        items.add(item);
    }

    public List<T> getItems() {
        return items;
    }

    public static void main(String[] args) {
        System.out.println("=================================");
        System.out.println("       EQUIPMENT LOAN SYSTEM");
        System.out.println("=================================");
        System.out.print("MySQL password: ");
        String password = input.nextLine();

        try ( Connection con = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/EquipmentLoanDB", "root", password)) {
            System.out.println("\nDatabase connected successfully!");
            loadData(con);

            EquipmentLoan<Equipment> manager = new EquipmentLoan<>();

            for (Equipment equipment : equipmentList) {
                manager.addItem(equipment);
            }
            while (true) {
                System.out.println("\n========== MAIN MENU ==========");
                System.out.println("1. Login");
                System.out.println("2. Exit");
                System.out.println("===============================");
                System.out.print("Enter your choice: ");
                String choice = input.nextLine();

                if (choice.equals("1")) {
                    login(con);
                } else if (choice.equals("2")) {
                    System.out.println("Goodbye!");
                    break;
                } else {
                    System.out.println("Invalid choice.");
                }
            }
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    static void loadData(Connection con) throws SQLException {
        Statement st = con.createStatement();
        ResultSet rs = st.executeQuery("SELECT * FROM equipment");
        while (rs.next()) {
            equipmentList.add(new Equipment(
                    rs.getInt("equipmentId"), rs.getString("name"),
                    rs.getString("conditionStatus"), rs.getBoolean("available")));
        }
        rs.close();

        rs = st.executeQuery("SELECT * FROM loans");
        while (rs.next()) {
            LocalDate request = rs.getDate("requestDate").toLocalDate();
            LocalDate due = rs.getDate("dueDate").toLocalDate();
            Loan loan = new Loan(rs.getInt("loanId"), rs.getInt("borrowerId"),
                    rs.getInt("equipmentId"), request, due);
            String status = rs.getString("status");
            if (status.equalsIgnoreCase("Approved")) {
                loan.approveLoan();
            } else if (status.equalsIgnoreCase("Issued")) {
                loan.approveLoan();
                loan.issueLoan();
            } else if (status.equalsIgnoreCase("Cancelled")) {
                loan.cancelLoan();
            } else if (!status.equalsIgnoreCase("Pending")) {
                continue;
            }
            loanList.add(loan);
        }
        rs.close();

        rs = st.executeQuery("SELECT * FROM users");
        while (rs.next()) {
            int id = rs.getInt("userId");
            String name = rs.getString("name");
            String username = rs.getString("username");
            String pass = rs.getString("password");
            String role = rs.getString("role");

            if (role.equalsIgnoreCase("Admin")) {
                users.add(new Admin(id, name, username, pass,
                        users, equipmentList, loanList, con));
            } else if (role.equalsIgnoreCase("Staff")) {
                users.add(new Staff(id, name, username, pass, role,
                        loanList, equipmentList));
            } else if (role.equalsIgnoreCase("Student") || role.equalsIgnoreCase("Borrower")) {
                users.add(new Borrower(id, name, username, pass,
                        equipmentList, loanList, con));
            }
        }
        rs.close();
        st.close();
    }

    static void login(Connection con) throws SQLException {
        System.out.print("Username: ");
        String username = input.nextLine();
        System.out.print("Password: ");
        String password = input.nextLine();

        String sql = "SELECT userId FROM users WHERE username = ? AND password = ?";
        try ( PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            try ( ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int id = rs.getInt("userId");
                    for (User user : users) {
                        if (user.getUserId() == id) {
                            System.out.println("\nLogin successful!");
                            System.out.println("Welcome " + user.getName() + "!");
                            user.showMenu();
                            return;
                        }
                    }
                }
            }
        }
        System.out.println("Invalid login.");
    }
}
