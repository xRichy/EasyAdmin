package com.certimeter.easyadmin_microservice_bff.response;

import com.certimeter.easyadmin_microservice_bff.enumeration.ResponseEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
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
