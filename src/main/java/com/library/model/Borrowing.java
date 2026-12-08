package com.library.model;

import com.library.util.DateUtil;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class Borrowing extends BaseEntity {
    private static final long serialVersionUID = 1L;

    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_BORROWED = "BORROWED";
    public static final String STATUS_RETURNED = "RETURNED";
    public static final String STATUS_OVERDUE = "OVERDUE";
    public static final String STATUS_REJECTED = "REJECTED";

    private int borrowId;
    private int userId;
    private int bookId;
    private Timestamp borrowDate;
    private Timestamp dueDate;
    private Timestamp returnDate;
    private String status; // 'PENDING', 'BORROWED', 'RETURNED', 'OVERDUE', 'REJECTED'
    private BigDecimal fineAmount;
    private String notes;

    // Joined relationship properties for rich UI display
    private Book book;
    private User user;

    public Borrowing() {
        this.fineAmount = BigDecimal.ZERO;
        this.status = STATUS_BORROWED;
    }

    public Borrowing(int borrowId, int userId, int bookId, Timestamp borrowDate, Timestamp dueDate,
                     Timestamp returnDate, String status, BigDecimal fineAmount, String notes) {
        this.borrowId = borrowId;
        this.userId = userId;
        this.bookId = bookId;
        this.borrowDate = borrowDate;
        this.dueDate = dueDate;
        this.returnDate = returnDate;
        this.status = status;
        this.fineAmount = fineAmount != null ? fineAmount : BigDecimal.ZERO;
        this.notes = notes;
    }

    public int getBorrowId() {
        return borrowId;
    }

    public void setBorrowId(int borrowId) {
        this.borrowId = borrowId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public int getBookId() {
        return bookId;
    }

    public void setBookId(int bookId) {
        this.bookId = bookId;
    }

    public Timestamp getBorrowDate() {
        return borrowDate;
    }

    public void setBorrowDate(Timestamp borrowDate) {
        this.borrowDate = borrowDate;
    }

    public Timestamp getDueDate() {
        return dueDate;
    }

    public void setDueDate(Timestamp dueDate) {
        this.dueDate = dueDate;
    }

    public Timestamp getReturnDate() {
        return returnDate;
    }

    public void setReturnDate(Timestamp returnDate) {
        this.returnDate = returnDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public BigDecimal getFineAmount() {
        return fineAmount;
    }

    public void setFineAmount(BigDecimal fineAmount) {
        this.fineAmount = fineAmount;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public Book getBook() {
        return book;
    }

    public void setBook(Book book) {
        this.book = book;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public boolean isPending() {
        return STATUS_PENDING.equalsIgnoreCase(this.status);
    }

    public boolean isRejected() {
        return STATUS_REJECTED.equalsIgnoreCase(this.status);
    }

    public boolean isReturned() {
        return STATUS_RETURNED.equalsIgnoreCase(this.status);
    }

    public boolean isActiveLoan() {
        return STATUS_BORROWED.equalsIgnoreCase(this.status) || STATUS_OVERDUE.equalsIgnoreCase(this.status);
    }

    public boolean isOverdue() {
        if (isReturned() || isPending() || isRejected()) {
            return false;
        }
        return STATUS_OVERDUE.equalsIgnoreCase(this.status) ||
                (dueDate != null && dueDate.before(new Timestamp(System.currentTimeMillis())));
    }

    /**
     * Due-date tracking helper: positive if days remaining, negative if overdue.
     */
    public long getDaysRemaining() {
        if (dueDate == null || isReturned() || isRejected()) {
            return 0;
        }
        long diffMillis = dueDate.getTime() - System.currentTimeMillis();
        return diffMillis / (1000L * 60 * 60 * 24);
    }

    public long getOverdueDaysCount() {
        if (!isOverdue() || dueDate == null) {
            return 0;
        }
        return Math.max(1, DateUtil.calculateOverdueDays(dueDate, returnDate));
    }

    public BigDecimal getEstimatedFine() {
        if (isReturned()) {
            return fineAmount != null ? fineAmount : BigDecimal.ZERO;
        }
        if (isOverdue()) {
            long days = DateUtil.calculateOverdueDays(dueDate, null);
            BigDecimal computed = DateUtil.calculateFine(days);
            if (fineAmount != null && fineAmount.compareTo(computed) > 0) {
                return fineAmount;
            }
            return computed;
        }
        return fineAmount != null ? fineAmount : BigDecimal.ZERO;
    }

    @Override
    public String getEntitySummary() {
        return "Loan #" + borrowId + " [" + status + "]";
    }
}
