package com.certimeter.easyadmin_microservice_ticket.mapper;

import com.certimeter.easyadmin_microservice_ticket.dto.notification.DTOCreateNotification;
import com.certimeter.easyadmin_microservice_ticket.dto.notification.NotificationResponseDTO;
import com.certimeter.easyadmin_microservice_ticket.model.Notification;
import com.certimeter.easyadmin_microservice_ticket.model.Ticket;
import com.certimeter.easyadmin_microservice_ticket.model.TicketHistory;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface NotificationMapper {

    Notification toEntity(DTOCreateNotification dto);

    @Mapping(target = "id", source = "notification.id")
    @Mapping(target = "ticketId", source = "notification.ticketId")
    @Mapping(target = "ticketHistoryId", source = "notification.ticketHistoryId")
    @Mapping(target = "userId", source = "notification.userId")
    @Mapping(target = "read", source = "notification.read")
    @Mapping(target = "ticketName", source = "ticket.name")
    @Mapping(target = "ticketDescription", source = "ticket.description")
    @Mapping(target = "changeCode", source = "ticketHistory.changeCode")
    @Mapping(target = "note", source = "ticketHistory.note")
    NotificationResponseDTO toDto(Notification notification, Ticket ticket, TicketHistory ticketHistory);
}
