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
import java.time.temporal.ChronoUnit;

public class Loan {

    private int loanId;
    private int borrowerId;
    private int equipmentId;

    private LocalDate requestDate;
    private LocalDate dueDate;
    private LocalDate returnDate;

    private String status;
    
    private LoanNote note = new LoanNote();

    
    public Loan(int loanId, int borrowerId, int equipmentId,LocalDate requestDate, LocalDate dueDate){

        if (!validateDates(requestDate, dueDate, null)) {
            throw new IllegalArgumentException("Invalid dates.");
        }

        this.loanId = loanId;
        this.borrowerId = borrowerId;
        this.equipmentId = equipmentId;
        this.requestDate = requestDate;
        this.dueDate = dueDate;
        this.returnDate = null;
        this.status = "Pending";
    }
    
    public int getLoanId() {
        return loanId;
    }

    public int getBorrowerId() {
        return borrowerId;
    }

    public int getEquipmentId() {
        return equipmentId;
    }

    public LocalDate getRequestDate() {
        return requestDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public String getStatus() {
        return status;
    }
    
    public String getNote() {
    return note.getText();
}

public void setNote(String text) {
    note.setText(text);
}

    
    public void createRequest() {
        if (status.equals("Pending")) {
            System.out.println("Borrowing request created successfully." );
        } else {
            System.out.println("Cannot create the request.");
        }
    }

 
    public boolean approveLoan() {
        if (status.equals("Pending")) {
            status = "Approved";

            System.out.println("Loan approved successfully.");
            return true;

        }
        System.out.println("Only pending requests can be approved.");
        return false;

    }

    
    public boolean cancelLoan() {
        if (status.equals("Pending")) {
            status = "Cancelled";
          
        return true;
        }
            return false;
    }

    
    public boolean issueLoan() {
        if (status.equals("Approved")) {
            status = "Issued";

            System.out.println("Equipment issued successfully.");
            return true;

        }
        System.out.println( "Only approved loans can be issued.");
        return false;

    }

   
    public boolean returnLoan() {
        if (!status.equals("Issued")) {
            System.out.println(  "Only issued loans can be returned.");
            return false;
        }

        LocalDate today = LocalDate.now();

        if (!validateDates(requestDate, dueDate, today)) {
            System.out.println("Invalid return date.");
            return false;
        }

        returnDate = today;
        status = "Returned";

        System.out.println("Equipment returned successfully.");
        return true;
    }

   
   public int calculateOverdueDays() {
    LocalDate endDate;

    if (status.equals("Returned")) {
        endDate = returnDate;
    } else if (status.equals("Issued")) {
        endDate = LocalDate.now();
    } else {
        return 0;
    }

    return (int) Math.max(
        0,
        ChronoUnit.DAYS.between(dueDate, endDate)
    );
}

    
    public boolean validateDates(LocalDate requestDate,LocalDate dueDate, LocalDate returnDate) 
    {
        if (requestDate == null || dueDate == null) {
            return false;
        }
        if (dueDate.isBefore(requestDate)) {
            return false;
        }

        if (returnDate != null) {
            if (returnDate.isBefore(requestDate)  || returnDate.isAfter(LocalDate.now())){
                return false;}    
        }

        return true;
    }

   
}
