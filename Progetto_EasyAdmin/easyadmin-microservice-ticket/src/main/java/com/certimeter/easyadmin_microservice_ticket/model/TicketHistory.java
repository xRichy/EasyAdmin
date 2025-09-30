package com.certimeter.easyadmin_microservice_ticket.model;

import com.certimeter.easyadmin_microservice_ticket.enumeration.TicketHistoryChange;
import com.certimeter.easyadmin_microservice_ticket.enumeration.TicketStatus;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Data
public class TicketHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "id_ticket", nullable = false)
    private Long fkIdTicket;

    @Column(name = "modificato_da", nullable = false)
    private Long fkIdUser;

    @Enumerated(EnumType.STRING)
    @Column(name = "stato_precedente", nullable = false, length = 20)
    private TicketStatus previousStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "stato_nuovo", nullable = false, length = 20)
    private TicketStatus newStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "codice_cambiamento", nullable = false)
    private TicketHistoryChange changeCode;

    @Column(name = "data_modifica", nullable = false)
    private LocalDateTime modifiedAt;

    @Column(name = "nota")
    private String note;

}
