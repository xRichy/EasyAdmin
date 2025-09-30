package com.certimeter.easyadmin_microservice_ticket.controller;


import com.certimeter.easyadmin_microservice_ticket.dto.notification.DTOCreateNotification;
import com.certimeter.easyadmin_microservice_ticket.dto.notification.NotificationResponseDTO;
import com.certimeter.easyadmin_microservice_ticket.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping("/unread/{userId}")
    public ResponseEntity<List<NotificationResponseDTO>> getUnreadNotifications(@PathVariable Long userId) {
        List<NotificationResponseDTO> notifications = notificationService.getUnreadByUserId(userId);
        return ResponseEntity.ok(notifications);
    }

    @PostMapping
    public ResponseEntity<NotificationResponseDTO> createNotification(@RequestBody DTOCreateNotification dto) {
        NotificationResponseDTO response = notificationService.createNotification(dto);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{notificationId}/read")
    public ResponseEntity<Void> markAsRead(@PathVariable Long notificationId) {
        notificationService.markAsRead(notificationId);
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/read-for-ticket/{ticketId}")
    public ResponseEntity<Void> markAllOfTicket(@PathVariable Long ticketId){
        notificationService.markAsReadAllNotificationOfTicket(ticketId);
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/read-all/{userId}")
    public ResponseEntity<Void> markAllAsRead(@PathVariable Long userId) {
        notificationService.markAllAsRead(userId);
        return ResponseEntity.ok().build();
    }

}