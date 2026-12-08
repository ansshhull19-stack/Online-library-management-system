package com.library.dao;

import com.library.config.DBConnection;
import com.library.model.Book;
import com.library.model.Borrowing;
import com.library.model.User;
import com.library.util.DateUtil;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class BorrowingDAO implements GenericDAO<Borrowing> {

    private static final Logger LOGGER = Logger.getLogger(BorrowingDAO.class.getName());
    public static final int MAX_ACTIVE_AND_PENDING_LOANS = 5;

    public enum BorrowResult {
        SUCCESS,
        OUT_OF_STOCK,
        ALREADY_BORROWED,
        LIMIT_EXCEEDED,
        USER_NOT_FOUND,
        BOOK_NOT_FOUND,
        INVALID_STATUS,
        DATABASE_ERROR
    }

    public static class BorrowOperationStatus {
        private final BorrowResult result;
        private final String message;
        private final Timestamp dueDate;
        private final int borrowId;

        public BorrowOperationStatus(BorrowResult result, String message, Timestamp dueDate) {
            this(result, message, dueDate, 0);
        }

        public BorrowOperationStatus(BorrowResult result, String message, Timestamp dueDate, int borrowId) {
            this.result = result;
            this.message = message;
            this.dueDate = dueDate;
            this.borrowId = borrowId;
        }

        public BorrowResult getResult() { return result; }
        public String message() { return message; }
        public Timestamp getDueDate() { return dueDate; }
        public int getBorrowId() { return borrowId; }
        public boolean isSuccess() { return result == BorrowResult.SUCCESS; }
    }

    /**
     * Submits a student book issue request (status = 'PENDING') for librarian approval.
     * Prevents duplicate active/pending requests and enforces stock and max loan limits.
     */
    public BorrowOperationStatus requestIssue(int userId, int bookId, int loanDays, String notes) {
        String checkDuplicateSql = "SELECT COUNT(*) FROM borrowings WHERE user_id = ? AND book_id = ? AND status IN ('PENDING', 'BORROWED', 'OVERDUE')";
        String checkLimitSql = "SELECT COUNT(*) FROM borrowings WHERE user_id = ? AND status IN ('PENDING', 'BORROWED', 'OVERDUE')";
        String checkBookSql = "SELECT title, available_copies FROM books WHERE book_id = ?";
        String insertSql = "INSERT INTO borrowings (user_id, book_id, borrow_date, due_date, status, fine_amount, notes) " +
                           "VALUES (?, ?, NOW(), ?, 'PENDING', 0.00, ?)";

        int days = loanDays > 0 ? loanDays : DateUtil.DEFAULT_LOAN_PERIOD_DAYS;
        Timestamp expectedDueDate = DateUtil.calculateDueDate(days);

        try (Connection conn = DBConnection.getConnection()) {
            try (PreparedStatement dupStmt = conn.prepareStatement(checkDuplicateSql)) {
                dupStmt.setInt(1, userId);
                dupStmt.setInt(2, bookId);
                try (ResultSet rs = dupStmt.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        return new BorrowOperationStatus(BorrowResult.ALREADY_BORROWED,
                                "You already have a pending request or active loan for this book.", null);
                    }
                }
            }

            try (PreparedStatement limitStmt = conn.prepareStatement(checkLimitSql)) {
                limitStmt.setInt(1, userId);
                try (ResultSet rs = limitStmt.executeQuery()) {
                    if (rs.next() && rs.getInt(1) >= MAX_ACTIVE_AND_PENDING_LOANS) {
                        return new BorrowOperationStatus(BorrowResult.LIMIT_EXCEEDED,
                                "Loan limit reached (max " + MAX_ACTIVE_AND_PENDING_LOANS + " active/pending requests).", null);
                    }
                }
            }

            String bookTitle;
            try (PreparedStatement bookStmt = conn.prepareStatement(checkBookSql)) {
                bookStmt.setInt(1, bookId);
                try (ResultSet rs = bookStmt.executeQuery()) {
                    if (!rs.next()) {
                        return new BorrowOperationStatus(BorrowResult.BOOK_NOT_FOUND, "Book not found in catalog.", null);
                    }
                    bookTitle = rs.getString("title");
                    if (rs.getInt("available_copies") <= 0) {
                        return new BorrowOperationStatus(BorrowResult.OUT_OF_STOCK,
                                "Sorry, no copies of '" + bookTitle + "' are currently available.", null);
                    }
                }
            }

            try (PreparedStatement insertStmt = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
                insertStmt.setInt(1, userId);
                insertStmt.setInt(2, bookId);
                insertStmt.setTimestamp(3, expectedDueDate);
                insertStmt.setString(4, (notes != null && !notes.isBlank()) ? notes.trim() : "Issue request submitted by student");
                int rows = insertStmt.executeUpdate();
                int generatedId = 0;
                if (rows > 0) {
                    try (ResultSet gk = insertStmt.getGeneratedKeys()) {
                        if (gk.next()) generatedId = gk.getInt(1);
                    }
                }
                return new BorrowOperationStatus(BorrowResult.SUCCESS,
                        "Issue request submitted for '" + bookTitle + "'. Awaiting admin approval.",
                        expectedDueDate, generatedId);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error submitting issue request", e);
            return new BorrowOperationStatus(BorrowResult.DATABASE_ERROR,
                    "A database error occurred while submitting your issue request.", null);
        }
    }

    /**
     * Admin action: Approves a PENDING issue request atomically, decrementing available copies
     * and assigning the official 14-day due date.
     */
    public BorrowOperationStatus approveIssueRequest(int borrowId, String adminNote) {
        String selectLoanSql = "SELECT book_id, status FROM borrowings WHERE borrow_id = ? FOR UPDATE";
        String lockBookSql = "SELECT available_copies, title FROM books WHERE book_id = ? FOR UPDATE";
        String decrementBookSql = "UPDATE books SET available_copies = available_copies - 1 WHERE book_id = ?";
        String approveLoanSql = "UPDATE borrowings SET status = 'BORROWED', borrow_date = NOW(), due_date = ?, notes = ? WHERE borrow_id = ?";

        Timestamp dueDate = DateUtil.calculateDueDate(DateUtil.DEFAULT_LOAN_PERIOD_DAYS);
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            int bookId;
            String currentStatus;
            try (PreparedStatement selectStmt = conn.prepareStatement(selectLoanSql)) {
                selectStmt.setInt(1, borrowId);
                try (ResultSet rs = selectStmt.executeQuery()) {
                    if (!rs.next()) {
                        conn.rollback();
                        return new BorrowOperationStatus(BorrowResult.BOOK_NOT_FOUND, "Issue request not found.", null);
                    }
                    bookId = rs.getInt("book_id");
                    currentStatus = rs.getString("status");
                }
            }

            if (!Borrowing.STATUS_PENDING.equalsIgnoreCase(currentStatus)) {
                conn.rollback();
                return new BorrowOperationStatus(BorrowResult.INVALID_STATUS,
                        "Only PENDING requests can be approved (current status: " + currentStatus + ").", null);
            }

            String bookTitle;
            try (PreparedStatement lockBookStmt = conn.prepareStatement(lockBookSql)) {
                lockBookStmt.setInt(1, bookId);
                try (ResultSet rs = lockBookStmt.executeQuery()) {
                    if (!rs.next()) {
                        conn.rollback();
                        return new BorrowOperationStatus(BorrowResult.BOOK_NOT_FOUND, "Book no longer exists.", null);
                    }
                    bookTitle = rs.getString("title");
                    if (rs.getInt("available_copies") <= 0) {
                        conn.rollback();
                        return new BorrowOperationStatus(BorrowResult.OUT_OF_STOCK,
                                "Cannot approve: no available copies remaining for '" + bookTitle + "'.", null);
                    }
                }
            }

            try (PreparedStatement decStmt = conn.prepareStatement(decrementBookSql)) {
                decStmt.setInt(1, bookId);
                decStmt.executeUpdate();
            }

            try (PreparedStatement appStmt = conn.prepareStatement(approveLoanSql)) {
                appStmt.setTimestamp(1, dueDate);
                appStmt.setString(2, (adminNote != null && !adminNote.isBlank()) ? adminNote.trim() : "Approved by Librarian");
                appStmt.setInt(3, borrowId);
                appStmt.executeUpdate();
            }

            conn.commit();
            return new BorrowOperationStatus(BorrowResult.SUCCESS,
                    "Issue request #" + borrowId + " approved for '" + bookTitle + "'. Due: " + DateUtil.formatDate(dueDate),
                    dueDate, borrowId);
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error approving issue request #" + borrowId, e);
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ignored) {}
            }
            return new BorrowOperationStatus(BorrowResult.DATABASE_ERROR, "Database error while approving issue request.", null);
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); conn.close(); } catch (SQLException ignored) {}
            }
        }
    }

    /**
     * Admin action: Rejects a PENDING issue request without modifying book inventory.
     */
    public boolean rejectIssueRequest(int borrowId, String reason) {
        String sql = "UPDATE borrowings SET status = 'REJECTED', notes = ? WHERE borrow_id = ? AND status = 'PENDING'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, (reason != null && !reason.isBlank()) ? reason.trim() : "Rejected by Librarian");
            stmt.setInt(2, borrowId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error rejecting issue request #" + borrowId, e);
        }
        return false;
    }

    /**
     * Executes an atomic direct book loan operation.
     * Decrements available book copies and inserts a BORROWED record within a database transaction.
     */
    public BorrowOperationStatus borrowBook(int userId, int bookId, int loanDays) {
        String checkLoanSql = "SELECT COUNT(*) FROM borrowings WHERE user_id = ? AND book_id = ? AND status IN ('PENDING', 'BORROWED', 'OVERDUE')";
        String lockBookSql = "SELECT available_copies, total_copies FROM books WHERE book_id = ? FOR UPDATE";
        String updateBookSql = "UPDATE books SET available_copies = available_copies - 1 WHERE book_id = ?";
        String insertBorrowSql = "INSERT INTO borrowings (user_id, book_id, borrow_date, due_date, status, fine_amount, notes) " +
                                 "VALUES (?, ?, NOW(), ?, 'BORROWED', 0.00, 'Direct checkout')";

        Timestamp dueDate = DateUtil.calculateDueDate(loanDays > 0 ? loanDays : DateUtil.DEFAULT_LOAN_PERIOD_DAYS);

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement checkStmt = conn.prepareStatement(checkLoanSql)) {
                checkStmt.setInt(1, userId);
                checkStmt.setInt(2, bookId);
                try (ResultSet rs = checkStmt.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        conn.rollback();
                        return new BorrowOperationStatus(BorrowResult.ALREADY_BORROWED,
                                "You already have an active loan or pending request for this book.", null);
                    }
                }
            }

            int availableCopies;
            try (PreparedStatement lockStmt = conn.prepareStatement(lockBookSql)) {
                lockStmt.setInt(1, bookId);
                try (ResultSet rs = lockStmt.executeQuery()) {
                    if (!rs.next()) {
                        conn.rollback();
                        return new BorrowOperationStatus(BorrowResult.BOOK_NOT_FOUND, "Book not found in library.", null);
                    }
                    availableCopies = rs.getInt("available_copies");
                }
            }

            if (availableCopies <= 0) {
                conn.rollback();
                return new BorrowOperationStatus(BorrowResult.OUT_OF_STOCK,
                        "Sorry, no copies of this book are currently available.", null);
            }

            try (PreparedStatement updateStmt = conn.prepareStatement(updateBookSql)) {
                updateStmt.setInt(1, bookId);
                updateStmt.executeUpdate();
            }

            int generatedId = 0;
            try (PreparedStatement insertStmt = conn.prepareStatement(insertBorrowSql, Statement.RETURN_GENERATED_KEYS)) {
                insertStmt.setInt(1, userId);
                insertStmt.setInt(2, bookId);
                insertStmt.setTimestamp(3, dueDate);
                insertStmt.executeUpdate();
                try (ResultSet gk = insertStmt.getGeneratedKeys()) {
                    if (gk.next()) generatedId = gk.getInt(1);
                }
            }

            conn.commit();
            return new BorrowOperationStatus(BorrowResult.SUCCESS,
                    "Book successfully borrowed! Due date: " + DateUtil.formatDate(dueDate), dueDate, generatedId);

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error during borrow transaction", e);
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ignored) {}
            }
            return new BorrowOperationStatus(BorrowResult.DATABASE_ERROR, "A database error occurred while borrowing.", null);
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); conn.close(); } catch (SQLException ignored) {}
            }
        }
    }

    /**
     * Executes an atomic return operation for BORROWED/OVERDUE books.
     * Updates borrowing record status and increments book available copies.
     */
    public boolean returnBook(int borrowId, int userId, boolean isAdmin) {
        String selectBorrowSql = "SELECT book_id, due_date, status FROM borrowings WHERE borrow_id = ? " +
                                 (isAdmin ? "" : "AND user_id = ? ") + "FOR UPDATE";
        String updateBorrowSql = "UPDATE borrowings SET return_date = NOW(), status = 'RETURNED', fine_amount = ? WHERE borrow_id = ?";
        String updateBookSql = "UPDATE books SET available_copies = LEAST(total_copies, available_copies + 1) WHERE book_id = ?";

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            int bookId;
            Timestamp dueDate;
            String status;

            try (PreparedStatement selectStmt = conn.prepareStatement(selectBorrowSql)) {
                selectStmt.setInt(1, borrowId);
                if (!isAdmin) {
                    selectStmt.setInt(2, userId);
                }
                try (ResultSet rs = selectStmt.executeQuery()) {
                    if (!rs.next()) {
                        conn.rollback();
                        return false;
                    }
                    bookId = rs.getInt("book_id");
                    dueDate = rs.getTimestamp("due_date");
                    status = rs.getString("status");
                }
            }

            if (!Borrowing.STATUS_BORROWED.equalsIgnoreCase(status) && !Borrowing.STATUS_OVERDUE.equalsIgnoreCase(status)) {
                conn.rollback();
                return false;
            }

            Timestamp now = new Timestamp(System.currentTimeMillis());
            long overdueDays = DateUtil.calculateOverdueDays(dueDate, now);
            BigDecimal fine = DateUtil.calculateFine(overdueDays);

            try (PreparedStatement updateBorrowStmt = conn.prepareStatement(updateBorrowSql)) {
                updateBorrowStmt.setBigDecimal(1, fine);
                updateBorrowStmt.setInt(2, borrowId);
                updateBorrowStmt.executeUpdate();
            }

            try (PreparedStatement updateBookStmt = conn.prepareStatement(updateBookSql)) {
                updateBookStmt.setInt(1, bookId);
                updateBookStmt.executeUpdate();
            }

            conn.commit();
            return true;

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error during return transaction", e);
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ignored) {}
            }
            return false;
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); conn.close(); } catch (SQLException ignored) {}
            }
        }
    }

    @Override
    public Borrowing findById(int borrowId) {
        String sql = "SELECT b.borrow_id, b.user_id, b.book_id, b.borrow_date, b.due_date, b.return_date, " +
                     "b.status, b.fine_amount, b.notes, u.username, u.full_name, u.email, " +
                     "bk.title, bk.author, bk.isbn, bk.category, bk.location_shelf " +
                     "FROM borrowings b " +
                     "JOIN users u ON b.user_id = u.user_id " +
                     "JOIN books bk ON b.book_id = bk.book_id WHERE b.borrow_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, borrowId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Borrowing item = mapRowToBorrowing(rs);
                    User u = new User();
                    u.setUserId(rs.getInt("user_id"));
                    u.setUsername(rs.getString("username"));
                    u.setFullName(rs.getString("full_name"));
                    u.setEmail(rs.getString("email"));
                    item.setUser(u);

                    Book bk = new Book();
                    bk.setBookId(rs.getInt("book_id"));
                    bk.setTitle(rs.getString("title"));
                    bk.setAuthor(rs.getString("author"));
                    bk.setIsbn(rs.getString("isbn"));
                    bk.setCategory(rs.getString("category"));
                    bk.setLocationShelf(rs.getString("location_shelf"));
                    item.setBook(bk);
                    return item;
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding borrowing ID: " + borrowId, e);
        }
        return null;
    }

    @Override
    public List<Borrowing> findAll() {
        return getAllBorrowings("ALL");
    }

    @Override
    public boolean save(Borrowing entity) {
        return requestIssue(entity.getUserId(), entity.getBookId(), DateUtil.DEFAULT_LOAN_PERIOD_DAYS, entity.getNotes()).isSuccess();
    }

    @Override
    public boolean update(Borrowing entity) {
        String sql = "UPDATE borrowings SET status = ?, notes = ?, fine_amount = ? WHERE borrow_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, entity.getStatus());
            stmt.setString(2, entity.getNotes());
            stmt.setBigDecimal(3, entity.getFineAmount());
            stmt.setInt(4, entity.getBorrowId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error updating borrowing #" + entity.getBorrowId(), e);
        }
        return false;
    }

    @Override
    public boolean delete(int borrowId) {
        String sql = "DELETE FROM borrowings WHERE borrow_id = ? AND status IN ('PENDING', 'REJECTED')";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, borrowId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error deleting borrowing #" + borrowId, e);
        }
        return false;
    }

    public List<Borrowing> getUserBorrowings(int userId) {
        List<Borrowing> list = new ArrayList<>();
        String sql = "SELECT b.borrow_id, b.user_id, b.book_id, b.borrow_date, b.due_date, b.return_date, " +
                     "b.status, b.fine_amount, b.notes, " +
                     "bk.title, bk.author, bk.isbn, bk.category, bk.location_shelf " +
                     "FROM borrowings b " +
                     "JOIN books bk ON b.book_id = bk.book_id " +
                     "WHERE b.user_id = ? " +
                     "ORDER BY b.borrow_date DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Borrowing item = mapRowToBorrowing(rs);

                    Book bk = new Book();
                    bk.setBookId(rs.getInt("book_id"));
                    bk.setTitle(rs.getString("title"));
                    bk.setAuthor(rs.getString("author"));
                    bk.setIsbn(rs.getString("isbn"));
                    bk.setCategory(rs.getString("category"));
                    bk.setLocationShelf(rs.getString("location_shelf"));
                    item.setBook(bk);

                    list.add(item);
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error retrieving loans for userId: " + userId, e);
        }
        return list;
    }

    public List<Borrowing> getAllBorrowings(String statusFilter) {
        List<Borrowing> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT b.borrow_id, b.user_id, b.book_id, b.borrow_date, b.due_date, b.return_date, " +
                "b.status, b.fine_amount, b.notes, " +
                "u.username, u.full_name, u.email, " +
                "bk.title, bk.author, bk.isbn, bk.category " +
                "FROM borrowings b " +
                "JOIN users u ON b.user_id = u.user_id " +
                "JOIN books bk ON b.book_id = bk.book_id ");

        if (statusFilter != null && !statusFilter.trim().isEmpty() && !"ALL".equalsIgnoreCase(statusFilter)) {
            sql.append("WHERE b.status = ? ");
        }
        sql.append("ORDER BY CASE WHEN b.status = 'PENDING' THEN 0 WHEN b.status = 'OVERDUE' THEN 1 ELSE 2 END, b.borrow_date DESC");

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {
            if (statusFilter != null && !statusFilter.trim().isEmpty() && !"ALL".equalsIgnoreCase(statusFilter)) {
                stmt.setString(1, statusFilter.trim().toUpperCase());
            }
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Borrowing item = mapRowToBorrowing(rs);

                    User u = new User();
                    u.setUserId(rs.getInt("user_id"));
                    u.setUsername(rs.getString("username"));
                    u.setFullName(rs.getString("full_name"));
                    u.setEmail(rs.getString("email"));
                    item.setUser(u);

                    Book bk = new Book();
                    bk.setBookId(rs.getInt("book_id"));
                    bk.setTitle(rs.getString("title"));
                    bk.setAuthor(rs.getString("author"));
                    bk.setIsbn(rs.getString("isbn"));
                    bk.setCategory(rs.getString("category"));
                    item.setBook(bk);

                    list.add(item);
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error retrieving all borrowings", e);
        }
        return list;
    }

    public int countActiveLoans() {
        String sql = "SELECT COUNT(*) FROM borrowings WHERE status IN ('BORROWED', 'OVERDUE')";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error counting active loans", e);
        }
        return 0;
    }

    public int countPendingRequests() {
        String sql = "SELECT COUNT(*) FROM borrowings WHERE status = 'PENDING'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error counting pending requests", e);
        }
        return 0;
    }

    public int countOverdueLoans() {
        String sql = "SELECT COUNT(*) FROM borrowings WHERE status = 'OVERDUE' OR (status = 'BORROWED' AND due_date < NOW())";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error counting overdue loans", e);
        }
        return 0;
    }

    public int countReturnedLoans() {
        String sql = "SELECT COUNT(*) FROM borrowings WHERE status = 'RETURNED'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error counting returned loans", e);
        }
        return 0;
    }

    public BigDecimal sumCollectedFines() {
        String sql = "SELECT COALESCE(SUM(fine_amount), 0) FROM borrowings";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next() && rs.getBigDecimal(1) != null) {
                return rs.getBigDecimal(1);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error summing collected fines", e);
        }
        return BigDecimal.ZERO;
    }

    /**
     * Marks any BORROWED records whose due_date has passed as OVERDUE and updates accrued fines.
     * Used both synchronously before dashboard views and periodically by the background OverdueMonitorTask.
     */
    public int updateOverdueStatuses() {
        String sql = "UPDATE borrowings SET status = 'OVERDUE' WHERE status = 'BORROWED' AND due_date < NOW()";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            return stmt.executeUpdate();
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Error updating overdue loans status", e);
        }
        return 0;
    }

    private Borrowing mapRowToBorrowing(ResultSet rs) throws SQLException {
        Borrowing b = new Borrowing();
        b.setBorrowId(rs.getInt("borrow_id"));
        b.setUserId(rs.getInt("user_id"));
        b.setBookId(rs.getInt("book_id"));
        b.setBorrowDate(rs.getTimestamp("borrow_date"));
        b.setDueDate(rs.getTimestamp("due_date"));
        b.setReturnDate(rs.getTimestamp("return_date"));
        b.setStatus(rs.getString("status"));
        b.setFineAmount(rs.getBigDecimal("fine_amount"));
        b.setNotes(rs.getString("notes"));
        return b;
    }
}
