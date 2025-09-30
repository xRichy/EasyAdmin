package com.certimeter.easyadmin_microservice_bff.controller;


import com.certimeter.easyadmin_microservice_bff.dto.ticket_history.DTOAddNoteTicketHistory;
import com.certimeter.easyadmin_microservice_bff.dto.ticket_history.DTOCreateTicketHistory;
import com.certimeter.easyadmin_microservice_bff.dto.ticket_history.DTOTicketHistory;
import com.certimeter.easyadmin_microservice_bff.dto.ticket_history.DTOTicketHistoryMessage;
import com.certimeter.easyadmin_microservice_bff.enumeration.TicketHistoryChange;
import com.certimeter.easyadmin_microservice_bff.enumeration.TicketStatus;
import com.certimeter.easyadmin_microservice_bff.response.PagedResponse;
import com.certimeter.easyadmin_microservice_bff.response.Ticket.CountStatesMonthResponse;
import com.certimeter.easyadmin_microservice_bff.response.Ticket.TicketChatResponse;
import com.certimeter.easyadmin_microservice_bff.response.ticket_history.TicketHistoryResponse;
import com.certimeter.easyadmin_microservice_bff.service.microservice.TicketHistoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;

@RestController
@RequiredArgsConstructor
@RequestMapping("/ticket-history")
public class TicketHistoryController {

    private final TicketHistoryService ticketHistoryService;

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @GetMapping("/{id}")
    public ResponseEntity<DTOTicketHistory> getTicketHistoryById(@PathVariable Long id) {
        DTOTicketHistory ticketHistory = ticketHistoryService.getTicketHistoryById(id);
        return ResponseEntity.ok(ticketHistory);
    }

    @GetMapping("/search")
    public ResponseEntity<PagedResponse<DTOTicketHistory>> searchTicketHistory(
            @RequestParam int page,
            @RequestParam int pageSize,
            @RequestParam(required = false) Long fkIdTicket,
            @RequestParam(required = false) Long fkIdUser,
            @RequestParam(required = false) String previousStatus,
            @RequestParam(required = false) String newStatus,
            @RequestParam(required = false) String changeCode,
            @RequestParam(required = false) String modifiedAt,
            @RequestParam(required = false) String note) {

        TicketStatus parsedPreviousStatus = parseEnum(TicketStatus.class, previousStatus);
        TicketStatus parsedNewStatus = parseEnum(TicketStatus.class, newStatus);

        TicketHistoryChange change = (changeCode != null) ? TicketHistoryChange.valueOf(changeCode.toUpperCase()) : null;

        LocalDateTime parsedModifiedAt = parseDateTime(modifiedAt);

        PagedResponse<DTOTicketHistory> historyRecords = ticketHistoryService.searchTicketHistory(
                page, pageSize, fkIdTicket, fkIdUser, parsedPreviousStatus, parsedNewStatus, change, parsedModifiedAt, note);

        return ResponseEntity.ok(historyRecords);
    }

    @GetMapping("/history-with-emails/{idTicket}")
    public ResponseEntity<PagedResponse<TicketHistoryResponse>> getTicketHistoryWithEmails(@PathVariable Long idTicket){

        return ResponseEntity.ok(ticketHistoryService.getTicketHistoryAndEmailsByTicketId(0, 100000, idTicket));

    }

    @GetMapping("/chat/{idTicket}")
    public ResponseEntity<TicketChatResponse> getChat(@PathVariable Long idTicket){
        PagedResponse<DTOTicketHistoryMessage> employeeMessages = ticketHistoryService.getChatByTicketId(idTicket, TicketHistoryChange.AGGIUNTA_NOTA_DIPENDENTE);
        PagedResponse<DTOTicketHistoryMessage> adminMessages = ticketHistoryService.getChatByTicketId(idTicket, TicketHistoryChange.AGGIUNTA_NOTA_ADMIN);

        return ResponseEntity.ok(new TicketChatResponse(employeeMessages, adminMessages));
    }

    @GetMapping("/states")
    public ResponseEntity<CountStatesMonthResponse> countStatesPerMonth(){

        return ResponseEntity.ok(ticketHistoryService.countStatesPerMonth());

    }

    @PostMapping
    public ResponseEntity<DTOTicketHistory> createTicketHistory(
            @Valid @RequestBody DTOCreateTicketHistory dtoCreateTicketHistory) {
        DTOTicketHistory createdHistory = ticketHistoryService.createTicketHistory(dtoCreateTicketHistory);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdHistory);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTicketHistoryById(@PathVariable Long id) {
        ticketHistoryService.deleteTicketHistoryById(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{idTicket}/add-note")
    public ResponseEntity<DTOTicketHistory> addNote(
            @PathVariable Long idTicket,
            @Valid @RequestBody DTOAddNoteTicketHistory dtoAddNoteTicketHistory) {
        DTOTicketHistory createdHistory = ticketHistoryService.addNote(idTicket, dtoAddNoteTicketHistory);

        if(createdHistory != null){

            try {
                messagingTemplate.convertAndSend("/topic/ticket/" + idTicket, createdHistory);
            } catch (Exception e) {
                System.err.println("Errore durante l'invio del messaggio WebSocket: " + e.getMessage());
            }

        }

        return ResponseEntity.ok(createdHistory);
    }

    private <E extends Enum<E>> E parseEnum(Class<E> enumType, String value) {
        if (value == null || value.isEmpty()) return null;
        try {
            return Enum.valueOf(enumType, value.toUpperCase());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private LocalDateTime parseDateTime(String dateTimeStr) {
        if (dateTimeStr == null || dateTimeStr.isEmpty()) return null;
        try {
            return LocalDateTime.parse(dateTimeStr);
        } catch (DateTimeParseException e) {
            return null;
        }
    }
}

