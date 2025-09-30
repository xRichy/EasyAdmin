package com.certimeter.easyadmin_microservice_ticket.dto.notification;

import lombok.Data;

@Data
public class DTOCreateNotification {
    private Long ticketId;
    private Long userId;
    private Long ticketHistoryId;
}
