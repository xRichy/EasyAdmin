package com.certimeter.easyadmin_microservice_ticket.utility;


import com.certimeter.easyadmin_microservice_ticket.dto.ticket.DTOTicket;
import com.certimeter.easyadmin_microservice_ticket.enumeration.TicketHistoryChange;
import com.certimeter.easyadmin_microservice_ticket.enumeration.TicketStatus;
import com.certimeter.easyadmin_microservice_ticket.model.Ticket;

public class TicketUtility {

    public static void updateTicketFields(Ticket ticket, DTOTicket dtoTicket) {

        if (dtoTicket.getName() != null) {
            ticket.setName(dtoTicket.getName());
        }

        if (dtoTicket.getDescription() != null) {
            ticket.setDescription(dtoTicket.getDescription());
        }

        if (dtoTicket.getStatus() != null) {
            ticket.setStatus(dtoTicket.getStatus());
        }

        if (dtoTicket.getOpenDate() != null) {
            ticket.setOpenDate(dtoTicket.getOpenDate());
        }

        if(dtoTicket.getStatus().equals(TicketStatus.RISOLTO) ||dtoTicket.getStatus().equals(TicketStatus.RIFIUTATO)){
            ticket.setCloseDate(dtoTicket.getCloseDate());
        }



        if (dtoTicket.getFkIdUser() != null) {
            ticket.setFkIdUser(dtoTicket.getFkIdUser());
        }

        if (dtoTicket.getFkIdAsset() != null) {
            ticket.setFkIdAsset(dtoTicket.getFkIdAsset());
        }
    }

    public static boolean isValidTicketStatus(TicketStatus status) {

        for (TicketStatus validStatus : TicketStatus.values()) {
            if (validStatus == status) {
                return true;
            }
        }
        return false;

    }

    public static boolean isValidTicketChange(TicketHistoryChange change) {

        for (TicketHistoryChange validChange : TicketHistoryChange.values()) {
            if (validChange == change) {
                return true;
            }
        }
        return false;

    }
}