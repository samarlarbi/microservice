package com.library.borrowing.service;

import com.library.borrowing.client.CatalogClient;
import com.library.borrowing.config.RabbitMQConfig;
import com.library.borrowing.dto.BookDTO;
import com.library.borrowing.dto.BorrowingDTO;
import com.library.borrowing.dto.BorrowingRequest;
import com.library.borrowing.dto.NotificationMessage;
import com.library.borrowing.model.Borrowing;
import com.library.borrowing.model.BorrowingStatus;
import com.library.borrowing.repository.BorrowingRepository;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class BorrowingService {

    @Autowired
    private BorrowingRepository borrowingRepository;

    @Autowired
    private CatalogClient catalogClient;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Transactional
    public BorrowingDTO borrowBook(BorrowingRequest request) {
        Boolean isAvailable = catalogClient.isBookAvailable(request.getBookId());
        if (isAvailable == null || !isAvailable) {
            throw new RuntimeException("Book is not available");
        }

        if (borrowingRepository.findByBookIdAndUsernameAndStatus(
                request.getBookId(), request.getUsername(), BorrowingStatus.ACTIVE).isPresent()) {
            throw new RuntimeException("User already has an active borrowing for this book");
        }

        BookDTO book = catalogClient.getBookById(request.getBookId());
        if (book == null) {
            throw new RuntimeException("Book not found");
        }

        Borrowing borrowing = new Borrowing(request.getBookId(), request.getUsername());
        borrowing = borrowingRepository.save(borrowing);

        catalogClient.decrementAvailableCopies(request.getBookId());

        // Convert LocalDate to String pour RabbitMQ
        NotificationMessage notification = new NotificationMessage(
                request.getUsername(),
                request.getBookId(),
                book.getTitle(),
                borrowing.getBorrowDate() != null ? borrowing.getBorrowDate().toString() : null,
                borrowing.getDueDate() != null ? borrowing.getDueDate().toString() : null,
                "BORROW"
        );
        rabbitTemplate.setMessageConverter(new Jackson2JsonMessageConverter());

        rabbitTemplate.convertAndSend(RabbitMQConfig.NOTIFICATION_QUEUE, notification);

        return convertToDTO(borrowing);
    }

    @Transactional
    public BorrowingDTO returnBook(Long borrowingId) {
        Borrowing borrowing = borrowingRepository.findById(borrowingId)
                .orElseThrow(() -> new RuntimeException("Borrowing not found"));

        if (borrowing.getStatus() != BorrowingStatus.ACTIVE) {
            throw new RuntimeException("Borrowing is not active");
        }

        borrowing.setReturnDate(LocalDate.now());
        borrowing.setStatus(BorrowingStatus.RETURNED);
        borrowing = borrowingRepository.save(borrowing);

        catalogClient.incrementAvailableCopies(borrowing.getBookId());

        BookDTO book = catalogClient.getBookById(borrowing.getBookId());

        // Convert LocalDate to String pour RabbitMQ
        NotificationMessage notification = new NotificationMessage(
                borrowing.getUsername(),
                borrowing.getBookId(),
                book != null ? book.getTitle() : "Unknown",
                borrowing.getBorrowDate() != null ? borrowing.getBorrowDate().toString() : null,
                borrowing.getDueDate() != null ? borrowing.getDueDate().toString() : null,
                "RETURN"
        );

        rabbitTemplate.setMessageConverter(new Jackson2JsonMessageConverter());

        rabbitTemplate.convertAndSend(RabbitMQConfig.NOTIFICATION_QUEUE, notification);

        return convertToDTO(borrowing);
    }

    public List<BorrowingDTO> getBorrowingsByUser(String username) {
        return borrowingRepository.findByUsername(username).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<BorrowingDTO> getAllBorrowings() {
        return borrowingRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public BorrowingDTO getBorrowingById(Long id) {
        Borrowing borrowing = borrowingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Borrowing not found"));
        return convertToDTO(borrowing);
    }

    private BorrowingDTO convertToDTO(Borrowing borrowing) {
        BorrowingDTO dto = new BorrowingDTO();
        dto.setId(borrowing.getId());
        dto.setBookId(borrowing.getBookId());
        dto.setUsername(borrowing.getUsername());
        dto.setBorrowDate(borrowing.getBorrowDate());
        dto.setReturnDate(borrowing.getReturnDate());
        dto.setDueDate(borrowing.getDueDate());
        dto.setStatus(borrowing.getStatus().name());
        return dto;
    }
}
