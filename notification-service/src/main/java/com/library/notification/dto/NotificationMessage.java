package com.library.notification.dto;


import java.io.Serializable;

public class NotificationMessage implements Serializable {
    private String username;
    private Long bookId;
    private String bookTitle;
    private String borrowDate;  // LocalDate -> String
    private String dueDate;     // LocalDate -> String
    private String notificationType;

    public NotificationMessage() {}

    public NotificationMessage(String username, Long bookId, String bookTitle,
                               String borrowDate, String dueDate, String notificationType) {
        this.username = username;
        this.bookId = bookId;
        this.bookTitle = bookTitle;
        this.borrowDate = borrowDate;
        this.dueDate = dueDate;
        this.notificationType = notificationType;
    }

    // Getters et setters
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public Long getBookId() { return bookId; }
    public void setBookId(Long bookId) { this.bookId = bookId; }

    public String getBookTitle() { return bookTitle; }
    public void setBookTitle(String bookTitle) { this.bookTitle = bookTitle; }

    public String getBorrowDate() { return borrowDate; }
    public void setBorrowDate(String borrowDate) { this.borrowDate = borrowDate; }

    public String getDueDate() { return dueDate; }
    public void setDueDate(String dueDate) { this.dueDate = dueDate; }

    public String getNotificationType() { return notificationType; }
    public void setNotificationType(String notificationType) { this.notificationType = notificationType; }
}
