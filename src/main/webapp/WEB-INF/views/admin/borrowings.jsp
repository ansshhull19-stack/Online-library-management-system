<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Requests &amp; Circulation - Admin - LibraryHub" />
<c:set var="pageName" value="admin_borrowings" />
<jsp:include page="../common/header.jsp" />

<div class="page-header">
    <div>
        <h1 class="page-title">Issue Requests &amp; Circulation Ledger</h1>
        <p class="page-subtitle">Approve or reject student issue requests, monitor due dates, and confirm returned books.</p>
    </div>
</div>

<!-- Status Filter Tabs -->
<div style="display: flex; gap: 0.5rem; margin-bottom: 1.5rem; flex-wrap: wrap;">
    <a href="${pageContext.request.contextPath}/admin/borrowings?status=ALL"
       class="btn btn-sm ${selectedStatus == 'ALL' ? 'btn-primary' : 'btn-secondary'}">
        All Records (${allCount})
    </a>
    <a href="${pageContext.request.contextPath}/admin/borrowings?status=PENDING"
       class="btn btn-sm ${selectedStatus == 'PENDING' ? 'btn-warning' : 'btn-secondary'}">
        Pending Requests (${pendingRequestsCount})
    </a>
    <a href="${pageContext.request.contextPath}/admin/borrowings?status=BORROWED"
       class="btn btn-sm ${selectedStatus == 'BORROWED' ? 'btn-primary' : 'btn-secondary'}">
        Active Issued (${activeLoansCount})
    </a>
    <a href="${pageContext.request.contextPath}/admin/borrowings?status=OVERDUE"
       class="btn btn-sm ${selectedStatus == 'OVERDUE' ? 'btn-danger' : 'btn-secondary'}">
        Overdue (${overdueLoansCount})
    </a>
    <a href="${pageContext.request.contextPath}/admin/borrowings?status=RETURNED"
       class="btn btn-sm ${selectedStatus == 'RETURNED' ? 'btn-success' : 'btn-secondary'}">
        Returned (${returnedLoansCount})
    </a>
    <a href="${pageContext.request.contextPath}/admin/borrowings?status=REJECTED"
       class="btn btn-sm ${selectedStatus == 'REJECTED' ? 'btn-danger' : 'btn-secondary'}">
        Rejected
    </a>
</div>

<!-- Transactions Table -->
<div class="table-responsive">
    <table class="custom-table">
        <thead>
            <tr>
                <th>ID</th>
                <th>Student</th>
                <th>Book Title</th>
                <th>Request / Borrow Date</th>
                <th>Due Date</th>
                <th>Returned On</th>
                <th>Status</th>
                <th>Fine</th>
                <th style="text-align:right;">Actions</th>
            </tr>
        </thead>
        <tbody>
            <c:choose>
                <c:when test="${not empty borrowings}">
                    <c:forEach var="item" items="${borrowings}">
                        <tr>
                            <td>#${item.borrowId}</td>
                            <td>
                                <strong><c:out value="${item.user.fullName}"/></strong>
                                <div style="font-size: 0.75rem; color: #64748b;"><c:out value="${item.user.email}"/></div>
                                <div style="font-size: 0.7rem; color: #94a3b8;">@<c:out value="${item.user.username}"/></div>
                            </td>
                            <td>
                                <strong><c:out value="${item.book.title}"/></strong>
                                <div style="font-size: 0.75rem; color: #94a3b8; font-family: monospace;">ISBN: <c:out value="${item.book.isbn}"/></div>
                            </td>
                            <td><fmt:formatDate value="${item.borrowDate}" pattern="MMM dd, yyyy" /></td>
                            <td><strong><fmt:formatDate value="${item.dueDate}" pattern="MMM dd, yyyy" /></strong></td>
                            <td>
                                <c:choose>
                                    <c:when test="${item.returnDate != null}">
                                        <fmt:formatDate value="${item.returnDate}" pattern="MMM dd, yyyy" />
                                    </c:when>
                                    <c:otherwise><span style="color: #94a3b8;">&mdash;</span></c:otherwise>
                                </c:choose>
                            </td>
                            <td>
                                <c:choose>
                                    <c:when test="${item.pending}">
                                        <span class="badge badge-warning">PENDING</span>
                                    </c:when>
                                    <c:when test="${item.rejected}">
                                        <span class="badge badge-danger">REJECTED</span>
                                    </c:when>
                                    <c:when test="${item.returned}">
                                        <span class="badge badge-success">RETURNED</span>
                                    </c:when>
                                    <c:when test="${item.overdue}">
                                        <span class="badge badge-danger">OVERDUE (${item.overdueDaysCount}d)</span>
                                    </c:when>
                                    <c:otherwise>
                                        <span class="badge badge-primary">BORROWED</span>
                                    </c:otherwise>
                                </c:choose>
                            </td>
                            <td>$<fmt:formatNumber value="${item.estimatedFine}" minFractionDigits="2" maxFractionDigits="2"/></td>
                            <td style="text-align:right;">
                                <c:choose>
                                    <c:when test="${item.pending}">
                                        <div style="display:inline-flex; gap:0.35rem;">
                                            <form method="POST" action="${pageContext.request.contextPath}/admin/borrowings" style="display:inline;">
                                                <input type="hidden" name="action" value="approve" />
                                                <input type="hidden" name="borrowId" value="${item.borrowId}" />
                                                <button type="submit" class="btn btn-success btn-sm">Approve</button>
                                            </form>
                                            <form method="POST" action="${pageContext.request.contextPath}/admin/borrowings" style="display:inline;"
                                                  onsubmit="return confirm('Reject issue request #${item.borrowId}?');">
                                                <input type="hidden" name="action" value="reject" />
                                                <input type="hidden" name="borrowId" value="${item.borrowId}" />
                                                <button type="submit" class="btn btn-danger btn-sm">Reject</button>
                                            </form>
                                        </div>
                                    </c:when>
                                    <c:when test="${item.activeLoan}">
                                        <form method="POST" action="${pageContext.request.contextPath}/admin/borrowings" style="display:inline;"
                                              onsubmit="return confirm('Confirm book return for Loan #${item.borrowId}?');">
                                            <input type="hidden" name="action" value="return" />
                                            <input type="hidden" name="borrowId" value="${item.borrowId}" />
                                            <button type="submit" class="btn btn-primary btn-sm">Mark Returned</button>
                                        </form>
                                    </c:when>
                                    <c:otherwise>
                                        <span style="font-size:0.78rem; color:#94a3b8;">Completed</span>
                                    </c:otherwise>
                                </c:choose>
                            </td>
                        </tr>
                    </c:forEach>
                </c:when>
                <c:otherwise>
                    <tr>
                        <td colspan="9" style="text-align: center; padding: 2.5rem; color: #64748b;">
                            No records found for the selected status.
                        </td>
                    </tr>
                </c:otherwise>
            </c:choose>
        </tbody>
    </table>
</div>

<jsp:include page="../common/footer.jsp" />
