package com.certimeter.easyadmin_microservice_bff.dto.ticket_history;

import com.certimeter.easyadmin_microservice_bff.enumeration.TicketHistoryChange;
import com.certimeter.easyadmin_microservice_bff.enumeration.TicketStatus;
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
public class DTOCreateTicketHistory {

    @NotNull(message = "L'ID del ticket è obbligatorio.")
    private Long fkIdTicket;

    private Long fkIdUser;

    @NotBlank(message = "Lo stato precedente del ticket è obbligatorio.")
    private TicketStatus previousStatus;

    @NotBlank(message = "Il nuovo stato del ticket è obbligatorio.")
    private TicketStatus newStatus;

    @NotBlank(message = "Il codice del cambiamanto del ticket è obbligatorio.")
    private TicketHistoryChange changeCode;

    @NotNull(message = "La data di modifica è obbligatoria.")
    private LocalDateTime modifiedAt;

    private String note;

}
