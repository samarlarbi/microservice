CREATE TABLE IF NOT EXISTS notifications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(255) NOT NULL,
    book_id BIGINT NOT NULL,
    book_title VARCHAR(500) NOT NULL,
    borrow_date DATE,
    due_date DATE,
    notification_type VARCHAR(50) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    sent BOOLEAN DEFAULT FALSE
);
