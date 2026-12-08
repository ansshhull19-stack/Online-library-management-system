<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Student Dashboard - LibraryHub" />
<c:set var="pageName" value="student_dash" />
<jsp:include page="common/header.jsp" />

<div class="page-header">
    <div>
        <h1 class="page-title">Welcome back, <c:out value="${sessionScope.loggedUser.fullName}"/></h1>
        <p class="page-subtitle">Your personal library overview: active loans, due-date reminders, and issue requests.</p>
    </div>
    <div style="display: flex; gap: 0.6rem;">
        <a href="${pageContext.request.contextPath}/catalog" class="btn btn-primary btn-sm">Browse Catalog</a>
        <a href="${pageContext.request.contextPath}/loans" class="btn btn-secondary btn-sm">Full Loan History</a>
    </div>
</div>

<!-- Overdue / Due-Soon Alert Banner -->
<c:if test="${overdueCount > 0}">
    <div class="alert alert-danger">
        <span>
            <strong>Overdue Alert:</strong> You have <strong>${overdueCount}</strong> overdue book(s) accruing late fees ($1.00/day). Please return promptly.
        </span>
        <a href="${pageContext.request.contextPath}/loans" class="btn btn-danger btn-sm">Resolve Now</a>
    </div>
</c:if>
<c:if test="${overdueCount == 0 && dueSoonCount > 0}">
    <div class="alert alert-warning">
        <span>
            <strong>Due-Date Reminder:</strong> You have <strong>${dueSoonCount}</strong> book(s) due within the next 3 days.
        </span>
        <a href="${pageContext.request.contextPath}/loans" class="btn btn-warning btn-sm">View Due Dates</a>
    </div>
</c:if>

<!-- Student KPI Grid -->
<section class="stats-grid">
    <div class="stat-card">
        <div class="stat-icon stat-blue">&#128218;</div>
        <div class="stat-info">
            <div class="stat-value">${activeCount} / ${maxLoans}</div>
            <div class="stat-label">Active Issued Books</div>
        </div>
    </div>
    <div class="stat-card">
        <div class="stat-icon stat-yellow">&#9203;</div>
        <div class="stat-info">
            <div class="stat-value">${pendingCount}</div>
            <div class="stat-label">Pending Issue Requests</div>
        </div>
    </div>
    <div class="stat-card">
        <div class="stat-icon ${overdueCount > 0 ? 'stat-red' : 'stat-green'}">&#9888;</div>
        <div class="stat-info">
            <div class="stat-value">${overdueCount}</div>
            <div class="stat-label">Overdue Items</div>
        </div>
    </div>
    <div class="stat-card">
        <div class="stat-icon stat-purple">&#128176;</div>
        <div class="stat-info">
            <div class="stat-value">$<fmt:formatNumber value="${totalFines}" minFractionDigits="2" maxFractionDigits="2"/></div>
            <div class="stat-label">Accrued / Paid Fines</div>
        </div>
    </div>
</section>

<!-- Quick Catalog Search Bar -->
<div class="panel-card" style="padding: 1.25rem 1.5rem;">
    <form method="GET" action="${pageContext.request.contextPath}/catalog" style="display:flex; gap:0.75rem; flex-wrap:wrap; align-items:center;">
        <strong style="color: #0f172a; font-size: 0.95rem;">Quick Catalog Search:</strong>
        <input type="text" name="q" class="form-control" style="flex:1; min-width:220px;"
               placeholder="Type book title, author, or ISBN..." />
        <select name="category" class="form-control" style="width:auto; min-width:170px;">
            <option value="ALL">All Categories</option>
            <c:forEach var="cat" items="${categories}">
                <option value="<c:out value='${cat}'/>"><c:out value="${cat}"/></option>
            </c:forEach>
        </select>
        <button type="submit" class="btn btn-primary btn-sm">Find Books</button>
    </form>
</div>

<!-- Pending Issue Requests -->
<c:if test="${not empty pendingRequests}">
    <section style="margin-bottom: 2.25rem;">
        <div class="panel-header" style="margin-bottom: 0.85rem;">
            <h2 class="panel-title">Pending Issue Requests (${pendingCount})</h2>
            <span class="badge badge-warning">Awaiting Librarian Approval</span>
        </div>
        <div class="table-responsive">
            <table class="custom-table">
                <thead>
                    <tr>
                        <th>Request #</th>
                        <th>Book Title</th>
                        <th>Requested On</th>
                        <th>Note</th>
                        <th>Status</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="reqItem" items="${pendingRequests}">
                        <tr>
                            <td>#${reqItem.borrowId}</td>
                            <td>
                                <a href="${pageContext.request.contextPath}/book-details?id=${reqItem.bookId}" style="font-weight:700;">
                                    <c:out value="${reqItem.book.title}"/>
                                </a>
                                <div style="font-size:0.78rem; color:#64748b;"><c:out value="${reqItem.book.author}"/></div>
                            </td>
                            <td><fmt:formatDate value="${reqItem.borrowDate}" pattern="MMM dd, yyyy" /></td>
                            <td style="font-size:0.84rem; color:#64748b;"><c:out value="${reqItem.notes}"/></td>
                            <td><span class="badge badge-warning">PENDING APPROVAL</span></td>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>
        </div>
    </section>
</c:if>

<!-- Currently Issued Books with Due-Date Countdown -->
<section style="margin-bottom: 2.5rem;">
    <div class="panel-header" style="margin-bottom: 0.85rem;">
        <h2 class="panel-title">Currently Issued Books (${activeCount})</h2>
        <a href="${pageContext.request.contextPath}/loans" class="btn btn-secondary btn-sm">See All History &rarr;</a>
    </div>
    <div class="table-responsive">
        <table class="custom-table">
            <thead>
                <tr>
                    <th>Book Title</th>
                    <th>Issued On</th>
                    <th>Due Date</th>
                    <th>Due-Date Tracking</th>
                    <th>Est. Fine</th>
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
                                    <div style="font-size:0.78rem; color:#64748b;">by <c:out value="${loan.book.author}"/> &bull; Shelf <c:out value="${loan.book.locationShelf}"/></div>
                                </td>
                                <td><fmt:formatDate value="${loan.borrowDate}" pattern="MMM dd, yyyy" /></td>
                                <td><strong><fmt:formatDate value="${loan.dueDate}" pattern="MMM dd, yyyy" /></strong></td>
                                <td>
                                    <c:choose>
                                        <c:when test="${loan.overdue}">
                                            <span class="badge badge-danger">${loan.overdueDaysCount} day(s) OVERDUE</span>
                                        </c:when>
                                        <c:when test="${loan.daysRemaining <= 3}">
                                            <span class="badge badge-warning">Due in ${loan.daysRemaining} day(s)</span>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="badge badge-primary">${loan.daysRemaining} day(s) left</span>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                                <td>$<fmt:formatNumber value="${loan.estimatedFine}" minFractionDigits="2" maxFractionDigits="2"/></td>
                                <td>
                                    <form method="POST" action="${pageContext.request.contextPath}/return"
                                          onsubmit="return confirm('Confirm returning this book?');">
                                        <input type="hidden" name="borrowId" value="${loan.borrowId}" />
                                        <input type="hidden" name="source" value="dashboard" />
                                        <button type="submit" class="btn btn-success btn-sm">Return Book</button>
                                    </form>
                                </td>
                            </tr>
                        </c:forEach>
                    </c:when>
                    <c:otherwise>
                        <tr>
                            <td colspan="6" style="text-align:center; padding: 2.25rem; color: #64748b;">
                                You have no actively issued books. <a href="${pageContext.request.contextPath}/catalog">Browse available books to request an issue</a>.
                            </td>
                        </tr>
                    </c:otherwise>
                </c:choose>
            </tbody>
        </table>
    </div>
</section>

<!-- Recommended Books Available Now -->
<section>
    <div class="panel-header" style="margin-bottom: 1rem;">
        <h2 class="panel-title">Available Textbooks Ready to Request</h2>
        <a href="${pageContext.request.contextPath}/catalog?available=1" class="btn btn-secondary btn-sm">View In-Stock Catalog &rarr;</a>
    </div>
    <div class="book-grid">
        <c:forEach var="book" items="${recommendedBooks}">
            <div class="book-card">
                <div class="book-header">
                    <span class="category-badge"><c:out value="${book.category}"/></span>
                    <span class="isbn-code">ISBN: <c:out value="${book.isbn}"/></span>
                </div>
                <div class="book-body">
                    <h3 class="book-title"><c:out value="${book.title}"/></h3>
                    <p class="book-author">by <c:out value="${book.author}"/></p>
                    <div class="book-meta">
                        <span>Shelf: <strong><c:out value="${book.locationShelf}"/></strong></span>
                        <span class="badge badge-success">${book.availableCopies} available</span>
                    </div>
                </div>
                <div class="book-footer">
                    <a href="${pageContext.request.contextPath}/book-details?id=${book.bookId}" class="btn btn-secondary btn-sm btn-block">View &amp; Request</a>
                </div>
            </div>
        </c:forEach>
    </div>
</section>

<jsp:include page="common/footer.jsp" />
