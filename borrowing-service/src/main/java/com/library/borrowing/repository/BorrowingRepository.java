package com.library.borrowing.repository;

import com.library.borrowing.model.Borrowing;
import com.library.borrowing.model.BorrowingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface BorrowingRepository extends JpaRepository<Borrowing, Long> {
    List<Borrowing> findByUsername(String username);
    List<Borrowing> findByBookId(Long bookId);
    List<Borrowing> findByStatus(BorrowingStatus status);
    Optional<Borrowing> findByBookIdAndUsernameAndStatus(Long bookId, String username, BorrowingStatus status);
}
