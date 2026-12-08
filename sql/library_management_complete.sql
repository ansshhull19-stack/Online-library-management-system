-- ====================================================================
-- Online Library Management System (LibraryHub) - Complete SQL Setup
-- Compatible with MySQL 8.0+
-- Contains: Schema DDL + Foreign Keys + Check Constraints + Seed Data
-- ====================================================================

CREATE DATABASE IF NOT EXISTS library_management
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE library_management;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS borrowings;
DROP TABLE IF EXISTS admins;
DROP TABLE IF EXISTS books;
DROP TABLE IF EXISTS users;
SET FOREIGN_KEY_CHECKS = 1;

-- --------------------------------------------------------------------
-- 1. USERS TABLE (Student and Admin Accounts)
-- --------------------------------------------------------------------
CREATE TABLE users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(100) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    phone VARCHAR(20),
    role ENUM('STUDENT', 'ADMIN') NOT NULL DEFAULT 'STUDENT',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_username (username),
    INDEX idx_user_email (email),
    INDEX idx_user_role (role)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- --------------------------------------------------------------------
-- 2. ADMINS TABLE (Staff & Role Metadata)
-- --------------------------------------------------------------------
CREATE TABLE admins (
    admin_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL UNIQUE,
    department VARCHAR(100) NOT NULL DEFAULT 'Library Administration',
    employee_code VARCHAR(50) NOT NULL UNIQUE,
    access_level VARCHAR(20) NOT NULL DEFAULT 'SUPER_ADMIN',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_admins_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- --------------------------------------------------------------------
-- 3. BOOKS TABLE (Library Catalog Inventory)
-- --------------------------------------------------------------------
CREATE TABLE books (
    book_id INT AUTO_INCREMENT PRIMARY KEY,
    isbn VARCHAR(20) NOT NULL UNIQUE,
    title VARCHAR(200) NOT NULL,
    author VARCHAR(150) NOT NULL,
    category VARCHAR(50) NOT NULL,
    publisher VARCHAR(100),
    publication_year INT,
    total_copies INT NOT NULL DEFAULT 1,
    available_copies INT NOT NULL DEFAULT 1,
    location_shelf VARCHAR(50),
    cover_image_url VARCHAR(255),
    description TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_total_copies CHECK (total_copies >= 0),
    CONSTRAINT chk_available_copies CHECK (available_copies >= 0 AND available_copies <= total_copies),
    INDEX idx_books_title (title),
    INDEX idx_books_author (author),
    INDEX idx_books_category (category),
    INDEX idx_books_isbn (isbn)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- --------------------------------------------------------------------
-- 4. BORROWINGS TABLE (Issue Requests, Active Loans, Returns & Fines)
-- --------------------------------------------------------------------
CREATE TABLE borrowings (
    borrow_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    book_id INT NOT NULL,
    borrow_date DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    due_date DATETIME NOT NULL,
    return_date DATETIME NULL,
    status ENUM('PENDING', 'BORROWED', 'RETURNED', 'OVERDUE', 'REJECTED') NOT NULL DEFAULT 'PENDING',
    fine_amount DECIMAL(6,2) NOT NULL DEFAULT 0.00,
    notes VARCHAR(255),
    CONSTRAINT fk_borrowings_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE RESTRICT,
    CONSTRAINT fk_borrowings_book FOREIGN KEY (book_id) REFERENCES books(book_id) ON DELETE RESTRICT,
    INDEX idx_borrowings_user_status (user_id, status),
    INDEX idx_borrowings_book (book_id),
    INDEX idx_borrowings_status (status),
    INDEX idx_borrowings_due_date (due_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- --------------------------------------------------------------------
-- 5. SEED USERS & ADMINS (BCrypt hashed credentials)
-- --------------------------------------------------------------------
INSERT INTO users (user_id, username, email, password_hash, full_name, phone, role) VALUES
(1, 'admin', 'admin@library.edu', '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBPj/gCclq6t0e', 'System Administrator', '+1-555-0199', 'ADMIN'),
(2, 'john_doe', 'john.doe@university.edu', '$2a$12$U1O0uE.Z8Ea6I2sV7X/Hpef0zW3eZ2K7w4e7f2V0n1l3q5r7s9u2a', 'John Doe', '+1-555-0101', 'STUDENT'),
(3, 'emma_watson', 'emma.w@university.edu', '$2a$12$U1O0uE.Z8Ea6I2sV7X/Hpef0zW3eZ2K7w4e7f2V0n1l3q5r7s9u2a', 'Emma Watson', '+1-555-0102', 'STUDENT'),
(4, 'alex_smith', 'alex.smith@university.edu', '$2a$12$U1O0uE.Z8Ea6I2sV7X/Hpef0zW3eZ2K7w4e7f2V0n1l3q5r7s9u2a', 'Alex Smith', '+1-555-0103', 'STUDENT');

INSERT INTO admins (admin_id, user_id, department, employee_code, access_level) VALUES
(1, 1, 'Department of Library Services', 'LIB-EMP-001', 'SUPER_ADMIN');

-- --------------------------------------------------------------------
-- 6. SEED BOOKS CATALOG
-- --------------------------------------------------------------------
INSERT INTO books (book_id, isbn, title, author, category, publisher, publication_year, total_copies, available_copies, location_shelf, description) VALUES
(1, '978-0132350884', 'Clean Code: A Handbook of Agile Software Craftsmanship', 'Robert C. Martin', 'Computer Science', 'Prentice Hall', 2008, 5, 4, 'CS-A1-01', 'Even bad code can function. But if code isn''t clean, it can bring a development organization to its knees.'),
(2, '978-0201633610', 'Design Patterns: Elements of Reusable Object-Oriented Software', 'Erich Gamma, Richard Helm, Ralph Johnson, John Vlissides', 'Computer Science', 'Addison-Wesley', 1994, 4, 3, 'CS-A1-02', 'Capturing a wealth of experience about the design of object-oriented software, four top-notch designers present a catalog of simple and succinct solutions.'),
(3, '978-0134685991', 'Effective Java (3rd Edition)', 'Joshua Bloch', 'Computer Science', 'Addison-Wesley', 2018, 6, 5, 'CS-A1-03', 'The definitive guide to best-practices Java programming from former Sun Microsystems Chief Java Architect.'),
(4, '978-0262033848', 'Introduction to Algorithms (4th Edition)', 'Thomas H. Cormen, Charles E. Leiserson, Ronald L. Rivest, Clifford Stein', 'Computer Science', 'MIT Press', 2022, 5, 5, 'CS-A2-01', 'A comprehensive textbook covering a broad range of algorithms in depth, yet making their design accessible to all levels.'),
(5, '978-0596007126', 'Head First Design Patterns', 'Eric Freeman, Elisabeth Robson', 'Computer Science', 'O''Reilly Media', 2004, 4, 3, 'CS-A2-02', 'A brain-friendly guide to building extensible, maintainable software design patterns.'),
(6, '978-1449373320', 'Designing Data-Intensive Applications', 'Martin Kleppmann', 'Database & Systems', 'O''Reilly Media', 2017, 3, 2, 'DB-B1-01', 'The big ideas behind reliable, scalable, and maintainable data systems in modern software architecture.'),
(7, '978-0131103627', 'The C Programming Language (2nd Edition)', 'Brian W. Kernighan, Dennis M. Ritchie', 'Computer Science', 'Prentice Hall', 1988, 3, 3, 'CS-A3-01', 'Written by the developers of C, this authoritative classic guide explains C programming principles.'),
(8, '978-0262035613', 'Deep Learning', 'Ian Goodfellow, Yoshua Bengio, Aaron Courville', 'Artificial Intelligence', 'MIT Press', 2016, 4, 4, 'AI-C1-01', 'An introduction to a broad range of topics in deep learning, covering mathematical and conceptual background.'),
(9, '978-0062316097', 'Sapiens: A Brief History of Humankind', 'Yuval Noah Harari', 'History & Philosophy', 'Harper', 2015, 6, 6, 'GEN-D1-01', 'Explores how an insignificant ape became the ruler of planet Earth, capable of splitting the atom and journeying to the moon.'),
(10, '978-0451524935', '1984', 'George Orwell', 'Classic Literature', 'Signet Classic', 1949, 8, 7, 'LIT-E1-01', 'A dystopian social science fiction novel and cautionary tale about totalitarianism and mass surveillance.');

-- --------------------------------------------------------------------
-- 7. SEED SAMPLE BORROWINGS & ISSUE REQUESTS
-- --------------------------------------------------------------------
INSERT INTO borrowings (borrow_id, user_id, book_id, borrow_date, due_date, return_date, status, fine_amount, notes) VALUES
(1, 2, 1, DATE_SUB(NOW(), INTERVAL 5 DAY), DATE_ADD(NOW(), INTERVAL 9 DAY), NULL, 'BORROWED', 0.00, 'Student semester checkout'),
(2, 2, 2, DATE_SUB(NOW(), INTERVAL 20 DAY), DATE_SUB(NOW(), INTERVAL 6 DAY), DATE_SUB(NOW(), INTERVAL 5 DAY), 'RETURNED', 0.00, 'Returned on time at library desk'),
(3, 3, 6, DATE_SUB(NOW(), INTERVAL 18 DAY), DATE_SUB(NOW(), INTERVAL 4 DAY), NULL, 'OVERDUE', 4.00, 'Overdue notice sent to student email'),
(4, 4, 5, DATE_SUB(NOW(), INTERVAL 3 DAY), DATE_ADD(NOW(), INTERVAL 11 DAY), NULL, 'BORROWED', 0.00, 'Study group preparation'),
(5, 2, 3, NOW(), DATE_ADD(NOW(), INTERVAL 14 DAY), NULL, 'PENDING', 0.00, 'Awaiting librarian issue approval');

ALTER TABLE users AUTO_INCREMENT = 10;
ALTER TABLE books AUTO_INCREMENT = 20;
ALTER TABLE borrowings AUTO_INCREMENT = 10;
ALTER TABLE admins AUTO_INCREMENT = 5;
