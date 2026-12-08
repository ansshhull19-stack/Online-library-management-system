<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Home - LibraryHub" />
<c:set var="pageName" value="home" />
<jsp:include page="common/header.jsp" />

<section class="hero">
    <span class="hero-pill">Academic Digital Library Platform</span>
    <h1>Smart Campus Library Management</h1>
    <p>Explore curated academic textbooks, inspect real-time shelf availability, submit book issue requests, and track due dates seamlessly.</p>

    <form method="GET" action="${pageContext.request.contextPath}/catalog" class="hero-search-form">
        <input type="text" name="q" placeholder="Search books by title, author, category, or ISBN..." />
        <button type="submit" class="btn btn-primary">Search Catalog</button>
    </form>

    <div class="hero-actions">
        <a href="${pageContext.request.contextPath}/catalog" class="btn btn-secondary">Browse All Books</a>
        <c:choose>
            <c:when test="${not empty sessionScope.loggedUser}">
                <a href="${pageContext.request.contextPath}${sessionScope.loggedUser.dashboardRoute}"
                   class="btn btn-secondary" style="background:rgba(255,255,255,0.16); color:#fff; border-color:rgba(255,255,255,0.35);">
                    Open My Dashboard &rarr;
                </a>
            </c:when>
            <c:otherwise>
                <a href="${pageContext.request.contextPath}/register"
                   class="btn btn-secondary" style="background:rgba(255,255,255,0.16); color:#fff; border-color:rgba(255,255,255,0.35);">
                    Student Registration
                </a>
            </c:otherwise>
        </c:choose>
    </div>
</section>

<!-- Library Inventory Overview Statistics -->
<section class="stats-grid">
    <div class="stat-card">
        <div class="stat-icon stat-blue">&#128214;</div>
        <div class="stat-info">
            <div class="stat-value">${totalTitles}</div>
            <div class="stat-label">Book Titles</div>
        </div>
    </div>

    <div class="stat-card">
        <div class="stat-icon stat-green">&#9989;</div>
        <div class="stat-info">
            <div class="stat-value">${availableCopies} / ${totalCopies}</div>
            <div class="stat-label">Available / Total Copies</div>
        </div>
    </div>

    <div class="stat-card">
        <div class="stat-icon stat-yellow">&#128260;</div>
        <div class="stat-info">
            <div class="stat-value">${activeLoans}</div>
            <div class="stat-label">Active Issued Books</div>
        </div>
    </div>

    <div class="stat-card">
        <div class="stat-icon stat-purple">&#127891;</div>
        <div class="stat-info">
            <div class="stat-value">${registeredStudents}</div>
            <div class="stat-label">Enrolled Students</div>
        </div>
    </div>
</section>

<!-- Featured Books Section -->
<section style="margin-bottom: 3rem;">
    <div class="page-header" style="margin-bottom: 1.35rem;">
        <div>
            <h2 style="font-size: 1.45rem; font-weight: 800; color: #0f172a;">Featured Academic Collection</h2>
            <p class="page-subtitle">Popular textbooks with live stock indicators and one-click issue requests</p>
        </div>
        <a href="${pageContext.request.contextPath}/catalog" class="btn btn-secondary btn-sm">Explore Full Catalog &rarr;</a>
    </div>

    <div class="book-grid">
        <c:forEach var="book" items="${featuredBooks}">
            <div class="book-card">
                <div class="book-header">
                    <span class="category-badge"><c:out value="${book.category}"/></span>
                    <span class="isbn-code">ISBN: <c:out value="${book.isbn}"/></span>
                </div>
                <div class="book-body">
                    <h3 class="book-title"><c:out value="${book.title}"/></h3>
                    <p class="book-author">by <c:out value="${book.author}"/></p>
                    <p class="book-description"><c:out value="${book.description}"/></p>

                    <div class="book-availability-bar">
                        <div class="progress-track">
                            <div class="progress-fill ${book.availableCopies == 0 ? 'red' : (book.availableCopies == 1 ? 'amber' : 'green')}"
                                 style="width: ${book.availabilityPercentage}%;"></div>
                        </div>
                    </div>

                    <div class="book-meta">
                        <span>Shelf: <strong><c:out value="${book.locationShelf != null ? book.locationShelf : 'General'}"/></strong></span>
                        <c:choose>
                            <c:when test="${book.availableCopies > 1}">
                                <span class="badge badge-success">${book.availableCopies} / ${book.totalCopies} available</span>
                            </c:when>
                            <c:when test="${book.availableCopies == 1}">
                                <span class="badge badge-warning">1 / ${book.totalCopies} left</span>
                            </c:when>
                            <c:otherwise>
                                <span class="badge badge-danger">Out of stock</span>
                            </c:otherwise>
                        </c:choose>
                    </div>
                </div>
                <div class="book-footer">
                    <a href="${pageContext.request.contextPath}/book-details?id=${book.bookId}" class="btn btn-secondary btn-sm">Details</a>
                    <c:choose>
                        <c:when test="${not empty sessionScope.loggedUser}">
                            <c:choose>
                                <c:when test="${book.availableCopies > 0}">
                                    <button type="button" class="btn btn-primary btn-sm" style="flex: 1;"
                                            data-book-id="${book.bookId}"
                                            data-book-title="<c:out value='${book.title}'/>"
                                            data-book-author="<c:out value='${book.author}'/>"
                                            data-book-available="${book.availableCopies}"
                                            onclick="openBorrowFromElement(this)">
                                        Request Issue
                                    </button>
                                </c:when>
                                <c:otherwise>
                                    <button class="btn btn-secondary btn-sm" style="flex: 1;" disabled>Unavailable</button>
                                </c:otherwise>
                            </c:choose>
                        </c:when>
                        <c:otherwise>
                            <a href="${pageContext.request.contextPath}/login?redirect=/catalog" class="btn btn-primary btn-sm" style="flex: 1;">Sign in to Request</a>
                        </c:otherwise>
                    </c:choose>
                </div>
            </div>
        </c:forEach>
    </div>
</section>

<!-- Issue Request Confirmation Modal -->
<div id="borrowModal" class="modal-overlay">
    <div class="modal-content">
        <div class="modal-header">
            <h3>Submit Book Issue Request</h3>
            <button class="modal-close" onclick="closeModal('borrowModal')">&times;</button>
        </div>
        <form method="POST" action="${pageContext.request.contextPath}/issue-request">
            <div class="modal-body">
                <input type="hidden" id="borrowBookId" name="bookId" value="" />
                <h4 id="borrowModalTitle" style="font-size: 1.2rem; color: #0f172a; margin-bottom: 0.25rem;"></h4>
                <p id="borrowModalAuthor" style="color: #64748b; font-size: 0.95rem; margin-bottom: 0.85rem;"></p>
                <div id="borrowModalStock" class="badge badge-success" style="margin-bottom: 1.15rem;"></div>

                <div class="form-group">
                    <label class="form-label" for="borrowRequestNotes">Request Note (Optional)</label>
                    <input type="text" id="borrowRequestNotes" name="notes" class="form-control"
                           placeholder="e.g. Needed for CS semester coursework" />
                </div>

                <div style="background: #eff6ff; border: 1px solid #bfdbfe; border-radius: 8px; padding: 1rem; font-size: 0.88rem; color: #1e40af;">
                    <strong>Issue Approval &amp; Loan Terms:</strong>
                    <ul style="margin-left: 1.25rem; margin-top: 0.45rem; line-height: 1.5;">
                        <li>Your issue request enters <strong>PENDING</strong> status for librarian review.</li>
                        <li>Upon approval, standard loan period is <strong>14 days</strong> from issue date.</li>
                        <li>Late returns incur an overdue fee of <strong>$1.00/day</strong>.</li>
                    </ul>
                </div>
            </div>
            <div class="modal-footer">
                <button type="button" class="btn btn-secondary btn-sm" onclick="closeModal('borrowModal')">Cancel</button>
                <button type="submit" class="btn btn-primary btn-sm">Submit Issue Request</button>
            </div>
        </form>
    </div>
</div>

<jsp:include page="common/footer.jsp" />
