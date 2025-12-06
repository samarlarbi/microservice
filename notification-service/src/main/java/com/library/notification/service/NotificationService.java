package com.library.notification.service;

import com.library.notification.dto.NotificationDTO;
import com.library.notification.dto.NotificationMessage;
import com.library.notification.model.Notification;
import com.library.notification.repository.NotificationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
public class NotificationService {

    @Autowired
    private NotificationRepository notificationRepository;

    public Mono<NotificationDTO> processNotification(NotificationMessage message) {
        Notification notification = new Notification(
                message.getUsername(),
                message.getBookId(),
                message.getBookTitle(),
                message.getBorrowDate(),
                message.getDueDate(),
                message.getNotificationType()
        );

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
                    notification.getDueDate()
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
        dto.setBorrowDate(notification.getBorrowDate());
        dto.setDueDate(notification.getDueDate());
        dto.setNotificationType(notification.getNotificationType());
        dto.setCreatedAt(notification.getCreatedAt());
        dto.setSent(notification.getSent());
        dto.setMessage(generateNotificationMessage(dto));
        return dto;
    }
}
