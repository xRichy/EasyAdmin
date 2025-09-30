package com.certimeter.easyadmin_microservice_asset.enumeration;


import org.springframework.http.HttpStatus;

public enum ResponseEnum {
    SUCCESS                             (200, "success", HttpStatus.OK),

    FORBIDDEN                           (123, "Authorization failed", HttpStatus.FORBIDDEN),
    RESOURCE_NOT_FOUND                  (404, "resource not found", HttpStatus.NOT_FOUND),
    INVALID_INPUT                       (422, "Input validation failed", HttpStatus.BAD_REQUEST),
    UNEXPECTED_ERROR                    (500, "generic error", HttpStatus.INTERNAL_SERVER_ERROR),

    INVALID_ASSET_STATUS                (1400, "invalid asset status", HttpStatus.BAD_REQUEST);


    public int id;
    public String description;
    public HttpStatus status;

    ResponseEnum(int id, String description, HttpStatus status){
        this.id = id;
        this.description = description;
        this.status = status;
    }
}