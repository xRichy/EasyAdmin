package com.certimeter.easyadmin_microservice_ticket.mapper;

import com.certimeter.easyadmin_microservice_ticket.dto.ticket_history.DTOCreateTicketHistory;
import com.certimeter.easyadmin_microservice_ticket.dto.ticket_history.DTOTicketHistory;
import com.certimeter.easyadmin_microservice_ticket.model.TicketHistory;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface TicketHistoryMapper {

    DTOTicketHistory ticketHistoryToDTOTicketHistory(TicketHistory ticketHistory);

    TicketHistory dtoTicketHistoryToTicketHistory(DTOTicketHistory dtoTicketHistory);

    DTOCreateTicketHistory ticketHistoryToDTOCreateTicketHistory(TicketHistory ticketHistory);

    TicketHistory dtoCreateTicketHistoryToTicketHistory(DTOCreateTicketHistory dtoCreateTicketHistory);

}
