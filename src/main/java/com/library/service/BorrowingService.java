package com.library.service;

import com.library.dao.BorrowingDAO;
import com.library.model.Borrowing;

import java.util.List;

public interface BorrowingService {
    BorrowingDAO.BorrowOperationStatus submitIssueRequest(int userId, int bookId, String notes);
    BorrowingDAO.BorrowOperationStatus borrowDirect(int userId, int bookId);
    BorrowingDAO.BorrowOperationStatus approveRequest(int borrowId, String adminNote);
    boolean rejectRequest(int borrowId, String reason);
    boolean returnBook(int borrowId, int actingUserId, boolean isAdmin);
    List<Borrowing> getUserBorrowings(int userId);
    List<Borrowing> getAllBorrowings(String statusFilter);
    void refreshOverdueStatuses();
}
