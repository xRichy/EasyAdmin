package com.certimeter.easyadmin_microservice_ticket.controller;


import com.certimeter.easyadmin_microservice_ticket.dto.ticket.DTOChangeStatus;
import com.certimeter.easyadmin_microservice_ticket.dto.ticket.DTOCreateTicket;
import com.certimeter.easyadmin_microservice_ticket.dto.ticket.DTOTicket;
import com.certimeter.easyadmin_microservice_ticket.enumeration.TicketStatus;
import com.certimeter.easyadmin_microservice_ticket.service.TicketService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequiredArgsConstructor
@RequestMapping("/tickets")
public class TicketController {

    private final TicketService ticketService;

    @GetMapping("/{idTicket}")
    public ResponseEntity<DTOTicket> getTicketById(@PathVariable Long idTicket) {

        return ResponseEntity.ok(ticketService.getTicketById(idTicket));

    }

    @GetMapping
    public ResponseEntity<Page<DTOTicket>> getListTickets(@RequestParam int page, @RequestParam int pageSize) {

        return ResponseEntity.ok(ticketService.getListTickets(page, pageSize));

    }

    @GetMapping("/search")
    public ResponseEntity<Page<DTOTicket>> searchTickets(
            @RequestParam int page,
            @RequestParam int pageSize,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String description,
            @RequestParam(required = false) TicketStatus status,
            @RequestParam(required = false) LocalDate openDate,
            @RequestParam(required = false) LocalDate closeDate,
            @RequestParam(required = false) Long idUser,
            @RequestParam(required = false) Long idAsset) {

        return ResponseEntity.ok(ticketService.searchTickets(page, pageSize, name, description, status, openDate,
                closeDate, idUser, idAsset));

    }

    @GetMapping("/active/count")
    public ResponseEntity<Long> countActiveTickets(){

        return ResponseEntity.ok(ticketService.countActiveTickets());

    }

    @PostMapping
    public ResponseEntity<DTOTicket> createTicket(
            @Valid @RequestBody DTOCreateTicket dtoCreateTicket,
            @RequestParam Long modifiedByUserId) {
        return ResponseEntity.ok(ticketService.createTicket(dtoCreateTicket, modifiedByUserId));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<DTOTicket> updateTicketById(
            @PathVariable Long id,
            @Valid @RequestBody DTOTicket dtoTicket,
            @RequestParam Long modifiedByUserId) {
        return ResponseEntity.ok(ticketService.updateTicketById(id, dtoTicket, modifiedByUserId));
    }

    @PatchMapping("/status/{idTicket}")
    public ResponseEntity<DTOTicket> changeStateTicket(
            @PathVariable Long idTicket,
            @Valid @RequestBody DTOChangeStatus newStatus
    ){
        return ResponseEntity.ok(ticketService.changeStateTicketById(idTicket, newStatus));
    }

    @DeleteMapping("/{idTicket}")
    public ResponseEntity<Void> deleteTicketById(@PathVariable Long idTicket) {

        ticketService.deleteTicketById(idTicket);
        return ResponseEntity.ok().build();

    }
}