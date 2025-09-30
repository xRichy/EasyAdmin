package com.certimeter.easyadmin_microservice_bff.controller;

import com.certimeter.easyadmin_microservice_bff.dto.asset.DTOAsset;
import com.certimeter.easyadmin_microservice_bff.dto.asset.DTOBasicAsset;
import com.certimeter.easyadmin_microservice_bff.dto.employee.DTOUserEmployee;
import com.certimeter.easyadmin_microservice_bff.dto.ticket.DTOChangeStatus;
import com.certimeter.easyadmin_microservice_bff.dto.ticket.DTOCreateTicket;
import com.certimeter.easyadmin_microservice_bff.dto.ticket.DTOTicket;
import com.certimeter.easyadmin_microservice_bff.dto.user.DTOBasicUser;
import com.certimeter.easyadmin_microservice_bff.dto.user.DTOUser;
import com.certimeter.easyadmin_microservice_bff.enumeration.TicketStatus;
import com.certimeter.easyadmin_microservice_bff.mapper.AssetMapper;
import com.certimeter.easyadmin_microservice_bff.mapper.UserMapper;
import com.certimeter.easyadmin_microservice_bff.response.PagedResponse;
import com.certimeter.easyadmin_microservice_bff.response.Ticket.TicketResponse;
import com.certimeter.easyadmin_microservice_bff.service.microservice.AssetService;
import com.certimeter.easyadmin_microservice_bff.service.microservice.TicketService;
import com.certimeter.easyadmin_microservice_bff.service.microservice.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

@RestController
@RequiredArgsConstructor
@RequestMapping("/tickets")
public class TicketController {

    private final TicketService ticketService;

    @GetMapping("/{idTicket}")
    public ResponseEntity<TicketResponse> getTicketById(@PathVariable Long idTicket) {
        TicketResponse ticket = ticketService.getFullTicketById(idTicket);

        return ResponseEntity.ok(ticket);
    }

    @GetMapping("/search")
    public ResponseEntity<PagedResponse<TicketResponse>> searchTickets(
            @RequestParam int page,
            @RequestParam int pageSize,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String description,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String openDate,
            @RequestParam(required = false) String closeDate,
            @RequestParam(required = false) Long fkIdUser,
            @RequestParam(required = false) Long fkIdAsset) {

        TicketStatus ticketStatus = (status != null) ?TicketStatus.valueOf(status.toUpperCase()) : null;

        LocalDate parsedOpenDate = parseDate(openDate);
        LocalDate parsedCloseDate = parseDate(closeDate);

        PagedResponse<TicketResponse> tickets = ticketService.searchFullTickets(
                page, pageSize, name, description, ticketStatus, parsedOpenDate, parsedCloseDate, fkIdUser, fkIdAsset
        );

        return ResponseEntity.ok(tickets);
    }

    @GetMapping("/active/count")
    public ResponseEntity<Long> countActiveTickets(){

        return ResponseEntity.ok(ticketService.countActiveTickets());

    }

    @PostMapping
    public ResponseEntity<DTOTicket> createTicket(
            @Valid @RequestBody DTOCreateTicket dtoCreateTicket) {

        DTOTicket createdTicket = ticketService.createTicket(dtoCreateTicket);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdTicket);
    }

    @PatchMapping("/{idTicket}")
    public ResponseEntity<DTOTicket> updateTicketById(
            @PathVariable Long idTicket,
            @Valid @RequestBody DTOTicket dtoTicket) {

        DTOTicket updatedTicket = ticketService.updateTicketById(idTicket, dtoTicket);
        return ResponseEntity.ok(updatedTicket);
    }

    @PatchMapping("/status/{idTicket}")
    public ResponseEntity<DTOTicket> changeStateTicket(
            @PathVariable Long idTicket,
            @Valid @RequestBody DTOChangeStatus newStatus
    ){

        return ResponseEntity.ok(ticketService.changeStateTicket(idTicket, newStatus));

    }

    @DeleteMapping("/{idTicket}")
    public ResponseEntity<Void> deleteTicketById(@PathVariable Long idTicket) {
        ticketService.deleteTicketById(idTicket);
        return ResponseEntity.noContent().build();
    }

    // Metodo di utility per convertire String -> LocalDate
    private LocalDate parseDate(String dateStr) {
        if (dateStr == null || dateStr.isEmpty()) return null;
        try {
            return LocalDate.parse(dateStr);
        } catch (DateTimeParseException e) {
            return null; // Se la data non è valida, restituiamo null
        }
    }

}

