<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Registered Students - Admin - LibraryHub" />
<c:set var="pageName" value="admin_users" />
<jsp:include page="../common/header.jsp" />

<div class="page-header">
    <div>
        <h1 class="page-title">Registered Students Directory</h1>
        <p class="page-subtitle">Enrolled student library members and their current circulation activity (${studentCount} enrolled).</p>
    </div>
</div>

<div class="table-responsive">
    <table class="custom-table">
        <thead>
            <tr>
                <th>ID</th>
                <th>Full Name</th>
                <th>Username</th>
                <th>Email Address</th>
                <th>Phone</th>
                <th>Active Loans</th>
                <th>Total Activity</th>
                <th>Enrolled Date</th>
            </tr>
        </thead>
        <tbody>
            <c:choose>
                <c:when test="${not empty students}">
                    <c:forEach var="s" items="${students}">
                        <tr>
                            <td>#${s.userId}</td>
                            <td><strong><c:out value="${s.fullName}"/></strong></td>
                            <td><code><c:out value="${s.username}"/></code></td>
                            <td><c:out value="${s.email}"/></td>
                            <td><c:out value="${not empty s.phone ? s.phone : 'N/A'}"/></td>
                            <td>
                                <span class="badge ${activeLoanCounts[s.userId] > 0 ? 'badge-primary' : 'badge-secondary'}">
                                    ${activeLoanCounts[s.userId] != null ? activeLoanCounts[s.userId] : 0} active
                                </span>
                            </td>
                            <td>${totalLoanCounts[s.userId] != null ? totalLoanCounts[s.userId] : 0} request(s)</td>
                            <td><fmt:formatDate value="${s.createdAt}" pattern="MMM dd, yyyy" /></td>
                        </tr>
                    </c:forEach>
                </c:when>
                <c:otherwise>
                    <tr>
                        <td colspan="8" style="text-align: center; padding: 2.5rem; color: #64748b;">
                            No students registered yet.
                        </td>
                    </tr>
                </c:otherwise>
            </c:choose>
        </tbody>
    </table>
</div>

<jsp:include page="../common/footer.jsp" />
