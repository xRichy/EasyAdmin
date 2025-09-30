package com.certimeter.easyadmin_microservice_bff.dto.notification;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class DTOCreateNotification {
    private Long ticketId;
    private Long userId;
    private Long ticketHistoryId;
}

