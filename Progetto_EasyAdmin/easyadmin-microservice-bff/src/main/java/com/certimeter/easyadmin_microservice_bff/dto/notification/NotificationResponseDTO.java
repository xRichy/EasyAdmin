package com.certimeter.easyadmin_microservice_bff.dto.notification;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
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

