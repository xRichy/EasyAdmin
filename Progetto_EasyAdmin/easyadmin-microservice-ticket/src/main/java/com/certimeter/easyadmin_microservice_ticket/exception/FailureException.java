package com.certimeter.easyadmin_microservice_ticket.exception;

import com.certimeter.easyadmin_microservice_ticket.enumeration.ResponseEnum;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.springframework.http.HttpStatus;

@Getter
@Setter
@ToString
public class FailureException extends RuntimeException{
    private static final long serialVersionUID = 1L;

    private ResponseEnum responseEnum;
    private Exception exception;

    public FailureException(ResponseEnum responseEnum){
        super();
        this.responseEnum = responseEnum;
        this.exception = null;
    }

    public FailureException(ResponseEnum responseEnum, Exception exception){
        super();
        this.responseEnum = responseEnum;
        this.exception = exception;
    }

    public FailureException(HttpStatus httpStatus, ResponseEnum responseEnum){
        super();
        this.responseEnum = responseEnum;
        this.exception = null;
    }

}
