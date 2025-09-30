package com.certimeter.easyadmin_microservice_ticket.service;

import com.certimeter.easyadmin_microservice_ticket.dto.ticket.DTOChangeStatus;
import com.certimeter.easyadmin_microservice_ticket.dto.ticket.DTOCreateTicket;
import com.certimeter.easyadmin_microservice_ticket.dto.ticket.DTOTicket;
import com.certimeter.easyadmin_microservice_ticket.dto.ticket_history.DTOCreateTicketHistory;
import com.certimeter.easyadmin_microservice_ticket.enumeration.ResponseEnum;
import com.certimeter.easyadmin_microservice_ticket.enumeration.TicketHistoryChange;
import com.certimeter.easyadmin_microservice_ticket.enumeration.TicketStatus;
import com.certimeter.easyadmin_microservice_ticket.exception.FailureException;
import com.certimeter.easyadmin_microservice_ticket.mapper.TicketMapper;
import com.certimeter.easyadmin_microservice_ticket.model.Ticket;
import com.certimeter.easyadmin_microservice_ticket.repository.TicketRepository;
import com.certimeter.easyadmin_microservice_ticket.specification.TicketSpecification;
import com.certimeter.easyadmin_microservice_ticket.utility.TicketUtility;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class TicketService {

    private final TicketRepository ticketRepository;

    private final TicketMapper ticketMapper;

    private final TicketHistoryService ticketHistoryService;

    private static final Map<TicketStatus, Set<TicketStatus>> STATE_TRANSITIONS = Map.of(
            TicketStatus.APERTO, Set.of(TicketStatus.IN_LAVORAZIONE, TicketStatus.RIFIUTATO),
            TicketStatus.IN_LAVORAZIONE, Set.of(TicketStatus.RISOLTO),
            TicketStatus.RIFIUTATO, Set.of(TicketStatus.RIFIUTATO),
            TicketStatus.RISOLTO, Set.of(TicketStatus.RISOLTO)
    );


    public DTOTicket getTicketById(Long idTicket) {

        Optional<Ticket> optionalTicket = ticketRepository.findById(idTicket);
        if (optionalTicket.isEmpty()) {
            throw new FailureException(ResponseEnum.RESOURCE_NOT_FOUND);
        }
        return ticketMapper.ticketToDTOTicket(optionalTicket.get());

    }

    public Page<DTOTicket> getListTickets(int page, int pageSize) {

        PageRequest pageRequest = PageRequest.of(page, pageSize);
        Page<Ticket> tickets = ticketRepository.findAll(pageRequest);
        if (tickets.isEmpty()) {
            throw new FailureException(ResponseEnum.RESOURCE_NOT_FOUND);
        }
        return tickets.map(ticketMapper::ticketToDTOTicket);

    }

    public Long countActiveTickets() {

        return ticketRepository.countByStatusIn(
                List.of(TicketStatus.APERTO, TicketStatus.IN_LAVORAZIONE)
        );

    }


    public Page<DTOTicket> searchTickets(int page, int pageSize, String name, String description, TicketStatus status,
                                         LocalDate openDate, LocalDate closeDate, Long fkIdUser, Long fkIdAsset) {

        Specification<Ticket> spec = TicketSpecification.searchTickets(name, description, status, openDate, closeDate,
                fkIdUser, fkIdAsset);

        PageRequest pageRequest = PageRequest.of(page, pageSize);
        Page<Ticket> tickets = ticketRepository.findAll(spec, pageRequest);
        if (tickets.isEmpty()) {
            throw new FailureException(ResponseEnum.RESOURCE_NOT_FOUND);
        }
        return tickets.map(ticketMapper::ticketToDTOTicket);

    }

    public DTOTicket createTicket(DTOCreateTicket dtoCreateTicket, Long modifiedByUserId) {

        if (dtoCreateTicket.getStatus() == null || !TicketUtility.isValidTicketStatus(dtoCreateTicket.getStatus())) {
            throw new FailureException(ResponseEnum.INVALID_TICKET_STATUS);
        }

        Ticket ticket = ticketRepository.save(ticketMapper.dtoCreateTicketToTicket(dtoCreateTicket));
        DTOTicket dtoTicket = ticketMapper.ticketToDTOTicket(ticket);

        ticketHistoryService.createTicketHistory(new DTOCreateTicketHistory(
                ticket.getId(),
                modifiedByUserId,
                ticket.getStatus(),
                ticket.getStatus(),
                TicketHistoryChange.CAMBIO_STATO,
                LocalDateTime.now()
                , null
        ));

        return dtoTicket;
    }

    public DTOTicket updateTicketById(Long idTicket, DTOTicket dtoTicket, Long modifiedByUserId) {
        Ticket ticket = ticketRepository.findById(idTicket)
                .orElseThrow(() -> new FailureException(ResponseEnum.RESOURCE_NOT_FOUND));

        TicketStatus previousStatus = ticket.getStatus();
        TicketUtility.updateTicketFields(ticket, dtoTicket);
        Ticket updatedTicket = ticketRepository.save(ticket);
        DTOTicket updatedDtoTicket = ticketMapper.ticketToDTOTicket(updatedTicket);

        ticketHistoryService.createTicketHistory(new DTOCreateTicketHistory(
                idTicket,
                modifiedByUserId,
                previousStatus,
                updatedTicket.getStatus(),
                TicketHistoryChange.CAMBIO_STATO,
                LocalDateTime.now()
                , null
        ));

        return updatedDtoTicket;
    }

    public DTOTicket changeStateTicketById(Long idTicket, DTOChangeStatus newStatus) {
        Ticket ticket = ticketRepository.findById(idTicket)
                .orElseThrow(() -> new FailureException(ResponseEnum.RESOURCE_NOT_FOUND));

        TicketStatus currentStatus = ticket.getStatus();
        Set<TicketStatus> allowedTransitions = STATE_TRANSITIONS.getOrDefault(currentStatus, Set.of());

        if (!allowedTransitions.contains(newStatus.getStatus())) {
            throw new FailureException(ResponseEnum.UNEXPECTED_CHANGE_STATE);
        }

        return updateTicketById(idTicket, new DTOTicket(
                null, null, null,
                newStatus.getStatus(), null, LocalDate.now(), null, null
        ), newStatus.getModifiedByUserId());
    }

    public void deleteTicketById(Long idTicket) {
        if (!ticketRepository.existsById(idTicket)) {
            throw new FailureException(ResponseEnum.RESOURCE_NOT_FOUND);
        }
        ticketRepository.deleteById(idTicket);
    }

}
