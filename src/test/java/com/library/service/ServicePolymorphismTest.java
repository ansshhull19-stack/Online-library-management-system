package com.library.service;

import com.library.model.Admin;
import com.library.model.Book;
import com.library.model.LibraryMember;
import com.library.model.StudentMember;
import com.library.model.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class ServicePolymorphismTest {

    @Test
    @DisplayName("Inheritance and Polymorphism should resolve role-specific routes and loan limits")
    public void testPolymorphicMembers() {
        LibraryMember student = new StudentMember();
        student.setUsername("std_demo");
        student.setFullName("Demo Student");

        LibraryMember admin = new Admin(1, 1, "Library Science", "LIB-01", "SUPER_ADMIN", null);
        admin.setUsername("adm_demo");

        User regularAdmin = new User();
        regularAdmin.setRole("ADMIN");

        assertEquals("/dashboard", student.getDashboardRoute());
        assertEquals(5, student.getMaxAllowedLoans());
        assertEquals("/admin/dashboard", admin.getDashboardRoute());
        assertEquals(20, admin.getMaxAllowedLoans());
        assertEquals("/admin/dashboard", regularAdmin.getDashboardRoute());
        assertTrue(admin.getEntitySummary().contains("LIB-01"));
    }

    @Test
    @DisplayName("Book availability status indicator and percentage helpers should calculate accurately")
    public void testBookAvailabilityHelpers() {
        Book book = new Book();
        book.setTotalCopies(4);
        book.setAvailableCopies(4);
        assertEquals(100, book.getAvailabilityPercentage());
        assertTrue(book.getAvailabilityStatusLabel().contains("Available"));

        book.setAvailableCopies(1);
        assertEquals(25, book.getAvailabilityPercentage());
        assertEquals("Limited (1 left)", book.getAvailabilityStatusLabel());

        book.setAvailableCopies(0);
        assertEquals(0, book.getAvailabilityPercentage());
        assertEquals("Out of Stock", book.getAvailabilityStatusLabel());
    }
}
