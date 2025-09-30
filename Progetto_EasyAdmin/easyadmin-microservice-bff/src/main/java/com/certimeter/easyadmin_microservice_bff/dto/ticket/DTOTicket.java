package com.certimeter.easyadmin_microservice_bff.dto.ticket;

import com.certimeter.easyadmin_microservice_bff.enumeration.TicketStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class DTOTicket {

    private Long id;

    @NotBlank(message = "Name is mandatory")
    private String name;

    @NotBlank(message = "Description is mandatory")
    private String description;

    @NotNull(message = "Status is mandatory")
    private TicketStatus status;

    @NotNull(message = "Open date is mandatory")
    private LocalDate openDate;
    private LocalDate closeDate;

    @NotNull(message = "ID user is mandatory")
    private Long fkIdUser;

    @NotNull(message = "ID asset is mandatory")
    private Long fkIdAsset;

}

