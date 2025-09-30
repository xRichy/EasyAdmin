package com.certimeter.easyadmin_microservice_bff.utility;

import com.certimeter.easyadmin_microservice_bff.dto.auth.DTOTokens;
import com.certimeter.easyadmin_microservice_bff.enumeration.ResponseEnum;
import com.certimeter.easyadmin_microservice_bff.exception.FailureException;

public class AuthUtility {

    public static void checkAuthTokens(String authorizationHeader, DTOTokens dtoTokens){
        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ") || dtoTokens == null || dtoTokens.getRefreshToken() == null) {
            throw new FailureException(ResponseEnum.INVALID_INPUT);
        }
    }

    public static String getAccessTokenFromAuthorization(String authorizationHeader){
        return authorizationHeader.substring(7);
    }
}

