package com.certimeter.easyadmin_microservice_bff.response.auth;

import com.certimeter.easyadmin_microservice_bff.enumeration.ResponseEnum;
import com.certimeter.easyadmin_microservice_bff.enumeration.UserRoleEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class LoginResponse {

    private Boolean response;
    private Long idUser;
    private String email;
    private UserRoleEnum role;
    private ResponseEnum error;

}