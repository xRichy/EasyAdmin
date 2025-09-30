package com.certimeter.easyadmin_microservice_ticket.model;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Data
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "id_ticket", nullable = false)
    private Long ticketId;

    @Column(name = "id_user_da_notificare", nullable = false)
    private Long userId;

    @Column(name = "id_ticket_history", nullable = false)
    private Long ticketHistoryId;

    @Column(name = "letto", nullable = false)
    private boolean read = false;

    private LocalDateTime timestampCreate = LocalDateTime.now();

    private LocalDateTime timestampRead;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_ticket", insertable = false, updatable = false)
    private Ticket ticket;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_ticket_history", insertable = false, updatable = false)
    private TicketHistory ticketHistory;

}
