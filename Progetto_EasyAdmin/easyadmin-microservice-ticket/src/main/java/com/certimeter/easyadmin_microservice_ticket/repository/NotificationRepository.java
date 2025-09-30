package com.certimeter.easyadmin_microservice_ticket.repository;

import com.certimeter.easyadmin_microservice_ticket.model.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    List<Notification> findByUserIdAndReadFalse(Long userId);

    List<Notification> findByTicketIdAndReadFalse(Long ticketId);

    Notification findByTicketHistoryId(Long ticketHistoryId);

}
