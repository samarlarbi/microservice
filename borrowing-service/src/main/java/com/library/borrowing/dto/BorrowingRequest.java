package com.library.borrowing.dto;

public class BorrowingRequest {
    private Long bookId;
    private String username;

    public BorrowingRequest() {}

    public BorrowingRequest(Long bookId, String username) {
        this.bookId = bookId;
        this.username = username;
    }

    public Long getBookId() {
        return bookId;
    }

    public void setBookId(Long bookId) {
        this.bookId = bookId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }
}
