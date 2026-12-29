/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Equipment_Loan_System;

/**
 *
 * @author Retaa
 */
public class Equipment implements Loanable {

private int equipmentId;
private String name;
private String condition;
private boolean available;

public Equipment(int equipmentId, String name,
String condition, boolean available) {
this.equipmentId = equipmentId;
this.name = name;
this.condition = condition;
this.available = available;
}

public int getID() {
return equipmentId;
}

public String getName() {
return name;
}

public String getCondition() {
return condition;
}

public boolean isAvailable() {
return available;
}

public void updateCondition(String condition) {
if (condition != null && !condition.trim().isEmpty()) {
this.condition = condition;

if (condition.equalsIgnoreCase("Damaged")) {
available = false;
}
} else {
System.out.println("Invalid condition.");
}
}

public String getStatus() {
if ("Damaged".equalsIgnoreCase(condition)) {
return "Maintenance";
}

return available ? "Available" : "Unavailable";
}

public void setStatus(String status) {
if ("Available".equalsIgnoreCase(status)) {
available = true;
} else if ("Unavailable".equalsIgnoreCase(status)) {
available = false;
} else if ("Maintenance".equalsIgnoreCase(status)) {
available = false;
condition = "Damaged";
} else {
System.out.println("Invalid status.");
}
}

@Override
public void borrow() {
if (isAvailable()) {
available = false;
} else {
System.out.println("Equipment is not available.");
}
}

@Override
public void returnEquipment() {
if (!available && !"Damaged".equalsIgnoreCase(condition)) {
available = true;
} else if ("Damaged".equalsIgnoreCase(condition)) {
available = false;
System.out.println("Equipment sent to Maintenance.");
} else {
System.out.println("Equipment cannot be returned twice.");
}
}

public void displayEquipment() {
System.out.println("Equipment ID: " + equipmentId);
System.out.println("Name: " + name);
System.out.println("Condition: " + condition);
System.out.println("Available: " + available);
System.out.println("Status: " + getStatus());
}

public void displayInfo() {
displayEquipment();
}
}