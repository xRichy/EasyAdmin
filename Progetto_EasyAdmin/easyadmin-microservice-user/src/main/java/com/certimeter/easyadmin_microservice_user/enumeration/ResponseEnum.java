package com.certimeter.easyadmin_microservice_user.enumeration;

import org.springframework.http.HttpStatus;

public enum ResponseEnum {
    SUCCESS                             (200, "success", HttpStatus.OK),

    FORBIDDEN                           (123, "Authorization failed", HttpStatus.FORBIDDEN),
    RESOURCE_NOT_FOUND                  (404, "resource not found", HttpStatus.NOT_FOUND),
    INVALID_INPUT                       (422, "Input validation failed", HttpStatus.BAD_REQUEST),
    UNEXPECTED_ERROR                    (500, "generic error", HttpStatus.INTERNAL_SERVER_ERROR),

    EMAIL_OR_USERNAME_ALREADY_EXISTS    (1426, "email or username already exists", HttpStatus.BAD_REQUEST),
    LOGIN_FAILED                        (1401, "login failed", HttpStatus.FORBIDDEN),
    EXPIRED_ACCESS_TOKEN                (1420, "expired access token", HttpStatus.UNAUTHORIZED),
    INVALID_REFRESH_TOKEN               (1421, "Invalid refresh token", HttpStatus.UNAUTHORIZED),
    INVALID_ACCESS_TOKEN                (1422, "invalid access token", HttpStatus.UNAUTHORIZED),
    MALFORMED_ACCESS_TOKEN              (1423, "malformed access token", HttpStatus.UNAUTHORIZED),
    MALFORMED_REFRESH_TOKEN             (1424, "malformed refresh token", HttpStatus.UNAUTHORIZED),
    INVALID_TOKENS                      (1425, "invalid authentication tokens", HttpStatus.UNAUTHORIZED),;

    public int id;
    public String description;
    public HttpStatus status;

    ResponseEnum(int id, String description, HttpStatus status){
        this.id = id;
        this.description = description;
        this.status = status;
    }
}