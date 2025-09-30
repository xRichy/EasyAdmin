package com.certimeter.easyadmin_microservice_bff.controller;

import com.certimeter.easyadmin_microservice_bff.enumeration.ResponseEnum;
import com.certimeter.easyadmin_microservice_bff.exception.FailureException;
import com.certimeter.easyadmin_microservice_bff.response.FailureResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.RestClientResponseException;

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

    @ExceptionHandler(RestClientResponseException.class)
    public ResponseEntity<FailureResponse> handleRestClientResponseException(RestClientResponseException restClientResponseException){
        System.out.println("ERROR RestClientResponseException :["+restClientResponseException+"]");
        return ResponseEntity.status(restClientResponseException.getStatusCode()).body(restClientResponseException.getResponseBodyAs(FailureResponse.class));
    }


    // CASO POZZO
    @ExceptionHandler(Exception.class)
    public ResponseEntity<FailureResponse> handleException(Exception exception){
        System.out.println("UNEXPECTED ERROR "+ exception);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new FailureResponse(ResponseEnum.UNEXPECTED_ERROR));
    }
}