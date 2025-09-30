package com.certimeter.easyadmin_microservice_bff.model;

import com.certimeter.easyadmin_microservice_bff.enumeration.TicketStatus;
import lombok.Data;

import java.time.LocalDate;

@Data
public class Ticket {

    private Long id;
    private String name;
    private String description;
    private TicketStatus status;
    private LocalDate openDate;
    private LocalDate closeDate;
    private Long fkIdUser;
    private Long fkIdAsset;
}
