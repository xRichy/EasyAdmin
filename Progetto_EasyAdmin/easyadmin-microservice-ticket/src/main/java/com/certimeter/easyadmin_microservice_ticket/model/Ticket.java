package com.certimeter.easyadmin_microservice_ticket.model;

import com.certimeter.easyadmin_microservice_ticket.enumeration.TicketStatus;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Entity
@Data
public class Ticket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nome", nullable = false, length = 100)
    private String name;

    @Column(name = "descrizione", nullable = false, length = 500)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "stato", nullable = false, length = 20)
    private TicketStatus status;

    @Column(name = "data_apertura", nullable = false)
    private LocalDate openDate;

    @Column(name = "data_chiusura")
    private LocalDate closeDate;

    @Column(name = "id_user", nullable = false)
    private Long fkIdUser;

    @Column(name = "id_asset", nullable = false)
    private Long fkIdAsset;
}
