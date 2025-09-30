package com.certimeter.easyadmin_microservice_bff.service.auth;

import com.certimeter.easyadmin_microservice_bff.dto.user.DtoUserAuth;
import com.certimeter.easyadmin_microservice_bff.model.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthenticationService {

    private final JWTService jwtService;

    public String generateAccessToken(DtoUserAuth user, UUID uuid) {
        return jwtService.generateAccessToken(user, uuid);
    }

    public String generateRefreshToken(DtoUserAuth user, UUID uuid) {
        return jwtService.generateRefreshToken(user, uuid);
    }

    public void validateAccessToken(String accessToken) {
        jwtService.validateAccessToken(accessToken);
    }

    public void validateRefreshToken(String refreshToken) {
        jwtService.validateRefreshToken(refreshToken);
    }

    public boolean isAccessTokenExpired(String accessToken){
        return jwtService.isAccessTokenExpired(accessToken);
    }

    public <T> T getFieldFromAccessToken(String accessToken, String fieldname, Class<T> fieldClass) {
        return jwtService.getClaimFromAccessToken(accessToken, fieldname, fieldClass);
    }

    public <T> T getFieldFromRefreshToken(String refreshToken, String fieldname, Class<T> fieldClass) {
        return jwtService.getClaimFromRefreshToken(refreshToken, fieldname, fieldClass);
    }

    public <T> T getClaimFromExpiredAccessToken(String token, String fieldName, Class<T> fieldClass) throws IOException {
        return jwtService.getClaimFromExpiredAccessToken(token,fieldName,fieldClass);
    }
}