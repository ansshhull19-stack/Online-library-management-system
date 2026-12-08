<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="${book.title} - Book Details - LibraryHub" />
<c:set var="pageName" value="catalog" />
<jsp:include page="common/header.jsp" />

<div style="margin-bottom: 1.25rem;">
    <a href="${pageContext.request.contextPath}/catalog" class="btn btn-secondary btn-sm">&larr; Back to Book Catalog</a>
</div>

<div class="details-grid">
    <div class="book-cover-card">
        <div>
            <span class="badge" style="background:rgba(255,255,255,0.2); color:#fff; border:1px solid rgba(255,255,255,0.3); margin-bottom: 1rem;">
                <c:out value="${book.category}"/>
            </span>
            <h2 style="font-size: 1.45rem; font-weight: 800; line-height: 1.28; margin-bottom: 0.65rem;">
                <c:out value="${book.title}"/>
            </h2>
            <p style="color: #dbeafe; font-size: 0.95rem;">
                by <strong><c:out value="${book.author}"/></strong>
            </p>
        </div>

        <div style="border-top: 1px solid rgba(255,255,255,0.2); padding-top: 1rem; font-size: 0.85rem;">
            <div style="opacity: 0.8;">ISBN</div>
            <div style="font-family: monospace; font-weight: 700; font-size: 0.95rem;"><c:out value="${book.isbn}"/></div>
        </div>
    </div>

    <div>
        <div style="display: flex; justify-content: space-between; align-items: flex-start; gap: 1rem; flex-wrap: wrap; margin-bottom: 1rem;">
            <div>
                <h1 class="page-title" style="font-size: 1.75rem;"><c:out value="${book.title}"/></h1>
                <p style="font-size: 1.05rem; color: #475569;">Author: <strong><c:out value="${book.author}"/></strong></p>
            </div>
            <c:choose>
                <c:when test="${book.availableCopies > 1}">
                    <span class="badge badge-success" style="font-size: 0.82rem; padding: 0.4rem 0.9rem;">${book.availabilityStatusLabel}</span>
                </c:when>
                <c:when test="${book.availableCopies == 1}">
                    <span class="badge badge-warning" style="font-size: 0.82rem; padding: 0.4rem 0.9rem;">${book.availabilityStatusLabel}</span>
                </c:when>
                <c:otherwise>
                    <span class="badge badge-danger" style="font-size: 0.82rem; padding: 0.4rem 0.9rem;">Out of Stock</span>
                </c:otherwise>
            </c:choose>
        </div>

        <p style="color: #334155; line-height: 1.7; margin-bottom: 1.25rem;">
            <c:out value="${not empty book.description ? book.description : 'Comprehensive academic library volume available for campus students.'}"/>
        </p>

        <div class="meta-spec-grid">
            <div class="meta-spec-box">
                <div class="label">Category</div>
                <div class="value"><c:out value="${book.category}"/></div>
            </div>
            <div class="meta-spec-box">
                <div class="label">Publisher</div>
                <div class="value"><c:out value="${not empty book.publisher ? book.publisher : 'Academic Press'}"/></div>
            </div>
            <div class="meta-spec-box">
                <div class="label">Edition Year</div>
                <div class="value">${book.publicationYear != null ? book.publicationYear : 'N/A'}</div>
            </div>
            <div class="meta-spec-box">
                <div class="label">Shelf Location</div>
                <div class="value"><c:out value="${not empty book.locationShelf ? book.locationShelf : 'General Stack'}"/></div>
            </div>
            <div class="meta-spec-box">
                <div class="label">Copies Available</div>
                <div class="value">${book.availableCopies} of ${book.totalCopies}</div>
            </div>
        </div>

        <div class="progress-row" style="margin-bottom: 1.5rem;">
            <div class="progress-meta">
                <span>Shelf Availability</span>
                <span>${book.availabilityPercentage}% in stock</span>
            </div>
            <div class="progress-track">
                <div class="progress-fill ${book.availableCopies == 0 ? 'red' : (book.availableCopies == 1 ? 'amber' : 'green')}"
                     style="width: ${book.availabilityPercentage}%;"></div>
            </div>
        </div>

        <!-- Issue Request Action Panel -->
        <div style="background: #f8fafc; border: 1px solid #e2e8f0; border-radius: 12px; padding: 1.25rem;">
            <c:choose>
                <c:when test="${empty sessionScope.loggedUser}">
                    <p style="color: #475569; margin-bottom: 0.85rem;">Sign in with your student account to submit an issue request for this book.</p>
                    <a href="${pageContext.request.contextPath}/login?redirect=/book-details?id=${book.bookId}" class="btn btn-primary">Sign In to Request Issue</a>
                </c:when>
                <c:when test="${not empty activeLoanForBook}">
                    <div class="alert ${activeLoanForBook.pending ? 'alert-warning' : 'alert-success'}" style="margin-bottom: 0.75rem;">
                        <span>
                            <c:choose>
                                <c:when test="${activeLoanForBook.pending}">
                                    You currently have a <strong>PENDING</strong> issue request (#${activeLoanForBook.borrowId}) for this book awaiting admin approval.
                                </c:when>
                                <c:otherwise>
                                    You currently have this book issued under Loan #${activeLoanForBook.borrowId} (Status: <strong>${activeLoanForBook.status}</strong>).
                                </c:otherwise>
                            </c:choose>
                        </span>
                    </div>
                    <a href="${pageContext.request.contextPath}/loans" class="btn btn-secondary btn-sm">View in My Loans &rarr;</a>
                </c:when>
                <c:when test="${book.availableCopies > 0}">
                    <form method="POST" action="${pageContext.request.contextPath}/issue-request" style="display: flex; gap: 0.75rem; flex-wrap: wrap; align-items: flex-end;">
                        <input type="hidden" name="bookId" value="${book.bookId}" />
                        <div style="flex: 1; min-width: 220px;">
                            <label class="form-label" for="detailNote">Issue Request Note (Optional)</label>
                            <input type="text" id="detailNote" name="notes" class="form-control"
                                   placeholder="e.g. Course reference for upcoming project" />
                        </div>
                        <button type="submit" class="btn btn-primary">Request Book Issue (14 Days)</button>
                    </form>
                </c:when>
                <c:otherwise>
                    <button class="btn btn-secondary" disabled>Currently Out of Stock</button>
                </c:otherwise>
            </c:choose>
        </div>
    </div>
</div>

<!-- Related Books in Category -->
<c:if test="${not empty relatedBooks}">
    <section>
        <h2 style="font-size: 1.35rem; font-weight: 800; color: #0f172a; margin-bottom: 1.25rem;">
            Related Books in <c:out value="${book.category}"/>
        </h2>
        <div class="book-grid">
            <c:forEach var="rel" items="${relatedBooks}">
                <div class="book-card">
                    <div class="book-header">
                        <span class="category-badge"><c:out value="${rel.category}"/></span>
                        <span class="isbn-code">ISBN: <c:out value="${rel.isbn}"/></span>
                    </div>
                    <div class="book-body">
                        <h3 class="book-title"><c:out value="${rel.title}"/></h3>
                        <p class="book-author">by <c:out value="${rel.author}"/></p>
                        <div class="book-meta">
                            <span>Shelf: <strong><c:out value="${rel.locationShelf}"/></strong></span>
                            <span class="badge ${rel.availableCopies > 0 ? 'badge-success' : 'badge-danger'}">${rel.availableCopies} available</span>
                        </div>
                    </div>
                    <div class="book-footer">
                        <a href="${pageContext.request.contextPath}/book-details?id=${rel.bookId}" class="btn btn-secondary btn-sm btn-block">View Details</a>
                    </div>
                </div>
            </c:forEach>
        </div>
    </section>
</c:if>

<jsp:include page="common/footer.jsp" />
