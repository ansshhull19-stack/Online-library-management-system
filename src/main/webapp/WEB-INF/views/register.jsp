<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Student Registration - LibraryHub" />
<c:set var="pageName" value="register" />
<jsp:include page="common/header.jsp" />

<div class="auth-wrapper">
    <div class="auth-card" style="max-width: 530px;">
        <div class="auth-header">
            <div class="brand-icon" style="margin: 0 auto 1rem; width: 52px; height: 52px;">
                <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2"><path d="M16 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"></path><circle cx="8.5" cy="7" r="4"></circle><line x1="20" y1="8" x2="20" y2="14"></line><line x1="23" y1="11" x2="17" y2="11"></line></svg>
            </div>
            <h2>Create Student Account</h2>
            <p>Register to request books, check shelf availability, and track due dates</p>
        </div>

        <form id="registerForm" method="POST" action="${pageContext.request.contextPath}/register">
            <div class="form-group">
                <label class="form-label" for="fullName">Full Name *</label>
                <input type="text" id="fullName" name="fullName" class="form-control"
                       placeholder="e.g. Anshul Sharma" value="<c:out value='${fullName}'/>" required />
            </div>

            <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 1rem;">
                <div class="form-group">
                    <label class="form-label" for="username">Username *</label>
                    <input type="text" id="username" name="username" class="form-control"
                           placeholder="e.g. anshul_s" value="<c:out value='${username}'/>" required />
                </div>
                <div class="form-group">
                    <label class="form-label" for="phone">Phone Number</label>
                    <input type="tel" id="phone" name="phone" class="form-control"
                           placeholder="e.g. +91-9876543210" value="<c:out value='${phone}'/>" />
                </div>
            </div>

            <div class="form-group">
                <label class="form-label" for="email">Student Email *</label>
                <input type="email" id="email" name="email" class="form-control"
                       placeholder="e.g. anshul@university.edu" value="<c:out value='${email}'/>" required />
            </div>

            <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 1rem;">
                <div class="form-group">
                    <label class="form-label" for="password">Password *</label>
                    <input type="password" id="password" name="password" class="form-control"
                           placeholder="Min 6 characters" required />
                </div>
                <div class="form-group">
                    <label class="form-label" for="confirmPassword">Confirm Password *</label>
                    <input type="password" id="confirmPassword" name="confirmPassword" class="form-control"
                           placeholder="Repeat password" required />
                </div>
            </div>

            <button type="submit" class="btn btn-primary btn-block" style="padding: 0.78rem; margin-top: 0.75rem;">
                Complete Registration
            </button>
        </form>

        <div class="form-footer">
            Already have an active account?
            <a href="${pageContext.request.contextPath}/login" style="font-weight: 700;">Sign in here</a>
        </div>
    </div>
</div>

<jsp:include page="common/footer.jsp" />
