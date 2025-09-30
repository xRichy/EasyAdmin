package com.certimeter.easyadmin_microservice_ticket.dto.ticket;

import com.certimeter.easyadmin_microservice_ticket.enumeration.TicketStatus;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class DTOChangeStatus {

    @NotNull(message = "Status is mandatory")
    private TicketStatus status;

    private Long modifiedByUserId;

}