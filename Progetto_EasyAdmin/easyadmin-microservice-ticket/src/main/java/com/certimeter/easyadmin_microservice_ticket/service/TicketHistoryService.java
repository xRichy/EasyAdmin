package com.certimeter.easyadmin_microservice_ticket.service;

import com.certimeter.easyadmin_microservice_ticket.dto.ticket_history.*;
import com.certimeter.easyadmin_microservice_ticket.enumeration.ResponseEnum;
import com.certimeter.easyadmin_microservice_ticket.enumeration.TicketHistoryChange;
import com.certimeter.easyadmin_microservice_ticket.enumeration.TicketStatus;
import com.certimeter.easyadmin_microservice_ticket.exception.FailureException;
import com.certimeter.easyadmin_microservice_ticket.mapper.TicketHistoryMapper;
import com.certimeter.easyadmin_microservice_ticket.model.Ticket;
import com.certimeter.easyadmin_microservice_ticket.model.TicketHistory;
import com.certimeter.easyadmin_microservice_ticket.repository.TicketHistoryRepository;
import com.certimeter.easyadmin_microservice_ticket.repository.TicketRepository;
import com.certimeter.easyadmin_microservice_ticket.response.CountStatesMonthResponse;
import com.certimeter.easyadmin_microservice_ticket.specification.TicketHistorySpecification;
import com.certimeter.easyadmin_microservice_ticket.utility.TicketUtility;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TicketHistoryService {


    private final TicketHistoryRepository ticketHistoryRepository;
    private final TicketRepository ticketRepository;
    private final TicketHistoryMapper ticketHistoryMapper;
    private final NotificationService notificationService;

    private String[] possibleMonth = {"Gen", "Feb", "Mar", "Apr", "Mag", "Giu", "Lug", "Ago", "Set", "Ott", "Nov", "Dic"};

    public DTOTicketHistory getTicketHistoryById(Long id) {
        Optional<TicketHistory> optionalTicketHistory = ticketHistoryRepository.findById(id);
        if (optionalTicketHistory.isEmpty()) {
            throw new FailureException(ResponseEnum.RESOURCE_NOT_FOUND);
        }
        return ticketHistoryMapper.ticketHistoryToDTOTicketHistory(optionalTicketHistory.get());
    }

    public Page<DTOTicketHistory> listTicketHistory(int page, int pageSize) {
        PageRequest pageRequest = PageRequest.of(page, pageSize);
        Page<TicketHistory> history = ticketHistoryRepository.findAll(pageRequest);

        if (history.isEmpty()) {
            throw new FailureException(ResponseEnum.RESOURCE_NOT_FOUND);
        }
        return history.map(ticketHistoryMapper::ticketHistoryToDTOTicketHistory);
    }

    public Page<DTOTicketHistory> searchTicketHistory(int page, int pageSize, Long ticketId, Long userId, TicketStatus previousStatus,
                                                      TicketStatus newStatus, TicketHistoryChange changeCode,
                                                      LocalDateTime modifiedAt, String note) {
        Specification<TicketHistory> spec = TicketHistorySpecification.searchTicketHistory(ticketId, userId, previousStatus,
                newStatus, changeCode, modifiedAt, note);
        PageRequest pageRequest = PageRequest.of(page, pageSize);
        Page<TicketHistory> history = ticketHistoryRepository.findAll(spec, pageRequest);

        if (history.isEmpty()) {
            throw new FailureException(ResponseEnum.RESOURCE_NOT_FOUND);
        }
        return history.map(ticketHistoryMapper::ticketHistoryToDTOTicketHistory);
    }

    public DTOTicketHistory createTicketHistory(DTOCreateTicketHistory dtoCreateTicketHistory) {

        if (dtoCreateTicketHistory.getNewStatus() == null || !TicketUtility.isValidTicketStatus(dtoCreateTicketHistory.getNewStatus())) {
            throw new FailureException(ResponseEnum.INVALID_TICKET_STATUS);
        }
        if (dtoCreateTicketHistory.getPreviousStatus() == null || !TicketUtility.isValidTicketStatus(dtoCreateTicketHistory.getPreviousStatus())) {
            throw new FailureException(ResponseEnum.INVALID_TICKET_STATUS);
        }
        if(dtoCreateTicketHistory.getChangeCode() == null || !TicketUtility.isValidTicketChange(dtoCreateTicketHistory.getChangeCode())){
            throw new FailureException(ResponseEnum.INVALID_TICKET_CHANGE_CODE);
        }

        TicketHistory ticketHistory = ticketHistoryMapper.dtoCreateTicketHistoryToTicketHistory(dtoCreateTicketHistory);
        return ticketHistoryMapper.ticketHistoryToDTOTicketHistory(ticketHistoryRepository.save(ticketHistory));

    }

    public DTOTicketHistory addNote(Long idTicket, DTOAddNoteTicketHistory dtoAddNoteTicketHistory) {

        Ticket existingTicket = ticketRepository.findById(idTicket).orElseThrow(() -> new FailureException(ResponseEnum.RESOURCE_NOT_FOUND));


        if (dtoAddNoteTicketHistory.getNote() == null || dtoAddNoteTicketHistory.getNote().isEmpty()) {
            throw new FailureException(ResponseEnum.INVALID_TICKET_NOTE);
        }

        if (dtoAddNoteTicketHistory.getChangeCode() != TicketHistoryChange.AGGIUNTA_NOTA_ADMIN &&
                dtoAddNoteTicketHistory.getChangeCode() != TicketHistoryChange.AGGIUNTA_NOTA_DIPENDENTE) {
            throw new FailureException(ResponseEnum.INVALID_TICKET_CHANGE_CODE);
        }

        TicketHistory newTicketHistory = new TicketHistory();
        newTicketHistory.setFkIdTicket(idTicket);
        newTicketHistory.setFkIdUser(dtoAddNoteTicketHistory.getFkIdUser());
        newTicketHistory.setPreviousStatus(existingTicket.getStatus());
        newTicketHistory.setNewStatus(existingTicket.getStatus());
        newTicketHistory.setModifiedAt(LocalDateTime.now());
        newTicketHistory.setChangeCode(dtoAddNoteTicketHistory.getChangeCode());
        newTicketHistory.setNote(dtoAddNoteTicketHistory.getNote());

        return ticketHistoryMapper.ticketHistoryToDTOTicketHistory(ticketHistoryRepository.save(newTicketHistory));
    }

    public void deleteTicketHistoryById(Long id) {
        if (!ticketHistoryRepository.existsById(id)) {
            throw new FailureException(ResponseEnum.RESOURCE_NOT_FOUND);
        }

        notificationService.deleteNotificationByTicketHistoryId(id);
        ticketHistoryRepository.deleteById(id);
    }

    public CountStatesMonthResponse countStatesPerMonth(){

        List<TicketHistory> tickets = ticketHistoryRepository.findAll().stream().filter( th -> th.getChangeCode() == TicketHistoryChange.CAMBIO_STATO).toList();

        CountStatesMonthResponse response = new CountStatesMonthResponse();
        List<DTOCountStatesMonth> countStatesMonths = new ArrayList<>();
        for(int i = 0; i < 12; i++){

            List<DTOCountStates> listcountstates = new ArrayList<>();
            for (TicketStatus state : TicketStatus.values()){

                DTOCountStates countStates = new DTOCountStates();
                countStates.setStatus(state);
                int finalI = i;
                countStates.setCount(tickets
                        .stream()
                        .filter(th -> th.getModifiedAt().getMonthValue() == finalI)
                        .filter(th -> th.getNewStatus() == state)
                        .count());

                listcountstates.add(countStates);

            }
            DTOCountStatesMonth statesMonth = new DTOCountStatesMonth();
            statesMonth.setMonth(possibleMonth[i]);
            statesMonth.setStates(listcountstates);
            countStatesMonths.add(statesMonth);
        }
        response.setTickets(countStatesMonths);

        return response;
    }



}
