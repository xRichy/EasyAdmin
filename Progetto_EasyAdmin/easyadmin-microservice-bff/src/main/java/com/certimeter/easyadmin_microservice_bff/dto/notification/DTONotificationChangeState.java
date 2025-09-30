package com.certimeter.easyadmin_microservice_bff.dto.notification;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DTONotificationChangeState {
    private String title;
    private String message;
    private Long idTicket;
    private LocalDateTime timestamp;
}
