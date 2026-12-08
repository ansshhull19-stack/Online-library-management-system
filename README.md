# 📚 Online Library Management System (LibraryHub) — Review 2 Edition

> **Enterprise Java Full-Stack Web Application**  
> Built with **Java 17**, **Jakarta Servlets 6.0**, **JSP 3.1 / JSTL**, **JDBC**, **Apache Tomcat 10.1**, and **MySQL 8.0** (with automatic persistent **H2** fallback).  
> Packaged with **Maven Wrapper (`mvnw.cmd`)** for zero-prerequisite compilation and testing.

---

## 🌟 Complete Module Features

### 👤 Student / Member Module
- **Registration & Secure Authentication**: Student self-registration with 12-round BCrypt hashing, validation, duplicate checks, and session fixation mitigation.
- **Personalized User Dashboard (`/dashboard`)**: KPI cards (Issued Books vs Max Limit, Pending Requests, Overdue Items, Accrued Fines), due-date reminder banners (`Due in <= 3 days` / `Overdue`), quick catalog search, and one-click returns.
- **Advanced Book Catalog & Search (`/catalog`)**: Live AJAX debounced search by title, author, category, or ISBN; category filtering; **In-Stock Only** filter; and sorting (**Title A–Z**, **Author A–Z**, **Most Available**, **Newest Year**).
- **Rich Book Details View (`/book-details?id=...`)**: Complete book specification sheet, shelf location, percentage availability progress bar, direct issue request form with optional student note, and related books in category.
- **Issue Requests & My Loans (`/loans`)**: Submit book issue requests (`PENDING` status), view issued books with live due-date countdown badges, track overdue fines ($1.00/day), return books, and audit past borrowing history (`RETURNED` / `REJECTED`).

### 🛡️ Administrator Module
- **Admin Control Center (`/admin/dashboard`)**: Real-time library statistics (`Total Titles`, `Available / Total Copies`, `Pending Issue Requests`, `Active Issued Books`, `Overdue Loans`), visual **Catalog Distribution by Category** progress bars, and an instant **Pending Issue Requests Queue**.
- **Issue Approval & Rejection Workflow (`/admin/borrowings`)**: Review student issue requests, **Approve** (atomically verifies stock with `FOR UPDATE` row lock, decrements `available_copies`, assigns 14-day due date) or **Reject** requests, filter by status tabs, and manage returned books.
- **Full Book CRUD Management (`/admin/books`)**: Add new textbooks, update metadata and inventory copies safely (apostrophe-safe HTML dataset handling), and safely delete books with no active or pending loans.
- **Student Directory (`/admin/users`)**: View all enrolled students with active loan counts and total circulation activity.

### 💡 Innovation & Engineering Highlights
- **Background Overdue Monitor (`OverdueMonitorTask` + `AppLifecycleListener`)**: Daemon `ScheduledExecutorService` worker that periodically marks expired loans as `OVERDUE` without blocking HTTP request threads.
- **Layered Architecture & OOP Design**: Clean separation across `model` (`BaseEntity` -> `LibraryMember` -> `User` / `StudentMember` / `Admin`), `exception` (`LibraryException`, `ValidationException`, `DuplicateRecordException`), `dao` (`GenericDAO<T>` interface), `service` (`AuthService`, `BookService`, `BorrowingService`, `DashboardService`), `filter` (`AuthFilter`), and `servlet` controllers.
- **Resilient Database Connectivity (`DBConnection`)**: Connects to configured MySQL 8.0 first via `db.properties` or environment variables (`DB_URL`, `DB_USERNAME`, `DB_PASSWORD`), and activates local embedded H2 persistence if MySQL credentials are unavailable.

---

## 🏗️ System Architecture

![System Architecture](screenshots/Architecture_Diagram.png)

### Package Structure

```text
library-management-system/
├── sql/
│   ├── schema.sql                        # MySQL 8.0 DDL (users, admins, books, borrowings)
│   ├── seed.sql                          # Sample accounts, 10+ textbooks, and circulation data
│   └── library_management_complete.sql   # Combined single-file setup script
├── src/main/java/com/library/
│   ├── config/                           # DBConnection.java, DatabaseInitializer.java
│   ├── exception/                        # LibraryException, ValidationException, DuplicateRecordException, etc.
│   ├── model/                            # BaseEntity, LibraryMember, User, StudentMember, Admin, Book, Borrowing, LibraryStats
│   ├── dao/                              # GenericDAO<T>, UserDAO, BookDAO, BorrowingDAO, AdminDAO
│   ├── service/                          # AuthService, BookService, BorrowingService, DashboardService, OverdueMonitorTask
│   ├── filter/                           # AuthFilter (UTF-8, Role-based Admin/Student access control)
│   ├── listener/                         # AppLifecycleListener (ServletContextListener for scheduler thread)
│   ├── util/                             # PasswordUtil (BCrypt), DateUtil
│   └── servlet/                          # Home, Auth, Dashboard, Catalog, BookDetails, Borrow, Return, MyLoans
│       └── admin/                        # AdminDashboardServlet, AdminBookServlet, AdminBorrowingServlet, AdminUserServlet
├── src/main/resources/
│   └── db.properties.example             # Safe configuration template (db.properties is ignored via .gitignore)
├── src/main/webapp/
│   ├── assets/css/style.css              # Responsive modern academic design system
│   ├── assets/js/main.js                 # Live AJAX search, safe dataset modals, demo fill, validation
│   └── WEB-INF/views/                    # Secure JSP views (Public, Student & Admin)
└── src/test/java/com/library/            # JUnit 5 Unit & Integration Tests (16 test methods)
```

---

## 🛠️ Technologies & Dependencies

| Layer / Tool | Technology / Version | Purpose |
| :--- | :--- | :--- |
| **Language** | Java 17 LTS | OOP, Collections, Generics, Exception Handling, Concurrency |
| **Web / MVC** | Jakarta Servlet 6.0 & JSP 3.1 / JSTL 3.0.1 | HTTP GET/POST routing, dynamic views, session management |
| **App Server** | Apache Tomcat 10.1.60 | Jakarta EE 10 compatible servlet container |
| **Database** | MySQL Server 8.0 (`mysql-connector-j:8.3.0`) + H2 (`2.2.224`) | Normalized RDBMS with FK constraints & JDBC `PreparedStatement` |
| **Security** | `jBCrypt 0.4` | 12-round password salting & hashing + `AuthFilter` role guards |
| **JSON** | `Gson 2.10.1` | Live catalog AJAX search & REST-style JSON responses |
| **Testing** | JUnit Jupiter `5.10.2` & Mockito `5.11.0` | Automated unit and workflow integration suite |
| **Build** | Maven Wrapper (`mvnw.cmd`) | Reproducible compilation, testing, and WAR packaging |

---

## 🗄️ Database Configuration (MySQL 8.0 vs Tested H2 Mode)

> [!IMPORTANT]
> **Tested Environment Note:** Because local `mysql@localhost:3306` credentials were not configured in this environment, all runtime and automated JUnit/E2E checks verified the application using the built-in persistent **H2 (`MODE=MySQL`)** database engine automatically activated by `DBConnection.java`. The schema and seed SQL scripts for MySQL 8.0 are complete and ready to switch at any time using the steps below.

1. Execute the combined SQL setup script in **MySQL Workbench** or PowerShell:
   ```powershell
   & "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -u root -p < "sql\library_management_complete.sql"
   ```
2. Copy `src/main/resources/db.properties.example` to `src/main/resources/db.properties` and enter your MySQL credentials (never commit `db.properties` to GitHub):
   ```properties
   db.url=jdbc:mysql://localhost:3306/library_management?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&characterEncoding=UTF-8
   db.username=root
   db.password=YOUR_ACTUAL_MYSQL_PASSWORD
   ```
   *(Alternatively, provide environment variables `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD`.)*

---

## 🚀 How to Build, Test & Run on Windows

```powershell
# 1. Run all JUnit 5 tests and package WAR
.\mvnw.cmd clean test package

# 2. Deploy target\library-management.war into Apache Tomcat 10.1 webapps\
Copy-Item "target\library-management.war" "C:\path\to\apache-tomcat-10.1\webapps\"

# 3. Start Tomcat server and browse:
#    http://localhost:8080/library-management
```

### 🔑 Demo Login Accounts

| Role | Username | Password |
| :--- | :--- | :--- |
| **Administrator** | `admin` | `Admin@123` |
| **Student Member** | `john_doe` | `Student@123` |

---

## 📸 Actual Application Screenshots

| Home Portal | Book Catalog & Live Search |
| :---: | :---: |
| ![Home Page](screenshots/01_home_page.png) | ![Catalog Page](screenshots/02_catalog_page.png) |

| Student Dashboard (Due-Date Tracking) | Admin Control Center & Issue Queue |
| :---: | :---: |
| ![Student Dashboard](screenshots/06_student_dashboard.png) | ![Admin Dashboard](screenshots/08_admin_dashboard.png) |
