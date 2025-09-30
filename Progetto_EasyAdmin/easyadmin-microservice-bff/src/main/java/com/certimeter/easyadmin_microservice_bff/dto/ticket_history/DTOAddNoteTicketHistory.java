package com.certimeter.easyadmin_microservice_bff.dto.ticket_history;

import com.certimeter.easyadmin_microservice_bff.enumeration.TicketHistoryChange;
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

    private Long fkIdUser;

    private TicketHistoryChange changeCode;

    @NotNull(message = "La data di modifica è obbligatoria.")
    private LocalDateTime modifiedAt;

    private String note;

}

