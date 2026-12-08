package com.library.model;

import java.sql.Timestamp;

public class Book extends BaseEntity {
    private static final long serialVersionUID = 1L;

    private int bookId;
    private String isbn;
    private String title;
    private String author;
    private String category;
    private String publisher;
    private Integer publicationYear;
    private int totalCopies;
    private int availableCopies;
    private String locationShelf;
    private String coverImageUrl;
    private String description;

    public Book() {
    }

    public Book(int bookId, String isbn, String title, String author, String category,
                String publisher, Integer publicationYear, int totalCopies, int availableCopies,
                String locationShelf, String coverImageUrl, String description, Timestamp createdAt) {
        this.bookId = bookId;
        this.isbn = isbn;
        this.title = title;
        this.author = author;
        this.category = category;
        this.publisher = publisher;
        this.publicationYear = publicationYear;
        this.totalCopies = totalCopies;
        this.availableCopies = availableCopies;
        this.locationShelf = locationShelf;
        this.coverImageUrl = coverImageUrl;
        this.description = description;
        this.createdAt = createdAt;
    }

    public int getBookId() {
        return bookId;
    }

    public void setBookId(int bookId) {
        this.bookId = bookId;
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getPublisher() {
        return publisher;
    }

    public void setPublisher(String publisher) {
        this.publisher = publisher;
    }

    public Integer getPublicationYear() {
        return publicationYear;
    }

    public void setPublicationYear(Integer publicationYear) {
        this.publicationYear = publicationYear;
    }

    public int getTotalCopies() {
        return totalCopies;
    }

    public void setTotalCopies(int totalCopies) {
        this.totalCopies = totalCopies;
    }

    public int getAvailableCopies() {
        return availableCopies;
    }

    public void setAvailableCopies(int availableCopies) {
        this.availableCopies = availableCopies;
    }

    public String getLocationShelf() {
        return locationShelf;
    }

    public void setLocationShelf(String locationShelf) {
        this.locationShelf = locationShelf;
    }

    public String getCoverImageUrl() {
        return coverImageUrl;
    }

    public void setCoverImageUrl(String coverImageUrl) {
        this.coverImageUrl = coverImageUrl;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public boolean isAvailable() {
        return this.availableCopies > 0;
    }

    /**
     * Innovation: Availability indicator status label for catalog and detail UI.
     */
    public String getAvailabilityStatusLabel() {
        if (availableCopies <= 0) {
            return "Out of Stock";
        }
        if (availableCopies == 1) {
            return "Limited (1 left)";
        }
        return "Available (" + availableCopies + " of " + totalCopies + ")";
    }

    public int getAvailabilityPercentage() {
        if (totalCopies <= 0) return 0;
        return Math.min(100, Math.max(0, (int) Math.round((availableCopies * 100.0) / totalCopies)));
    }

    @Override
    public String getEntitySummary() {
        return title + " by " + author + " [" + isbn + "]";
    }
}
