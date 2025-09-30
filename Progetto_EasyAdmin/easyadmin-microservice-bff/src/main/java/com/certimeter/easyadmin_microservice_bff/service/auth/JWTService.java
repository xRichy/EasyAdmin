package com.certimeter.easyadmin_microservice_bff.service.auth;


import com.certimeter.easyadmin_microservice_bff.dto.user.DtoUserAuth;
import com.certimeter.easyadmin_microservice_bff.enumeration.ResponseEnum;
import com.certimeter.easyadmin_microservice_bff.exception.FailureException;
import com.certimeter.easyadmin_microservice_bff.model.User;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.MacAlgorithm;
import io.jsonwebtoken.security.SignatureException;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Date;
import java.util.UUID;

@Service
public class JWTService {
    private final MacAlgorithm signatureAlgorithm = Jwts.SIG.HS512;

    @Value("classpath:jwt/access_token.key")
    private Resource ACCESS_TOKEN_KEY_FILE;
    @Value("classpath:jwt/refresh_token.key")
    private Resource REFRESH_TOKEN_KEY_FILE;
    @Value("${authentication.jwt.expiration.time}")
    private long ACCESS_TOKEN_EXPIRATION_TIME_MILLISECS;
    @Value("${refresh.jwt.expiration.time}")
    private long REFRESH_TOKEN_EXPIRATION_TIME_MILLISECS;

    //--------------------
    private SecretKey accessTokenKey;
    private SecretKey refreshTokenKey;
    //--------------------

    @PostConstruct
    public void init() throws IOException {
        this.refreshTokenKey = Keys.hmacShaKeyFor(REFRESH_TOKEN_KEY_FILE.getContentAsByteArray());
        this.accessTokenKey = Keys.hmacShaKeyFor(ACCESS_TOKEN_KEY_FILE.getContentAsByteArray());
    }

    public String generateRefreshToken(DtoUserAuth user, UUID uuid) {

        Date now = new Date(System.currentTimeMillis());
        Date expiration = new Date(REFRESH_TOKEN_EXPIRATION_TIME_MILLISECS + System.currentTimeMillis());

        return Jwts
                .builder()
                .signWith(refreshTokenKey, signatureAlgorithm)
                .issuedAt(now)
                .expiration(expiration)
                .claim("uuid", uuid.toString())
                .claim("id_user", user.getIdUser())
                .claim("email", user.getEmail())
                .compact();
    }

    public String generateAccessToken(DtoUserAuth user, UUID uuid) {
        Date now = new Date(System.currentTimeMillis());
        Date expiration = new Date(ACCESS_TOKEN_EXPIRATION_TIME_MILLISECS + System.currentTimeMillis());

        return Jwts
                .builder()
                .signWith(accessTokenKey, signatureAlgorithm)
                .issuedAt(now)
                .expiration(expiration)
                .claim("uuid", uuid.toString())
                .claim("id_user", user.getIdUser())
                .claim("email", user.getEmail())
                .claim("role", user.getRole().name())
                .compact();
    }

    public void validateAccessToken(String accessToken) {
        try {

            this.validateToken(accessTokenKey, accessToken);

        } catch (ExpiredJwtException e) {
            //logger.warn("EXPIRED ACCESS TOKEN: " + accessToken);
            throw new FailureException(HttpStatus.UNAUTHORIZED, ResponseEnum.EXPIRED_ACCESS_TOKEN);
        } catch (SignatureException e) {
            //logger.warn("INVALID ACCESS TOKEN: "+ accessToken);
            throw new FailureException(HttpStatus.UNAUTHORIZED, ResponseEnum.INVALID_ACCESS_TOKEN);
        } catch (MalformedJwtException e) {
            //logger.error("MALFORMED ACCESS TOKEN" + accessToken);
            throw new FailureException(HttpStatus.UNAUTHORIZED, ResponseEnum.MALFORMED_ACCESS_TOKEN);
        } catch (Exception e) {
            //logger.error("UNEXPECTED ERROR", e);
            throw new FailureException(HttpStatus.UNAUTHORIZED, ResponseEnum.UNEXPECTED_ERROR);
        }
    }

    public void validateRefreshToken(String refreshToken) {
        try {

            this.validateToken(refreshTokenKey, refreshToken);

        } catch (SignatureException e) {
            throw new FailureException(HttpStatus.UNAUTHORIZED, ResponseEnum.INVALID_REFRESH_TOKEN);
        } catch (MalformedJwtException e) {
            throw new FailureException(HttpStatus.UNAUTHORIZED, ResponseEnum.MALFORMED_REFRESH_TOKEN);
        } catch (Exception e) {
            throw new FailureException(HttpStatus.UNAUTHORIZED, ResponseEnum.UNEXPECTED_ERROR);
        }
    }

    public <T> T getClaimFromAccessToken(String accessToken, String fieldName, Class<T> fieldClass) {
        this.validateAccessToken(accessToken);
        return this.getClaimFromToken(accessTokenKey, accessToken, fieldName, fieldClass);
    }

    public <T> T getClaimFromRefreshToken(String refreshToken, String fieldName, Class<T> fieldClass) {
        this.validateRefreshToken(refreshToken);
        return this.getClaimFromToken(refreshTokenKey, refreshToken, fieldName, fieldClass);
    }

    public boolean isAccessTokenExpired(String accessToken) {
        try {
            validateAccessToken(accessToken);
            return false;       // token valid
        } catch (FailureException e) {
            if (e.getResponseEnum().equals(ResponseEnum.EXPIRED_ACCESS_TOKEN))
                return true;    // token expired
            throw e;            // token malformed --> ERROR
        }
    }

    public <T> T getClaimFromExpiredAccessToken(String token, String fieldName, Class<T> fieldClass) throws IOException {

        String[] parts = token.split("\\.");
        if (parts.length != 3) {
            throw new FailureException(ResponseEnum.INVALID_ACCESS_TOKEN);
        }

        String payloadBase64 = parts[1];
        String decodedPayload = new String(Base64.getDecoder().decode(payloadBase64), StandardCharsets.UTF_8);

        ObjectMapper objectMapper = new ObjectMapper();
        JsonNode payloadJson = objectMapper.readTree(decodedPayload);

        JsonNode fieldNode = payloadJson.get(fieldName);
        if (fieldNode == null) {
            throw new FailureException(ResponseEnum.RESOURCE_NOT_FOUND);
        }
        return objectMapper.treeToValue(fieldNode, fieldClass);

    }

    /**************************************************************************************/

    private void validateToken(SecretKey secretKey, String token) {
        Jwts.parser().verifyWith(secretKey).build().parseSignedClaims(token);
    }

    private <T> T getClaimFromToken(SecretKey secretKey, String token, String fieldName, Class<T> fieldClass) {
        Jws<Claims> claims = Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token);
        return claims.getPayload().get(fieldName, fieldClass);
    }

}

