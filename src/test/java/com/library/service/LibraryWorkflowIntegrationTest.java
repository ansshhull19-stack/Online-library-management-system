package com.library.service;

import com.library.config.DBConnection;
import com.library.dao.BookDAO;
import com.library.dao.BorrowingDAO;
import com.library.exception.DuplicateRecordException;
import com.library.exception.ValidationException;
import com.library.model.Book;
import com.library.model.Borrowing;
import com.library.model.LibraryStats;
import com.library.model.User;
import org.junit.jupiter.api.*;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class LibraryWorkflowIntegrationTest {

    private static AuthService authService;
    private static BookService bookService;
    private static BorrowingService borrowingService;
    private static DashboardService dashboardService;

    private static User registeredStudent;
    private static Book createdBook;
    private static int pendingBorrowId;

    @BeforeAll
    static void setupIsolatedTestDatabase() {
        DBConnection.configure(
                "jdbc:h2:mem:review2_integration;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1",
                "sa", "");
        authService = new AuthServiceImpl();
        bookService = new BookServiceImpl();
        borrowingService = new BorrowingServiceImpl();
        dashboardService = new DashboardService();
    }

    @AfterAll
    static void restoreDefaultDatabaseConfig() {
        DBConnection.resetConfiguration();
    }

    @Test
    @Order(1)
    @DisplayName("1. Student registration, validation, duplicate rejection, and authentication")
    void testRegistrationAndAuthentication() throws Exception {
        // Reject mismatched passwords
        assertThrows(ValidationException.class, () ->
                authService.registerStudent("Bad Pass", "badpass", "bad@uni.edu", "123", "Pass@123", "Mismatch@123"));

        // Register valid student
        registeredStudent = authService.registerStudent(
                "Review Two Tester", "rev2_tester", "rev2@university.edu", "+91-9000000001", "TestPass@123", "TestPass@123");
        assertNotNull(registeredStudent);
        assertTrue(registeredStudent.getUserId() > 0);
        assertEquals("STUDENT", registeredStudent.getRole());

        // Reject duplicate username
        assertThrows(DuplicateRecordException.class, () ->
                authService.registerStudent("Dup User", "rev2_tester", "other@uni.edu", "", "TestPass@123", "TestPass@123"));

        // Verify login
        User authed = authService.authenticate("rev2_tester", "TestPass@123");
        assertNotNull(authed);
        assertEquals("/dashboard", authed.getDashboardRoute());

        // Verify admin authentication
        User admin = authService.authenticate("admin", "Admin@123");
        assertNotNull(admin);
        assertTrue(admin.isAdmin());
        assertEquals("/admin/dashboard", admin.getDashboardRoute());

        // Reject wrong password
        assertNull(authService.authenticate("admin", "WrongPassword!"));
    }

    @Test
    @Order(2)
    @DisplayName("2. Book CRUD, duplicate ISBN rejection, and advanced search/sorting")
    void testBookCrudAndSearch() throws Exception {
        Book newBook = new Book();
        newBook.setIsbn("978-9999999901");
        newBook.setTitle("Distributed Systems with Java 17");
        newBook.setAuthor("A. Programmer");
        newBook.setCategory("Computer Science");
        newBook.setPublisher("Tech Press");
        newBook.setPublicationYear(2025);
        newBook.setTotalCopies(3);
        newBook.setLocationShelf("CS-Z9-01");
        newBook.setDescription("End-to-end test textbook");

        createdBook = bookService.createBook(newBook);
        assertTrue(createdBook.getBookId() > 0);
        assertEquals(3, createdBook.getAvailableCopies());

        // Reject duplicate ISBN
        Book dup = new Book();
        dup.setIsbn("978-9999999901");
        dup.setTitle("Duplicate Book");
        dup.setAuthor("Author");
        dup.setCategory("Computer Science");
        assertThrows(DuplicateRecordException.class, () -> bookService.createBook(dup));

        // Update book
        createdBook.setPublisher("Updated Academic Press");
        createdBook.setTotalCopies(4);
        createdBook.setAvailableCopies(4);
        bookService.updateBook(createdBook);
        Book fetched = bookService.getBookById(createdBook.getBookId());
        assertEquals("Updated Academic Press", fetched.getPublisher());
        assertEquals(4, fetched.getTotalCopies());

        // Search
        List<Book> found = bookService.searchBooks("Distributed Systems", "Computer Science", true, "newest", 1, 10);
        assertFalse(found.isEmpty());
        assertEquals("978-9999999901", found.get(0).getIsbn());
    }

    @Test
    @Order(3)
    @DisplayName("3. Student Issue Request, duplicate request prevention, Admin Approval & Return")
    void testIssueRequestApproveAndReturnLifecycle() {
        // Submit issue request
        BorrowingDAO.BorrowOperationStatus reqStatus =
                borrowingService.submitIssueRequest(registeredStudent.getUserId(), createdBook.getBookId(), "For project review");
        assertTrue(reqStatus.isSuccess());
        pendingBorrowId = reqStatus.getBorrowId();
        assertTrue(pendingBorrowId > 0);

        // Stock must NOT decrement while still PENDING
        assertEquals(4, bookService.getBookById(createdBook.getBookId()).getAvailableCopies());

        // Prevent duplicate issue request for same book
        BorrowingDAO.BorrowOperationStatus dupStatus =
                borrowingService.submitIssueRequest(registeredStudent.getUserId(), createdBook.getBookId(), "Duplicate");
        assertFalse(dupStatus.isSuccess());
        assertEquals(BorrowingDAO.BorrowResult.ALREADY_BORROWED, dupStatus.getResult());

        // Admin approves request -> stock decrements to 3
        BorrowingDAO.BorrowOperationStatus approveStatus = borrowingService.approveRequest(pendingBorrowId, "Approved at desk");
        assertTrue(approveStatus.isSuccess());
        assertEquals(3, bookService.getBookById(createdBook.getBookId()).getAvailableCopies());

        // Verify book cannot be deleted while actively issued
        assertFalse(bookService.deleteBook(createdBook.getBookId()));

        // Student or admin returns book -> stock restores to 4
        boolean returned = borrowingService.returnBook(pendingBorrowId, registeredStudent.getUserId(), false);
        assertTrue(returned);
        assertEquals(4, bookService.getBookById(createdBook.getBookId()).getAvailableCopies());

        // Returning same loan twice fails cleanly
        assertFalse(borrowingService.returnBook(pendingBorrowId, registeredStudent.getUserId(), false));

        // Now book can be deleted cleanly by Admin
        assertTrue(bookService.deleteBook(createdBook.getBookId()));
        assertNull(bookService.getBookById(createdBook.getBookId()));
    }

    @Test
    @Order(4)
    @DisplayName("4. Admin Reject Issue Request workflow and Dashboard Analytics")
    void testRejectRequestAndDashboardStats() {
        BorrowingDAO.BorrowOperationStatus req = borrowingService.submitIssueRequest(registeredStudent.getUserId(), 4, "Need algorithms book");
        assertTrue(req.isSuccess());

        int beforeCopies = bookService.getBookById(4).getAvailableCopies();
        boolean rejected = borrowingService.rejectRequest(req.getBorrowId(), "Reserved for faculty");
        assertTrue(rejected);
        assertEquals(beforeCopies, bookService.getBookById(4).getAvailableCopies());

        List<Borrowing> studentHistory = borrowingService.getUserBorrowings(registeredStudent.getUserId());
        assertTrue(studentHistory.stream().anyMatch(b -> b.getBorrowId() == req.getBorrowId() && b.isRejected()));

        LibraryStats stats = dashboardService.getLibraryStatistics();
        assertTrue(stats.getTotalTitles() >= 10);
        assertFalse(stats.getCategoryDistribution().isEmpty());
    }
}
