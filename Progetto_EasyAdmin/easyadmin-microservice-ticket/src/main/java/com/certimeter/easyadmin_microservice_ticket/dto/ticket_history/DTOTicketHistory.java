package com.certimeter.easyadmin_microservice_ticket.dto.ticket_history;

import com.certimeter.easyadmin_microservice_ticket.enumeration.TicketHistoryChange;
import com.certimeter.easyadmin_microservice_ticket.enumeration.TicketStatus;
import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class DTOTicketHistory {

    private Long id;
    private Long fkIdTicket;
    private Long fkIdUser;
    private TicketStatus previousStatus;
    private TicketStatus newStatus;
    private TicketHistoryChange changeCode;
    private LocalDateTime modifiedAt;
    private String note;

}
