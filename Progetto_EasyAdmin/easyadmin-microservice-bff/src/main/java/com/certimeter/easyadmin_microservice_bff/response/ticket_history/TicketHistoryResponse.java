package com.certimeter.easyadmin_microservice_bff.response.ticket_history;

import com.certimeter.easyadmin_microservice_bff.dto.ticket_history.DTOTicketHistory;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class TicketHistoryResponse {
    private DTOTicketHistory ticketHistory;
    private String email;
}
