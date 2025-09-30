package com.certimeter.easyadmin_microservice_bff.response.auth;

import com.certimeter.easyadmin_microservice_bff.dto.auth.DTOTokens;
import com.certimeter.easyadmin_microservice_bff.dto.user.DTOUser;
import com.certimeter.easyadmin_microservice_bff.dto.user.DtoUserAuth;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@AllArgsConstructor
@Getter
@Setter
public class AuthResponse {
    private DtoUserAuth user;
    private DTOTokens tokens;
}
