/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Equipment_Loan_System;

/**
 *
 * @author Retaa
 */
public abstract class User {

private int userId;
private String name;
private String username;
private String password;
private String role;

public User(int userId, String name, String username, String password, String role) {
 this.userId = userId;
this.name = name;
this.username = username;
 this.password = password;
this.role = role;
 } 

public int getUserId() {
return userId;
} 

public String getName() {
 return name;
}

public String getRole() {
return role;
 } 
 

public void setName(String name) {
 this.name = name;
 }

public abstract void showMenu();
}

