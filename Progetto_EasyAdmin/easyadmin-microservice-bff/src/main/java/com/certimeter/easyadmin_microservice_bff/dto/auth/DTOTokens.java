package com.certimeter.easyadmin_microservice_bff.dto.auth;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class DTOTokens {
    private String accessToken;
    private String refreshToken;
}