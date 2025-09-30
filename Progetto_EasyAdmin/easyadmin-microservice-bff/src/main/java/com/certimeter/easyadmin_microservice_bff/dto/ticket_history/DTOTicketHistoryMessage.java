package com.certimeter.easyadmin_microservice_bff.dto.ticket_history;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class DTOTicketHistoryMessage {

    private Long id;
    private Long idUser;
    private LocalDateTime modifiedAt;
    private String note;
    private String email;

}
