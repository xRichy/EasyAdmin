package com.certimeter.easyadmin_microservice_ticket.controller;


import com.certimeter.easyadmin_microservice_ticket.enumeration.ResponseEnum;
import com.certimeter.easyadmin_microservice_ticket.exception.FailureException;
import com.certimeter.easyadmin_microservice_ticket.response.FailureResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ExceptionController {

    @ExceptionHandler(FailureException.class)
    public ResponseEntity<FailureResponse> handleException(FailureException failureException){
        System.out.println("ERROR FailureException :"+failureException);
        ResponseEnum responseEnumOfFailure = failureException.getResponseEnum();
        HttpStatus httpStatusOfFailure = responseEnumOfFailure.status;
        return ResponseEntity.status(httpStatusOfFailure).body(new FailureResponse(responseEnumOfFailure));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<FailureResponse> handleMethodArgumentNotValidException(MethodArgumentNotValidException ex){
        System.out.println("ERROR MethodArgumentNotValidException: "+ex);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new FailureResponse(ResponseEnum.INVALID_INPUT));
    }

    // CASO POZZO
    @ExceptionHandler(Exception.class)
    public ResponseEntity<FailureResponse> handleException(Exception exception){
        System.out.println("UNEXPECTED ERROR "+ exception);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new FailureResponse(ResponseEnum.UNEXPECTED_ERROR));
    }
}
