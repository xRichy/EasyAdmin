package com.certimeter.easyadmin_microservice_ticket.dto.ticket_history;

import com.certimeter.easyadmin_microservice_ticket.enumeration.TicketHistoryChange;
import com.certimeter.easyadmin_microservice_ticket.enumeration.TicketStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;


@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class DTOAddNoteTicketHistory {

    @NotNull(message = "L'ID dell'utente è obbligatorio.")
    private Long fkIdUser;

    @NotBlank(message = "Il codice del cambiamanto del ticket è obbligatorio.")
    private TicketHistoryChange changeCode;

    @NotNull(message = "La data di modifica è obbligatoria.")
    private LocalDateTime modifiedAt;

    private String note;

}
