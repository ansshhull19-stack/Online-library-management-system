/**
 * Online Library Management System (LibraryHub) - Client Script v2.0
 */

document.addEventListener('DOMContentLoaded', () => {
    initLiveSearch();
    initRegistrationValidation();
    initMobileNav();
});

// --------------------------------------------------------------------
// Responsive Mobile Navigation Drawer
// --------------------------------------------------------------------
function initMobileNav() {
    const toggleBtn = document.getElementById('navToggleBtn');
    const navWrapper = document.getElementById('navLinksWrapper');
    if (toggleBtn && navWrapper) {
        toggleBtn.addEventListener('click', () => {
            navWrapper.classList.toggle('open');
        });
    }
}

// --------------------------------------------------------------------
// Modal Dialog Controls
// --------------------------------------------------------------------
function openModal(modalId) {
    const modal = document.getElementById(modalId);
    if (modal) {
        modal.classList.add('active');
        document.body.style.overflow = 'hidden';
    }
}

function closeModal(modalId) {
    const modal = document.getElementById(modalId);
    if (modal) {
        modal.classList.remove('active');
        document.body.style.overflow = '';
    }
}

window.addEventListener('click', (e) => {
    if (e.target.classList && e.target.classList.contains('modal-overlay')) {
        e.target.classList.remove('active');
        document.body.style.overflow = '';
    }
});

// --------------------------------------------------------------------
// Safe Dataset-Based Modal Openers (Immune to Quotes/Apostrophes)
// --------------------------------------------------------------------
function openBorrowFromElement(btn) {
    const d = btn.dataset;
    showBorrowModal(d.bookId, d.bookTitle, d.bookAuthor, d.bookAvailable);
}

function showBorrowModal(bookId, bookTitle, author, availableCopies) {
    const modal = document.getElementById('borrowModal');
    if (!modal) return;

    document.getElementById('borrowBookId').value = bookId;
    document.getElementById('borrowModalTitle').textContent = bookTitle;
    document.getElementById('borrowModalAuthor').textContent = 'By ' + author;
    document.getElementById('borrowModalStock').textContent = availableCopies + ' copies currently available';
    const notesInput = document.getElementById('borrowRequestNotes');
    if (notesInput) notesInput.value = '';

    openModal('borrowModal');
}

function openAddBookModal() {
    const form = document.getElementById('bookForm');
    if (form) {
        form.reset();
        document.getElementById('bookAction').value = 'add';
        document.getElementById('bookModalHeader').textContent = 'Add New Book to Catalog';
        document.getElementById('bookIdInput').value = '';
        document.getElementById('isbnInput').readOnly = false;
        document.getElementById('availableCopiesGroup').style.display = 'none';
    }
    openModal('bookModal');
}

function openEditBookFromButton(btn) {
    const d = btn.dataset;
    openEditBookModal({
        bookId: d.bookId,
        isbn: d.isbn,
        title: d.title,
        author: d.author,
        category: d.category,
        publisher: d.publisher,
        publicationYear: d.publicationYear,
        totalCopies: d.totalCopies,
        availableCopies: d.availableCopies,
        locationShelf: d.locationShelf,
        description: d.description
    });
}

function openEditBookModal(book) {
    const form = document.getElementById('bookForm');
    if (!form) return;

    document.getElementById('bookAction').value = 'edit';
    document.getElementById('bookModalHeader').textContent = 'Edit Book Details';
    document.getElementById('bookIdInput').value = book.bookId || '';
    document.getElementById('isbnInput').value = book.isbn || '';
    document.getElementById('titleInput').value = book.title || '';
    document.getElementById('authorInput').value = book.author || '';
    document.getElementById('categoryInput').value = book.category || '';
    document.getElementById('publisherInput').value = book.publisher || '';
    document.getElementById('yearInput').value = book.publicationYear || '';
    document.getElementById('totalCopiesInput').value = book.totalCopies || 1;
    document.getElementById('availableCopiesInput').value = book.availableCopies != null ? book.availableCopies : 1;
    document.getElementById('shelfInput').value = book.locationShelf || '';
    document.getElementById('descriptionInput').value = book.description || '';
    document.getElementById('availableCopiesGroup').style.display = 'block';

    openModal('bookModal');
}

// --------------------------------------------------------------------
// Demo Account Quick Fill Helper
// --------------------------------------------------------------------
function fillDemoCredentials(user, pass) {
    const u = document.getElementById('username');
    const p = document.getElementById('password');
    if (u && p) {
        u.value = user;
        p.value = pass;
        u.focus();
    }
}

// --------------------------------------------------------------------
// Live Search & Catalog AJAX Filtering
// --------------------------------------------------------------------
function initLiveSearch() {
    const searchInput = document.getElementById('searchInput');
    const catalogContainer = document.getElementById('catalogContainer');
    if (!searchInput || !catalogContainer) return;

    let debounceTimer;
    searchInput.addEventListener('input', () => {
        clearTimeout(debounceTimer);
        debounceTimer = setTimeout(() => {
            const query = searchInput.value.trim();
            const categorySelect = document.getElementById('categorySelect');
            const category = categorySelect ? categorySelect.value : 'ALL';
            const sortSelect = document.getElementById('sortSelect');
            const sort = sortSelect ? sortSelect.value : 'title';
            const availableCheck = document.getElementById('availableCheck');
            const available = availableCheck && availableCheck.checked ? '1' : '0';

            const url = `${window.contextPath || ''}/catalog?format=json&q=${encodeURIComponent(query)}&category=${encodeURIComponent(category)}&sort=${encodeURIComponent(sort)}&available=${available}`;

            fetch(url)
                .then(res => res.json())
                .then(data => {
                    renderCatalogCards(data.books);
                    const countLabel = document.getElementById('catalogCountLabel');
                    if (countLabel && data.books) {
                        countLabel.innerHTML = `Showing <strong>${data.books.length}</strong> of <strong>${data.totalResults}</strong> books`;
                    }
                })
                .catch(err => console.log('Live search error:', err));
        }, 280);
    });
}

function renderCatalogCards(books) {
    const container = document.getElementById('catalogContainer');
    if (!container) return;

    if (!books || books.length === 0) {
        container.innerHTML = `
            <div style="grid-column: 1 / -1; text-align: center; padding: 3.5rem; background: #fff; border-radius: 12px; border: 1px solid #e2e8f0;">
                <p style="font-size: 1.15rem; font-weight: 700; color: #334155; margin-bottom: 0.5rem;">No books match your search criteria</p>
                <p style="color: #64748b; margin-bottom: 1.25rem;">Try clearing filters or searching another title, author, or ISBN.</p>
                <a href="${window.contextPath || ''}/catalog" class="btn btn-secondary btn-sm">Reset Filters</a>
            </div>
        `;
        return;
    }

    let html = '';
    books.forEach(b => {
        const avail = Number(b.availableCopies || 0);
        const total = Math.max(1, Number(b.totalCopies || 1));
        const pct = Math.min(100, Math.round((avail / total) * 100));
        const isAvail = avail > 0;
        const barColor = avail === 0 ? 'red' : (avail === 1 ? 'amber' : 'green');
        const stockBadge = isAvail
            ? `<span class="badge ${avail === 1 ? 'badge-warning' : 'badge-success'}">${avail} / ${total} available</span>`
            : `<span class="badge badge-danger">Out of stock</span>`;

        const actionBtn = window.isLoggedIn
            ? (isAvail
                ? `<button type="button" class="btn btn-primary btn-sm" style="flex:1;"
                           data-book-id="${b.bookId}"
                           data-book-title="${escapeHtml(b.title)}"
                           data-book-author="${escapeHtml(b.author)}"
                           data-book-available="${avail}"
                           onclick="openBorrowFromElement(this)">Request Issue</button>`
                : `<button class="btn btn-secondary btn-sm" style="flex:1;" disabled>Unavailable</button>`)
            : `<a href="${window.contextPath || ''}/login?redirect=/catalog" class="btn btn-primary btn-sm" style="flex:1;">Sign in to Request</a>`;

        html += `
            <div class="book-card">
                <div class="book-header">
                    <span class="category-badge">${escapeHtml(b.category)}</span>
                    <span class="isbn-code">ISBN: ${escapeHtml(b.isbn)}</span>
                </div>
                <div class="book-body">
                    <h3 class="book-title">${escapeHtml(b.title)}</h3>
                    <p class="book-author">by ${escapeHtml(b.author)}</p>
                    <p class="book-description">${escapeHtml(b.description || 'Academic library textbook.')}</p>
                    <div class="book-availability-bar">
                        <div class="progress-track"><div class="progress-fill ${barColor}" style="width: ${pct}%;"></div></div>
                    </div>
                    <div class="book-meta">
                        <span>Shelf: <strong>${escapeHtml(b.locationShelf || 'General')}</strong></span>
                        ${stockBadge}
                    </div>
                </div>
                <div class="book-footer">
                    <a href="${window.contextPath || ''}/book-details?id=${b.bookId}" class="btn btn-secondary btn-sm">Details</a>
                    ${actionBtn}
                </div>
            </div>
        `;
    });

    container.innerHTML = html;
}

function escapeHtml(str) {
    if (!str) return '';
    return String(str)
        .replace(/&/g, "&amp;")
        .replace(/</g, "&lt;")
        .replace(/>/g, "&gt;")
        .replace(/"/g, "&quot;")
        .replace(/'/g, "&#039;");
}

// --------------------------------------------------------------------
// Registration Client Validation
// --------------------------------------------------------------------
function initRegistrationValidation() {
    const regForm = document.getElementById('registerForm');
    if (!regForm) return;

    regForm.addEventListener('submit', (e) => {
        const pass = document.getElementById('password').value;
        const confirm = document.getElementById('confirmPassword').value;

        if (pass.length < 6) {
            e.preventDefault();
            alert('Password must be at least 6 characters in length.');
            return;
        }

        if (pass !== confirm) {
            e.preventDefault();
            alert('Passwords do not match. Please verify.');
        }
    });
}
