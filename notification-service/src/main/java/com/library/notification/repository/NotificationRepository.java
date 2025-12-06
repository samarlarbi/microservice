package com.library.notification.repository;

import com.library.notification.model.Notification;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import reactor.core.publisher.Flux;

public interface NotificationRepository extends R2dbcRepository<Notification, Long> {
    Flux<Notification> findByUsername(String username);
    Flux<Notification> findBySent(Boolean sent);
}
