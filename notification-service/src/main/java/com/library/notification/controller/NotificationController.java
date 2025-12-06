package com.library.notification.controller;

import com.library.notification.dto.NotificationDTO;
import com.library.notification.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/notifications")
public class NotificationController {

    @Autowired
    private NotificationService notificationService;

    @GetMapping("/user/{username}")
    public Flux<NotificationDTO> getNotificationsByUser(@PathVariable String username) {
        return notificationService.getNotificationsByUser(username);
    }

    @GetMapping("/all")
    public Flux<NotificationDTO> getAllNotifications() {
        return notificationService.getAllNotifications();
    }
}
