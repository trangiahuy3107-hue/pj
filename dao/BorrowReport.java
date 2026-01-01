package dao;

import java.util.Date;

public class BorrowReport {

    private String studentId;
    private String bookId;
    private Date borrowDate;
    private Date dueDate;      // hạn trả
    private Date returnDate;
    private int quantity;
    private int borrowDays;    // số ngày mượn

    public BorrowReport(String studentId, String bookId,
                        Date borrowDate, Date dueDate, Date returnDate,
                        int quantity, int borrowDays) {
        this.studentId = studentId;
        this.bookId = bookId;
        this.borrowDate = borrowDate;
        this.dueDate = dueDate;
        this.returnDate = returnDate;
        this.quantity = quantity;
        this.borrowDays = borrowDays;
    }

    public String getStudentId() {
        return studentId;
    }

    public String getBookId() {
        return bookId;
    }

    public Date getBorrowDate() {
        return borrowDate;
    }

    public Date getDueDate() {
        return dueDate;
    }

    public Date getReturnDate() {
        return returnDate;
    }

    public int getQuantity() {
        return quantity;
    }

    public int getBorrowDays() {
        return borrowDays;
    }
}
