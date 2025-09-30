package com.certimeter.easyadmin_microservice_ticket.dto.ticket;

import com.certimeter.easyadmin_microservice_ticket.enumeration.TicketStatus;
import lombok.*;

import java.time.LocalDate;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class DTOTicket {

    private Long id;
    private String name;
    private String description;
    private TicketStatus status;
    private LocalDate openDate;
    private LocalDate closeDate;
    private Long fkIdUser;
    private Long fkIdAsset;

}
