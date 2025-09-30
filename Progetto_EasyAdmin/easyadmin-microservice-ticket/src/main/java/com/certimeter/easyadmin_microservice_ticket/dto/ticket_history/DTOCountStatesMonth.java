package com.certimeter.easyadmin_microservice_ticket.dto.ticket_history;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class DTOCountStatesMonth {
    private List<DTOCountStates> states;
    private String month;
}
