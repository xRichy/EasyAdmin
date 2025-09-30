package com.certimeter.easyadmin_microservice_user.controller;

import com.certimeter.easyadmin_microservice_user.dto.user.DTOLogin;
import com.certimeter.easyadmin_microservice_user.response.LoginResponse;
import com.certimeter.easyadmin_microservice_user.service.LoginService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class LoginController {

    private final LoginService loginService;

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> postLogin(@Valid @RequestBody DTOLogin dtoLogin){

        LoginResponse loginResponse = loginService.validateUserByEmailAndPassword(dtoLogin);
        if(loginResponse.getError() != null){
            return ResponseEntity.status(loginResponse.getError().status).body(loginResponse);
        }
        return ResponseEntity.ok(loginResponse);

    }

}
