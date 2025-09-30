package com.certimeter.easyadmin_microservice_bff.controller;

import com.certimeter.easyadmin_microservice_bff.context.RequestContext;
import com.certimeter.easyadmin_microservice_bff.dto.notification.NotificationResponseDTO;
import com.certimeter.easyadmin_microservice_bff.service.microservice.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;
    private final RequestContext requestContext;

    @GetMapping("/unread/{idUser}")
    public ResponseEntity<List<NotificationResponseDTO>> getAllUnreadNotifications(@PathVariable Long idUser) {
        System.out.println(requestContext.getId_user());
        List<NotificationResponseDTO> unreadNotifications = notificationService.getUnreadNotifications(idUser);
        return ResponseEntity.ok(unreadNotifications);

    }

    @PutMapping("/read/{idUser}")
    public ResponseEntity<Void> markAllAsRead(@PathVariable Long idUser) {

        notificationService.markAllAsRead(idUser);
        return ResponseEntity.ok().build();

    }

    @PatchMapping("/read-for-ticket/{ticketId}")
    public ResponseEntity<Void> markAllOfTicket(@PathVariable Long ticketId){
        notificationService.markAsReadAllNotificationOfTicket(ticketId);
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/{id}/read")
    public ResponseEntity<Void> markNotificationAsRead(@PathVariable Long id) {
        notificationService.markNotificationAsRead(id);
        return ResponseEntity.ok().build();
    }

}

