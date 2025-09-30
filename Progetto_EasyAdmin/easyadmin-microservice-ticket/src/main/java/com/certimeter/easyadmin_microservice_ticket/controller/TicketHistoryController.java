package com.certimeter.easyadmin_microservice_ticket.controller;

import com.certimeter.easyadmin_microservice_ticket.dto.ticket_history.DTOAddNoteTicketHistory;
import com.certimeter.easyadmin_microservice_ticket.dto.ticket_history.DTOCreateTicketHistory;
import com.certimeter.easyadmin_microservice_ticket.dto.ticket_history.DTOTicketHistory;
import com.certimeter.easyadmin_microservice_ticket.enumeration.TicketHistoryChange;
import com.certimeter.easyadmin_microservice_ticket.enumeration.TicketStatus;
import com.certimeter.easyadmin_microservice_ticket.response.CountStatesMonthResponse;
import com.certimeter.easyadmin_microservice_ticket.service.TicketHistoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequiredArgsConstructor
@RequestMapping("/ticket-history")
public class TicketHistoryController {

    private final TicketHistoryService ticketHistoryService;

    @GetMapping("/{id}")
    public ResponseEntity<DTOTicketHistory> getTicketHistoryById(@PathVariable Long id) {
        return ResponseEntity.ok(ticketHistoryService.getTicketHistoryById(id));
    }

    @GetMapping
    public ResponseEntity<Page<DTOTicketHistory>> listTicketHistory(@RequestParam int page, @RequestParam int pageSize) {
        return ResponseEntity.ok(ticketHistoryService.listTicketHistory(page, pageSize));
    }

    @GetMapping("/search")
    public ResponseEntity<Page<DTOTicketHistory>> searchTicketHistory(
            @RequestParam int page,
            @RequestParam int pageSize,
            @RequestParam(required = false) Long fkIdTicket,
            @RequestParam(required = false) Long fkIdUser,
            @RequestParam(required = false) TicketStatus previousStatus,
            @RequestParam(required = false) TicketStatus newStatus,
            @RequestParam(required = false) TicketHistoryChange changeCode,
            @RequestParam(required = false) LocalDateTime modifiedAt,
            @RequestParam(required = false) String note) {
        return ResponseEntity.ok(ticketHistoryService.searchTicketHistory(page, pageSize, fkIdTicket, fkIdUser,
                previousStatus, newStatus, changeCode, modifiedAt, note));
    }

    @GetMapping("/states")
    public ResponseEntity<CountStatesMonthResponse> countStatesPerMonth(){

        return ResponseEntity.ok(ticketHistoryService.countStatesPerMonth());

    }

    @PostMapping
    public ResponseEntity<DTOTicketHistory> createTicketHistory(@Valid @RequestBody DTOCreateTicketHistory dtoCreateTicketHistory) {
        return ResponseEntity.ok(ticketHistoryService.createTicketHistory(dtoCreateTicketHistory));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTicketHistoryById(@PathVariable Long id) {
        ticketHistoryService.deleteTicketHistoryById(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{idTicket}/add-note")
    public ResponseEntity<DTOTicketHistory> addNote(
            @PathVariable Long idTicket,
            @Valid @RequestBody DTOAddNoteTicketHistory dtoAddNoteTicketHistory) {
        DTOTicketHistory updatedTicketHistory = ticketHistoryService.addNote(idTicket, dtoAddNoteTicketHistory);
        return ResponseEntity.ok(updatedTicketHistory);
    }
}
