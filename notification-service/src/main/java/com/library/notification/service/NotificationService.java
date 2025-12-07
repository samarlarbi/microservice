package com.library.notification.service;

import com.library.notification.dto.NotificationDTO;
import com.library.notification.dto.NotificationMessage;
import com.library.notification.model.Notification;
import com.library.notification.repository.NotificationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
public class NotificationService {

    @Autowired
    private NotificationRepository notificationRepository;

    private final DateTimeFormatter formatter = DateTimeFormatter.ISO_LOCAL_DATE;
    public Mono<NotificationDTO> processNotification(NotificationMessage message) {
        // Convert String dates to LocalDate
        LocalDate borrowDate = message.getBorrowDate() != null ? LocalDate.parse(message.getBorrowDate(), formatter) : null;
        LocalDate dueDate = message.getDueDate() != null ? LocalDate.parse(message.getDueDate(), formatter) : null;

        Notification notification = new Notification(
                message.getUsername(),
                message.getBookId(),
                message.getBookTitle(),
                borrowDate,   // <-- LocalDate maintenant
                dueDate,      // <-- LocalDate maintenant
                message.getNotificationType()
        );

        notification.setSent(false);

        return notificationRepository.save(notification)
                .flatMap(saved -> {
                    NotificationDTO dto = convertToDTO(saved);
                    System.out.println("Sending notification: " + generateNotificationMessage(dto));
                    saved.setSent(true);
                    return notificationRepository.save(saved)
                            .map(this::convertToDTO);
                });
    }

    public Flux<NotificationDTO> getNotificationsByUser(String username) {
        return notificationRepository.findByUsername(username)
                .map(this::convertToDTO);
    }

    public Flux<NotificationDTO> getAllNotifications() {
        return notificationRepository.findAll()
                .map(this::convertToDTO);
    }

    private String generateNotificationMessage(NotificationDTO notification) {
        if ("BORROW".equals(notification.getNotificationType())) {
            return String.format(
                    "Dear %s, you have successfully borrowed '%s'. Due date: %s",
                    notification.getUsername(),
                    notification.getBookTitle(),
                    notification.getDueDate() != null ? notification.getDueDate() : "N/A"
            );
        } else if ("RETURN".equals(notification.getNotificationType())) {
            return String.format(
                    "Dear %s, you have returned '%s'. Thank you!",
                    notification.getUsername(),
                    notification.getBookTitle()
            );
        }
        return "Notification: " + notification.getNotificationType();
    }

    private NotificationDTO convertToDTO(Notification notification) {
        NotificationDTO dto = new NotificationDTO();
        dto.setId(notification.getId());
        dto.setUsername(notification.getUsername());
        dto.setBookId(notification.getBookId());
        dto.setBookTitle(notification.getBookTitle());
        dto.setBorrowDate(notification.getBorrowDate() != null ? notification.getBorrowDate().toString() : null);
        dto.setDueDate(notification.getDueDate() != null ? notification.getDueDate().toString() : null);
        dto.setNotificationType(notification.getNotificationType());
        dto.setCreatedAt(notification.getCreatedAt() != null ? notification.getCreatedAt().toString() : null);
        dto.setSent(notification.getSent());
        dto.setMessage(generateNotificationMessage(dto));
        return dto;
    }
}
