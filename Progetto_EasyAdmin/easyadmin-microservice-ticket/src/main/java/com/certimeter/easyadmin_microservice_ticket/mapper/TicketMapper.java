package com.certimeter.easyadmin_microservice_ticket.mapper;

import com.certimeter.easyadmin_microservice_ticket.dto.ticket.DTOCreateTicket;
import com.certimeter.easyadmin_microservice_ticket.dto.ticket.DTOTicket;
import com.certimeter.easyadmin_microservice_ticket.model.Ticket;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface TicketMapper {

    DTOTicket ticketToDTOTicket(Ticket ticket);

    Ticket dtoTicketToTicket(DTOTicket dtoTicket);

    DTOCreateTicket ticketToDTOCreateTicket(Ticket ticket);

    Ticket dtoCreateTicketToTicket(DTOCreateTicket dtoCreateTicket);

}
