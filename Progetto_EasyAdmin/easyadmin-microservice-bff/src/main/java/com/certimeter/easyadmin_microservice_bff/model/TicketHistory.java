package com.certimeter.easyadmin_microservice_bff.model;

import com.certimeter.easyadmin_microservice_bff.enumeration.TicketHistoryChange;
import com.certimeter.easyadmin_microservice_bff.enumeration.TicketStatus;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class TicketHistory {

    private Long id;
    private Long fkIdTicket;
    private Long fkIdUser;
    private TicketStatus previousStatus;
    private TicketStatus newStatus;
    private TicketHistoryChange changeCode;
    private LocalDateTime modifiedAt;
    private String note;

}
