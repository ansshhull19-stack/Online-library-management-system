package com.library.service;

import com.library.dao.BorrowingDAO;
import com.library.model.Borrowing;
import com.library.util.DateUtil;

import java.util.List;

public class BorrowingServiceImpl implements BorrowingService {

    private final BorrowingDAO borrowingDAO;

    public BorrowingServiceImpl() {
        this.borrowingDAO = new BorrowingDAO();
    }

    public BorrowingServiceImpl(BorrowingDAO borrowingDAO) {
        this.borrowingDAO = borrowingDAO;
    }

    @Override
    public BorrowingDAO.BorrowOperationStatus submitIssueRequest(int userId, int bookId, String notes) {
        return borrowingDAO.requestIssue(userId, bookId, DateUtil.DEFAULT_LOAN_PERIOD_DAYS, notes);
    }

    @Override
    public BorrowingDAO.BorrowOperationStatus borrowDirect(int userId, int bookId) {
        return borrowingDAO.borrowBook(userId, bookId, DateUtil.DEFAULT_LOAN_PERIOD_DAYS);
    }

    @Override
    public BorrowingDAO.BorrowOperationStatus approveRequest(int borrowId, String adminNote) {
        return borrowingDAO.approveIssueRequest(borrowId, adminNote);
    }

    @Override
    public boolean rejectRequest(int borrowId, String reason) {
        return borrowingDAO.rejectIssueRequest(borrowId, reason);
    }

    @Override
    public boolean returnBook(int borrowId, int actingUserId, boolean isAdmin) {
        return borrowingDAO.returnBook(borrowId, actingUserId, isAdmin);
    }

    @Override
    public List<Borrowing> getUserBorrowings(int userId) {
        borrowingDAO.updateOverdueStatuses();
        return borrowingDAO.getUserBorrowings(userId);
    }

    @Override
    public List<Borrowing> getAllBorrowings(String statusFilter) {
        borrowingDAO.updateOverdueStatuses();
        return borrowingDAO.getAllBorrowings(statusFilter);
    }

    @Override
    public void refreshOverdueStatuses() {
        borrowingDAO.updateOverdueStatuses();
    }
}
