package com.certimeter.easyadmin_microservice_ticket.dto.notification;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class NotificationResponseDTO {
    private Long id;
    private Long ticketId;
    private Long userId;
    private Long ticketHistoryId;
    private LocalDateTime timestampCreate;

    private boolean read;
    private String ticketName;
    private String ticketDescription;
    private String changeCode;
    private String note;
}
