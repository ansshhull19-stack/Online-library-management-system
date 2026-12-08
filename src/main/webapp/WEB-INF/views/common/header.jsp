<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>${pageTitle != null ? pageTitle : 'LibraryHub - Online Library Management System'}</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
    <script>
        window.contextPath = "${pageContext.request.contextPath}";
        window.isLoggedIn = ${sessionScope.loggedUser != null ? 'true' : 'false'};
    </script>
</head>
<body>
    <header class="navbar">
        <div class="nav-container">
            <a href="${pageContext.request.contextPath}/home" class="brand">
                <div class="brand-icon">
                    <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.3" stroke-linecap="round" stroke-linejoin="round"><path d="M4 19.5A2.5 2.5 0 0 1 6.5 17H20"></path><path d="M6.5 2H20v20H6.5A2.5 2.5 0 0 1 4 19.5v-15A2.5 2.5 0 0 1 6.5 2z"></path></svg>
                </div>
                <span>LibraryHub</span>
            </a>

            <button type="button" id="navToggleBtn" class="nav-toggle" aria-label="Toggle Menu">&#9776;</button>

            <div id="navLinksWrapper" class="nav-links-wrapper">
                <nav>
                    <ul class="nav-menu">
                        <li>
                            <a href="${pageContext.request.contextPath}/home"
                               class="nav-link ${pageName == 'home' ? 'active' : ''}">Home</a>
                        </li>
                        <li>
                            <a href="${pageContext.request.contextPath}/catalog"
                               class="nav-link ${pageName == 'catalog' ? 'active' : ''}">Catalog</a>
                        </li>

                        <c:if test="${not empty sessionScope.loggedUser}">
                            <c:if test="${sessionScope.loggedUser.student}">
                                <li>
                                    <a href="${pageContext.request.contextPath}/dashboard"
                                       class="nav-link ${pageName == 'student_dash' ? 'active' : ''}">Dashboard</a>
                                </li>
                                <li>
                                    <a href="${pageContext.request.contextPath}/loans"
                                       class="nav-link ${pageName == 'loans' ? 'active' : ''}">My Loans</a>
                                </li>
                            </c:if>
                            <c:if test="${sessionScope.loggedUser.admin}">
                                <li>
                                    <a href="${pageContext.request.contextPath}/admin/dashboard"
                                       class="nav-link ${pageName == 'admin_dash' ? 'active' : ''}">Admin Dashboard</a>
                                </li>
                                <li>
                                    <a href="${pageContext.request.contextPath}/admin/books"
                                       class="nav-link ${pageName == 'admin_books' ? 'active' : ''}">Manage Books</a>
                                </li>
                                <li>
                                    <a href="${pageContext.request.contextPath}/admin/borrowings"
                                       class="nav-link ${pageName == 'admin_borrowings' ? 'active' : ''}">Requests &amp; Loans</a>
                                </li>
                                <li>
                                    <a href="${pageContext.request.contextPath}/admin/users"
                                       class="nav-link ${pageName == 'admin_users' ? 'active' : ''}">Students</a>
                                </li>
                            </c:if>
                        </c:if>
                    </ul>
                </nav>

                <div class="nav-actions">
                    <c:choose>
                        <c:when test="${not empty sessionScope.loggedUser}">
                            <div class="user-badge">
                                <span><c:out value="${sessionScope.loggedUser.fullName}"/></span>
                                <span class="role-pill ${sessionScope.loggedUser.admin ? 'admin-pill' : ''}">${sessionScope.loggedUser.role}</span>
                            </div>
                            <a href="${pageContext.request.contextPath}/logout" class="btn btn-secondary btn-sm">Logout</a>
                        </c:when>
                        <c:otherwise>
                            <a href="${pageContext.request.contextPath}/login" class="btn btn-secondary btn-sm">Sign In</a>
                            <a href="${pageContext.request.contextPath}/register" class="btn btn-primary btn-sm">Register</a>
                        </c:otherwise>
                    </c:choose>
                </div>
            </div>
        </div>
    </header>

    <main class="main-content">
        <c:if test="${not empty param.msg}">
            <div class="alert ${(param.error != null || param.borrow_error != null || param.return_error != null) ? 'alert-danger' : 'alert-success'}">
                <span><c:out value="${param.msg}"/></span>
                <button type="button" class="btn-sm" style="background:none; border:none; cursor:pointer; font-weight:700;" onclick="this.parentElement.remove()">&#10005;</button>
            </div>
        </c:if>
        <c:if test="${param.error == 'login_required' && empty param.msg}">
            <div class="alert alert-warning">
                <span>Please sign in to access this page.</span>
                <button type="button" class="btn-sm" style="background:none; border:none; cursor:pointer; font-weight:700;" onclick="this.parentElement.remove()">&#10005;</button>
            </div>
        </c:if>
        <c:if test="${not empty errorMessage}">
            <div class="alert alert-danger">
                <span><c:out value="${errorMessage}"/></span>
                <button type="button" class="btn-sm" style="background:none; border:none; cursor:pointer; font-weight:700;" onclick="this.parentElement.remove()">&#10005;</button>
            </div>
        </c:if>
        <c:if test="${not empty successMessage}">
            <div class="alert alert-success">
                <span><c:out value="${successMessage}"/></span>
                <button type="button" class="btn-sm" style="background:none; border:none; cursor:pointer; font-weight:700;" onclick="this.parentElement.remove()">&#10005;</button>
            </div>
        </c:if>
