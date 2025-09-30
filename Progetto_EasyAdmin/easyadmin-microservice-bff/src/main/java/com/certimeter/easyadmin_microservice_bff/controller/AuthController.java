package com.certimeter.easyadmin_microservice_bff.controller;

import com.certimeter.easyadmin_microservice_bff.dto.auth.DTOLogin;
import com.certimeter.easyadmin_microservice_bff.dto.auth.DTOTokens;
import com.certimeter.easyadmin_microservice_bff.dto.user.DtoUserAuth;
import com.certimeter.easyadmin_microservice_bff.enumeration.ResponseEnum;
import com.certimeter.easyadmin_microservice_bff.enumeration.UserRoleEnum;
import com.certimeter.easyadmin_microservice_bff.exception.FailureException;
import com.certimeter.easyadmin_microservice_bff.mapper.UserMapper;
import com.certimeter.easyadmin_microservice_bff.response.auth.AuthResponse;
import com.certimeter.easyadmin_microservice_bff.response.auth.LoginResponse;
import com.certimeter.easyadmin_microservice_bff.service.auth.AuthenticationService;
import com.certimeter.easyadmin_microservice_bff.service.microservice.UserService;
import com.certimeter.easyadmin_microservice_bff.utility.AuthUtility;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/auth")
public class AuthController {

    private final AuthenticationService authenticationService;

    private final UserService userService;

    private final UserMapper userMapper;

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> postLogin(@Valid @RequestBody DTOLogin dtoLogin){

        LoginResponse loginResponse = userService.validateUserLogin(dtoLogin);
        DtoUserAuth dtoUserAuth = new DtoUserAuth(loginResponse.getIdUser(), loginResponse.getEmail(), loginResponse.getRole());

        UUID uuid = UUID.randomUUID();

        String accessToken = authenticationService.generateAccessToken(dtoUserAuth, uuid);
        String refreshToken = authenticationService.generateRefreshToken(dtoUserAuth, uuid);
        AuthResponse response = new AuthResponse(dtoUserAuth, new DTOTokens(accessToken, refreshToken));

        return ResponseEntity.ok(response);

    }

    @PostMapping("/login/refresh")
    public ResponseEntity<DTOTokens> postUpdateTokens(@RequestHeader("Authorization") String authorizationHeader, @RequestBody DTOTokens dtoTokens) throws IOException{

        AuthUtility.checkAuthTokens(authorizationHeader, dtoTokens);

        String accessToken = AuthUtility.getAccessTokenFromAuthorization(authorizationHeader);
        String refreshToken = dtoTokens.getRefreshToken();

        DTOTokens newDTOTokens = new DTOTokens(accessToken, refreshToken);

        authenticationService.validateRefreshToken(refreshToken);
        boolean isAccessTokenExpired = authenticationService.isAccessTokenExpired(accessToken);

        if(isAccessTokenExpired){

            String uuidUserAccessToken = authenticationService.getClaimFromExpiredAccessToken(accessToken, "uuid", String.class);
            String uuidUserRefreshToken = authenticationService.getFieldFromRefreshToken(refreshToken, "uuid", String.class);

            if(!uuidUserAccessToken.equals(uuidUserRefreshToken)){
                throw new FailureException(HttpStatus.UNAUTHORIZED, ResponseEnum.INVALID_TOKENS);
            }

            Long idUserAccessToken = authenticationService.getClaimFromExpiredAccessToken(accessToken, "id_user", Long.class);
            String emailAccessToken = authenticationService.getClaimFromExpiredAccessToken(accessToken, "email", String.class);
            UserRoleEnum roleAccessToken = authenticationService.getClaimFromExpiredAccessToken(accessToken, "role", UserRoleEnum.class);

            DtoUserAuth dtoUserAuth = new DtoUserAuth(idUserAccessToken,emailAccessToken,roleAccessToken);
            UUID uuid = UUID.randomUUID();

            newDTOTokens.setAccessToken(authenticationService.generateAccessToken(dtoUserAuth, uuid));
            newDTOTokens.setRefreshToken(authenticationService.generateRefreshToken(dtoUserAuth, uuid));

        }

        return ResponseEntity.ok(newDTOTokens);

    }

}
