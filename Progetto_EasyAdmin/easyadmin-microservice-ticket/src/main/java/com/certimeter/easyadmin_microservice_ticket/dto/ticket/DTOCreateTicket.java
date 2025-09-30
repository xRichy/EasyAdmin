package com.certimeter.easyadmin_microservice_ticket.dto.ticket;

import com.certimeter.easyadmin_microservice_ticket.enumeration.TicketStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class DTOCreateTicket {

    @NotBlank(message = "Il nome del ticket è obbligatorio.")
    private String name;

    @NotBlank(message = "La descrizione del ticket è obbligatoria.")
    private String description;

    @NotNull(message = "Lo stato del ticket è obbligatorio.")
    private TicketStatus status;

    @NotNull(message = "La data di apertura è obbligatoria.")
    private LocalDate openDate;

    private LocalDate closeDate;

    @NotNull(message = "L'ID dell'utente è obbligatorio.")
    private Long fkIdUser;

    @NotNull(message = "L'ID dell'asset è obbligatorio.")
    private Long fkIdAsset;
}
