package com.certimeter.easyadmin_microservice_bff.response.Ticket;

import com.certimeter.easyadmin_microservice_bff.dto.asset.DTOAsset;
import com.certimeter.easyadmin_microservice_bff.dto.asset.DTOBasicAsset;
import com.certimeter.easyadmin_microservice_bff.dto.employee.DTOAssetEmployee;
import com.certimeter.easyadmin_microservice_bff.dto.employee.DTOUserEmployee;
import com.certimeter.easyadmin_microservice_bff.dto.ticket.DTOTicket;
import com.certimeter.easyadmin_microservice_bff.dto.user.DTOBasicUser;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class TicketResponse {
    private DTOTicket ticket;
    private DTOBasicUser user;
    private DTOAsset asset;
}
