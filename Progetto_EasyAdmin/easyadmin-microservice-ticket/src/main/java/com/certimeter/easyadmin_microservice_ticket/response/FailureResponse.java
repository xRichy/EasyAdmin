package com.certimeter.easyadmin_microservice_ticket.response;

import com.certimeter.easyadmin_microservice_ticket.enumeration.ResponseEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@AllArgsConstructor
@Getter
@Setter
public class FailureResponse {
    private String error;
    private int code;
    private String message;

    public FailureResponse(ResponseEnum responseEnum){
        this.error = responseEnum.status.getReasonPhrase();
        this.code = responseEnum.id;
        this.message= responseEnum.description;
    }

}
