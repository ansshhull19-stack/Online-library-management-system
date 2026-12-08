<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="My Loans & Requests - LibraryHub" />
<c:set var="pageName" value="loans" />
<jsp:include page="common/header.jsp" />

<div class="page-header">
    <div>
        <h1 class="page-title">My Loans &amp; Issue Requests</h1>
        <p class="page-subtitle">Track pending issue approvals, due dates, overdue fines, and full borrowing history.</p>
    </div>
    <a href="${pageContext.request.contextPath}/catalog" class="btn btn-primary btn-sm">+ Request Another Book</a>
</div>

<!-- Loans Summary Cards -->
<section class="stats-grid" style="margin-bottom: 2rem;">
    <div class="stat-card">
        <div class="stat-icon stat-yellow">&#9203;</div>
        <div class="stat-info">
            <div class="stat-value">${pendingCount}</div>
            <div class="stat-label">Pending Approvals</div>
        </div>
    </div>
    <div class="stat-card">
        <div class="stat-icon stat-blue">&#128214;</div>
        <div class="stat-info">
            <div class="stat-value">${activeLoanCount}</div>
            <div class="stat-label">Currently Issued Books</div>
        </div>
    </div>
    <div class="stat-card">
        <div class="stat-icon ${totalFines > 0 ? 'stat-red' : 'stat-green'}">&#128181;</div>
        <div class="stat-info">
            <div class="stat-value">$<fmt:formatNumber value="${totalFines}" minFractionDigits="2" maxFractionDigits="2"/></div>
            <div class="stat-label">Total Fines (Accrued + Paid)</div>
        </div>
    </div>
</section>

<!-- Pending Issue Requests -->
<div style="margin-bottom: 2.5rem;">
    <h2 style="font-size: 1.3rem; font-weight: 700; color: #0f172a; margin-bottom: 1rem;">Pending Issue Requests</h2>
    <div class="table-responsive">
        <table class="custom-table">
            <thead>
                <tr>
                    <th>Req ID</th>
                    <th>Book Title</th>
                    <th>Author</th>
                    <th>Requested Date</th>
                    <th>Est. Due Date (Upon Approval)</th>
                    <th>Status</th>
                </tr>
            </thead>
            <tbody>
                <c:choose>
                    <c:when test="${not empty pendingRequests}">
                        <c:forEach var="reqItem" items="${pendingRequests}">
                            <tr>
                                <td>#${reqItem.borrowId}</td>
                                <td>
                                    <a href="${pageContext.request.contextPath}/book-details?id=${reqItem.bookId}" style="font-weight:700;">
                                        <c:out value="${reqItem.book.title}"/>
                                    </a>
                                    <div style="font-size: 0.75rem; color: #94a3b8; font-family: monospace;">ISBN: <c:out value="${reqItem.book.isbn}"/></div>
                                </td>
                                <td><c:out value="${reqItem.book.author}"/></td>
                                <td><fmt:formatDate value="${reqItem.borrowDate}" pattern="MMM dd, yyyy" /></td>
                                <td><fmt:formatDate value="${reqItem.dueDate}" pattern="MMM dd, yyyy" /></td>
                                <td><span class="badge badge-warning">PENDING APPROVAL</span></td>
                            </tr>
                        </c:forEach>
                    </c:when>
                    <c:otherwise>
                        <tr>
                            <td colspan="6" style="text-align: center; padding: 1.75rem; color: #64748b;">
                                No pending issue requests at the moment.
                            </td>
                        </tr>
                    </c:otherwise>
                </c:choose>
            </tbody>
        </table>
    </div>
</div>

<!-- Active Borrowings -->
<div style="margin-bottom: 2.5rem;">
    <h2 style="font-size: 1.3rem; font-weight: 700; color: #0f172a; margin-bottom: 1rem;">Active Issued Books</h2>
    <div class="table-responsive">
        <table class="custom-table">
            <thead>
                <tr>
                    <th>Book Title</th>
                    <th>Author</th>
                    <th>Category</th>
                    <th>Issued Date</th>
                    <th>Due Date</th>
                    <th>Tracking Status</th>
                    <th>Action</th>
                </tr>
            </thead>
            <tbody>
                <c:choose>
                    <c:when test="${not empty activeLoans}">
                        <c:forEach var="loan" items="${activeLoans}">
                            <tr>
                                <td>
                                    <a href="${pageContext.request.contextPath}/book-details?id=${loan.bookId}" style="font-weight:700;">
                                        <c:out value="${loan.book.title}"/>
                                    </a>
                                    <div style="font-size: 0.75rem; color: #94a3b8; font-family: monospace;">ISBN: <c:out value="${loan.book.isbn}"/></div>
                                </td>
                                <td><c:out value="${loan.book.author}"/></td>
                                <td><span class="badge badge-secondary"><c:out value="${loan.book.category}"/></span></td>
                                <td><fmt:formatDate value="${loan.borrowDate}" pattern="MMM dd, yyyy" /></td>
                                <td><strong><fmt:formatDate value="${loan.dueDate}" pattern="MMM dd, yyyy" /></strong></td>
                                <td>
                                    <c:choose>
                                        <c:when test="${loan.overdue}">
                                            <span class="badge badge-danger">OVERDUE (${loan.overdueDaysCount}d)</span>
                                            <div style="font-size: 0.76rem; color: #dc2626; font-weight: 700; margin-top: 0.25rem;">
                                                Est. Fine: $<fmt:formatNumber value="${loan.estimatedFine}" minFractionDigits="2"/>
                                            </div>
                                        </c:when>
                                        <c:when test="${loan.daysRemaining <= 3}">
                                            <span class="badge badge-warning">DUE IN ${loan.daysRemaining}d</span>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="badge badge-primary">ISSUED (${loan.daysRemaining}d left)</span>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                                <td>
                                    <form method="POST" action="${pageContext.request.contextPath}/return"
                                          onsubmit="return confirm('Confirm returning this book?');">
                                        <input type="hidden" name="borrowId" value="${loan.borrowId}" />
                                        <button type="submit" class="btn btn-success btn-sm">Return Book</button>
                                    </form>
                                </td>
                            </tr>
                        </c:forEach>
                    </c:when>
                    <c:otherwise>
                        <tr>
                            <td colspan="7" style="text-align: center; padding: 2rem; color: #64748b;">
                                You currently have no actively issued books. <a href="${pageContext.request.contextPath}/catalog">Browse catalog to request a book</a>.
                            </td>
                        </tr>
                    </c:otherwise>
                </c:choose>
            </tbody>
        </table>
    </div>
</div>

<!-- Loan History -->
<div>
    <h2 style="font-size: 1.3rem; font-weight: 700; color: #0f172a; margin-bottom: 1rem;">Borrowing History (Returned &amp; Rejected)</h2>
    <div class="table-responsive">
        <table class="custom-table">
            <thead>
                <tr>
                    <th>Book Title</th>
                    <th>Author</th>
                    <th>Date</th>
                    <th>Due Date</th>
                    <th>Returned On</th>
                    <th>Status</th>
                    <th>Fine Paid</th>
                </tr>
            </thead>
            <tbody>
                <c:choose>
                    <c:when test="${not empty pastLoans}">
                        <c:forEach var="loan" items="${pastLoans}">
                            <tr>
                                <td>
                                    <strong><c:out value="${loan.book.title}"/></strong>
                                    <div style="font-size: 0.75rem; color: #94a3b8; font-family: monospace;">ISBN: <c:out value="${loan.book.isbn}"/></div>
                                </td>
                                <td><c:out value="${loan.book.author}"/></td>
                                <td><fmt:formatDate value="${loan.borrowDate}" pattern="MMM dd, yyyy" /></td>
                                <td><fmt:formatDate value="${loan.dueDate}" pattern="MMM dd, yyyy" /></td>
                                <td>
                                    <c:choose>
                                        <c:when test="${loan.returnDate != null}">
                                            <fmt:formatDate value="${loan.returnDate}" pattern="MMM dd, yyyy" />
                                        </c:when>
                                        <c:otherwise>&mdash;</c:otherwise>
                                    </c:choose>
                                </td>
                                <td>
                                    <c:choose>
                                        <c:when test="${loan.rejected}">
                                            <span class="badge badge-danger">REJECTED</span>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="badge badge-success">RETURNED</span>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                                <td>$<fmt:formatNumber value="${loan.fineAmount}" minFractionDigits="2" maxFractionDigits="2"/></td>
                            </tr>
                        </c:forEach>
                    </c:when>
                    <c:otherwise>
                        <tr>
                            <td colspan="7" style="text-align: center; padding: 2rem; color: #64748b;">
                                No previous loan records found.
                            </td>
                        </tr>
                    </c:otherwise>
                </c:choose>
            </tbody>
        </table>
    </div>
</div>

<jsp:include page="common/footer.jsp" />
