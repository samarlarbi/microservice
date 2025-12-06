package com.library.notification.consumer;

import com.library.notification.dto.NotificationMessage;
import com.library.notification.service.NotificationService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class NotificationConsumer {

    @Autowired
    private NotificationService notificationService;

    @RabbitListener(queues = "notification.queue")
    public void consumeNotification(NotificationMessage message) {
        System.out.println("Received notification message: " + message.getNotificationType());
        notificationService.processNotification(message)
                .subscribe(
                        notification -> System.out.println("Notification processed: " + notification.getMessage()),
                        error -> System.err.println("Error processing notification: " + error.getMessage())
                );
    }
}
