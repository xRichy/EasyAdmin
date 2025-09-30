package com.certimeter.easyadmin_microservice_ticket.dto.ticket_history;

import com.certimeter.easyadmin_microservice_ticket.enumeration.TicketStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class DTOCountStates {

    private TicketStatus status;
    private Long count;

}
