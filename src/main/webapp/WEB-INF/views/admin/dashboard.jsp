<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Admin Dashboard - LibraryHub" />
<c:set var="pageName" value="admin_dash" />
<jsp:include page="../common/header.jsp" />

<div class="page-header">
    <div>
        <h1 class="page-title">Administrator Control Center</h1>
        <p class="page-subtitle">Real-time collection metrics, pending issue approvals, overdue monitoring, and circulation logs.</p>
    </div>
    <div style="display: flex; gap: 0.65rem; flex-wrap: wrap;">
        <a href="${pageContext.request.contextPath}/admin/books" class="btn btn-primary btn-sm">+ Manage Books</a>
        <a href="${pageContext.request.contextPath}/admin/borrowings?status=PENDING" class="btn btn-warning btn-sm">
            Issue Requests (${pendingRequestsCount})
        </a>
        <a href="${pageContext.request.contextPath}/admin/users" class="btn btn-secondary btn-sm">Students (${totalStudents})</a>
    </div>
</div>

<!-- Key Performance Indicators (KPIs) -->
<section class="stats-grid">
    <div class="stat-card">
        <div class="stat-icon stat-blue">&#128218;</div>
        <div class="stat-info">
            <div class="stat-value">${totalTitles}</div>
            <div class="stat-label">Book Titles</div>
        </div>
    </div>
    <div class="stat-card">
        <div class="stat-icon stat-green">&#128230;</div>
        <div class="stat-info">
            <div class="stat-value">${availableCopies} / ${totalCopies}</div>
            <div class="stat-label">Available / Total Copies</div>
        </div>
    </div>
    <div class="stat-card">
        <div class="stat-icon stat-yellow">&#9203;</div>
        <div class="stat-info">
            <div class="stat-value">${pendingRequestsCount}</div>
            <div class="stat-label">Pending Issue Requests</div>
        </div>
    </div>
    <div class="stat-card">
        <div class="stat-icon stat-purple">&#128260;</div>
        <div class="stat-info">
            <div class="stat-value">${activeLoans}</div>
            <div class="stat-label">Active Issued Books</div>
        </div>
    </div>
    <div class="stat-card">
        <div class="stat-icon stat-red">&#9888;</div>
        <div class="stat-info">
            <div class="stat-value">${overdueLoans}</div>
            <div class="stat-label">Overdue Loans</div>
        </div>
    </div>
</section>

<!-- Two Column Analytics + Pending Approvals -->
<div style="display: grid; grid-template-columns: repeat(auto-fit, minmax(340px, 1fr)); gap: 1.5rem; margin-bottom: 2rem;">
    <!-- Collection Distribution By Category -->
    <div class="panel-card" style="margin-bottom: 0;">
        <div class="panel-header">
            <h2 class="panel-title">Catalog Distribution by Category</h2>
            <span class="badge badge-primary">${totalTitles} Titles</span>
        </div>
        <c:forEach var="entry" items="${stats.categoryDistribution}">
            <c:set var="pct" value="${totalTitles > 0 ? (entry.value * 100 / totalTitles) : 0}" />
            <div class="progress-row">
                <div class="progress-meta">
                    <span><c:out value="${entry.key}"/></span>
                    <span>${entry.value} title(s)</span>
                </div>
                <div class="progress-track">
                    <div class="progress-fill" style="width: ${pct}%;"></div>
                </div>
            </div>
        </c:forEach>
    </div>

    <!-- Quick Circulation Health Summary -->
    <div class="panel-card" style="margin-bottom: 0;">
        <div class="panel-header">
            <h2 class="panel-title">Circulation &amp; Inventory Health</h2>
            <span class="badge badge-success">Live Metrics</span>
        </div>
        <div class="meta-spec-grid" style="margin-top: 0;">
            <div class="meta-spec-box">
                <div class="label">Total Students</div>
                <div class="value">${stats.totalStudents}</div>
            </div>
            <div class="meta-spec-box">
                <div class="label">Copies Issued Out</div>
                <div class="value">${stats.issuedCopies}</div>
            </div>
            <div class="meta-spec-box">
                <div class="label">Completed Returns</div>
                <div class="value">${stats.returnedLoans}</div>
            </div>
            <div class="meta-spec-box">
                <div class="label">Total Fines Logged</div>
                <div class="value">$<fmt:formatNumber value="${stats.totalFinesCollected}" minFractionDigits="2"/></div>
            </div>
        </div>
        <div style="display:flex; gap:0.65rem; flex-wrap:wrap; margin-top: 1rem;">
            <a href="${pageContext.request.contextPath}/admin/borrowings?status=OVERDUE" class="btn btn-danger btn-sm">Review Overdue (${overdueLoans})</a>
            <a href="${pageContext.request.contextPath}/admin/borrowings?status=BORROWED" class="btn btn-secondary btn-sm">Manage Active Returns</a>
        </div>
    </div>
</div>

<!-- Pending Issue Requests Queue -->
<section style="margin-bottom: 2.25rem;">
    <div class="panel-header" style="margin-bottom: 1rem;">
        <h2 style="font-size: 1.35rem; font-weight: 800; color: #0f172a;">
            Pending Issue Requests Queue (${pendingRequests.size()})
        </h2>
        <a href="${pageContext.request.contextPath}/admin/borrowings?status=PENDING" class="btn btn-secondary btn-sm">Open Full Queue &rarr;</a>
    </div>
    <div class="table-responsive">
        <table class="custom-table">
            <thead>
                <tr>
                    <th>Req ID</th>
                    <th>Student</th>
                    <th>Requested Book</th>
                    <th>Requested Date</th>
                    <th>Student Note</th>
                    <th style="text-align:right;">Approval Decision</th>
                </tr>
            </thead>
            <tbody>
                <c:choose>
                    <c:when test="${not empty pendingRequests}">
                        <c:forEach var="reqItem" items="${pendingRequests}">
                            <tr>
                                <td>#${reqItem.borrowId}</td>
                                <td>
                                    <strong><c:out value="${reqItem.user.fullName}"/></strong>
                                    <div style="font-size: 0.76rem; color: #64748b;"><c:out value="${reqItem.user.username}"/></div>
                                </td>
                                <td>
                                    <strong><c:out value="${reqItem.book.title}"/></strong>
                                    <div style="font-size: 0.75rem; color: #94a3b8; font-family: monospace;">ISBN: <c:out value="${reqItem.book.isbn}"/></div>
                                </td>
                                <td><fmt:formatDate value="${reqItem.borrowDate}" pattern="MMM dd, yyyy" /></td>
                                <td style="font-size:0.84rem; color:#64748b;"><c:out value="${reqItem.notes}"/></td>
                                <td style="text-align:right;">
                                    <div style="display:inline-flex; gap:0.4rem;">
                                        <form method="POST" action="${pageContext.request.contextPath}/admin/borrowings" style="display:inline;">
                                            <input type="hidden" name="action" value="approve" />
                                            <input type="hidden" name="borrowId" value="${reqItem.borrowId}" />
                                            <input type="hidden" name="source" value="dashboard" />
                                            <button type="submit" class="btn btn-success btn-sm">Approve Issue</button>
                                        </form>
                                        <form method="POST" action="${pageContext.request.contextPath}/admin/borrowings" style="display:inline;"
                                              onsubmit="return confirm('Reject issue request #${reqItem.borrowId}?');">
                                            <input type="hidden" name="action" value="reject" />
                                            <input type="hidden" name="borrowId" value="${reqItem.borrowId}" />
                                            <input type="hidden" name="source" value="dashboard" />
                                            <button type="submit" class="btn btn-danger btn-sm">Reject</button>
                                        </form>
                                    </div>
                                </td>
                            </tr>
                        </c:forEach>
                    </c:when>
                    <c:otherwise>
                        <tr>
                            <td colspan="6" style="text-align:center; padding: 2rem; color: #64748b;">
                                All issue requests have been reviewed. No pending requests right now.
                            </td>
                        </tr>
                    </c:otherwise>
                </c:choose>
            </tbody>
        </table>
    </div>
</section>

<!-- Recent Circulation Activity -->
<section>
    <div class="panel-header" style="margin-bottom: 1rem;">
        <h2 style="font-size: 1.35rem; font-weight: 800; color: #0f172a;">Recent Circulation Activity</h2>
        <a href="${pageContext.request.contextPath}/admin/borrowings" class="btn btn-secondary btn-sm">View Complete Audit Log &rarr;</a>
    </div>

    <div class="table-responsive">
        <table class="custom-table">
            <thead>
                <tr>
                    <th>ID</th>
                    <th>Student</th>
                    <th>Book Title</th>
                    <th>Date</th>
                    <th>Due Date</th>
                    <th>Status</th>
                    <th>Action</th>
                </tr>
            </thead>
            <tbody>
                <c:choose>
                    <c:when test="${not empty recentLoans}">
                        <c:forEach var="item" items="${recentLoans}">
                            <tr>
                                <td>#${item.borrowId}</td>
                                <td>
                                    <strong><c:out value="${item.user.fullName}"/></strong>
                                    <div style="font-size: 0.75rem; color: #94a3b8;"><c:out value="${item.user.username}"/></div>
                                </td>
                                <td><c:out value="${item.book.title}"/></td>
                                <td><fmt:formatDate value="${item.borrowDate}" pattern="MMM dd, yyyy" /></td>
                                <td><fmt:formatDate value="${item.dueDate}" pattern="MMM dd, yyyy" /></td>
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
                                            <span class="badge badge-danger">OVERDUE</span>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="badge badge-primary">BORROWED</span>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                                <td>
                                    <c:if test="${item.activeLoan}">
                                        <form method="POST" action="${pageContext.request.contextPath}/return" style="display:inline;">
                                            <input type="hidden" name="borrowId" value="${item.borrowId}" />
                                            <input type="hidden" name="source" value="admin" />
                                            <button type="submit" class="btn btn-success btn-sm" onclick="return confirm('Process return for Loan #${item.borrowId}?');">Mark Returned</button>
                                        </form>
                                    </c:if>
                                </td>
                            </tr>
                        </c:forEach>
                    </c:when>
                    <c:otherwise>
                        <tr>
                            <td colspan="7" style="text-align:center; padding: 2rem; color: #64748b;">
                                No recent transactions recorded.
                            </td>
                        </tr>
                    </c:otherwise>
                </c:choose>
            </tbody>
        </table>
    </div>
</section>

<jsp:include page="../common/footer.jsp" />
