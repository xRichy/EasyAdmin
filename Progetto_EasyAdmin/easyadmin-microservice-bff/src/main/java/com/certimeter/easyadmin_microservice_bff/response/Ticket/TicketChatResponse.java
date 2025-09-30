package com.certimeter.easyadmin_microservice_bff.response.Ticket;

import com.certimeter.easyadmin_microservice_bff.dto.ticket_history.DTOTicketHistoryMessage;
import com.certimeter.easyadmin_microservice_bff.response.PagedResponse;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class TicketChatResponse {

    PagedResponse<DTOTicketHistoryMessage> employee;
    PagedResponse<DTOTicketHistoryMessage> admin;

}
