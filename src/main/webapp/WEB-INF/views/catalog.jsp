<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Book Catalog - LibraryHub" />
<c:set var="pageName" value="catalog" />
<jsp:include page="common/header.jsp" />

<div class="page-header" style="margin-bottom: 1.5rem;">
    <div>
        <h1 class="page-title">Library Book Catalog</h1>
        <p class="page-subtitle">Advanced search by title, author, category, or ISBN with live copy availability indicators.</p>
    </div>
</div>

<!-- Search, Category, Sort & Availability Filters -->
<div class="filter-card">
    <form method="GET" action="${pageContext.request.contextPath}/catalog" class="filter-form">
        <div>
            <input type="text" id="searchInput" name="q" class="form-control"
                   placeholder="Search by title, author, category, or ISBN..."
                   value="<c:out value='${searchQuery}'/>" autocomplete="off" />
        </div>

        <div>
            <select id="categorySelect" name="category" class="form-control" onchange="this.form.submit()">
                <option value="ALL">All Categories</option>
                <c:forEach var="cat" items="${categories}">
                    <option value="<c:out value='${cat}'/>" ${selectedCategory == cat ? 'selected' : ''}><c:out value="${cat}"/></option>
                </c:forEach>
            </select>
        </div>

        <div>
            <select id="sortSelect" name="sort" class="form-control" onchange="this.form.submit()">
                <option value="title" ${selectedSort == 'title' ? 'selected' : ''}>Sort: Title (A-Z)</option>
                <option value="author" ${selectedSort == 'author' ? 'selected' : ''}>Sort: Author (A-Z)</option>
                <option value="available" ${selectedSort == 'available' ? 'selected' : ''}>Sort: Most Available</option>
                <option value="newest" ${selectedSort == 'newest' ? 'selected' : ''}>Sort: Newest Year</option>
            </select>
        </div>

        <div>
            <label class="checkbox-label">
                <input type="checkbox" id="availableCheck" name="available" value="1"
                       ${availableOnly ? 'checked' : ''} onchange="this.form.submit()" />
                <span>In Stock Only</span>
            </label>
        </div>

        <div style="display: flex; gap: 0.45rem;">
            <button type="submit" class="btn btn-primary btn-sm">Search</button>
            <a href="${pageContext.request.contextPath}/catalog" class="btn btn-secondary btn-sm">Reset</a>
        </div>
    </form>
</div>

<!-- Results Counter -->
<div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 1.25rem;">
    <span id="catalogCountLabel" style="font-size: 0.94rem; color: #64748b;">
        Showing <strong>${books.size()}</strong> of <strong>${totalResults}</strong> books
    </span>
</div>

<!-- Books Grid -->
<div id="catalogContainer" class="book-grid">
    <c:choose>
        <c:when test="${not empty books}">
            <c:forEach var="book" items="${books}">
                <div class="book-card">
                    <div class="book-header">
                        <span class="category-badge"><c:out value="${book.category}"/></span>
                        <span class="isbn-code">ISBN: <c:out value="${book.isbn}"/></span>
                    </div>
                    <div class="book-body">
                        <h3 class="book-title"><c:out value="${book.title}"/></h3>
                        <p class="book-author">by <c:out value="${book.author}"/></p>
                        <p class="book-description"><c:out value="${book.description != null ? book.description : 'Academic library textbook.'}"/></p>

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
                                    <span class="badge badge-success">${book.availableCopies} / ${book.totalCopies} in stock</span>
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
        </c:when>
        <c:otherwise>
            <div style="grid-column: 1 / -1; text-align: center; padding: 4rem; background: #fff; border-radius: 12px; border: 1px solid #e2e8f0;">
                <p style="font-size: 1.25rem; font-weight: 700; color: #334155; margin-bottom: 0.5rem;">No books found</p>
                <p style="color: #64748b; margin-bottom: 1.5rem;">Try modifying your search terms or clearing the category filters.</p>
                <a href="${pageContext.request.contextPath}/catalog" class="btn btn-secondary btn-sm">Reset All Filters</a>
            </div>
        </c:otherwise>
    </c:choose>
</div>

<!-- Pagination -->
<c:if test="${totalPages > 1}">
    <div style="display: flex; justify-content: center; gap: 0.5rem; margin-top: 2rem;">
        <c:forEach var="i" begin="1" end="${totalPages}">
            <a href="${pageContext.request.contextPath}/catalog?page=${i}&q=${searchQuery}&category=${selectedCategory}&sort=${selectedSort}&available=${availableOnly ? '1' : '0'}"
               class="btn btn-sm ${currentPage == i ? 'btn-primary' : 'btn-secondary'}">
                ${i}
            </a>
        </c:forEach>
    </div>
</c:if>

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
                           placeholder="e.g. Semester exam reference" />
                </div>

                <div style="background: #eff6ff; border: 1px solid #bfdbfe; border-radius: 8px; padding: 1rem; font-size: 0.88rem; color: #1e40af;">
                    <strong>Issue Approval Policy:</strong>
                    <ul style="margin-left: 1.25rem; margin-top: 0.45rem; line-height: 1.5;">
                        <li>Requests require administrator confirmation before checkout.</li>
                        <li>Standard loan duration is <strong>14 days</strong> once approved.</li>
                        <li>Overdue returns incur a fee of <strong>$1.00/day</strong>.</li>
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
