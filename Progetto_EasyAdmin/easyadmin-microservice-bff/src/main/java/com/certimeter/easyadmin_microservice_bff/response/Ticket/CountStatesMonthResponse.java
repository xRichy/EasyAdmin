package com.certimeter.easyadmin_microservice_bff.response.Ticket;

import com.certimeter.easyadmin_microservice_bff.dto.ticket_history.DTOCountStatesMonth;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class CountStatesMonthResponse {
    private List<DTOCountStatesMonth> tickets;
}
