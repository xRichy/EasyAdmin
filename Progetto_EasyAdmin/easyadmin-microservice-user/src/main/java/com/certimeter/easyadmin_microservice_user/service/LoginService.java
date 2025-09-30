package com.certimeter.easyadmin_microservice_user.service;

import com.certimeter.easyadmin_microservice_user.dto.user.DTOLogin;
import com.certimeter.easyadmin_microservice_user.enumeration.ResponseEnum;
import com.certimeter.easyadmin_microservice_user.mapper.UserMapper;
import com.certimeter.easyadmin_microservice_user.model.User;
import com.certimeter.easyadmin_microservice_user.repository.UserRepository;
import com.certimeter.easyadmin_microservice_user.response.LoginResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class LoginService {

    private final UserRepository userRepository;

    private final BCryptPasswordEncoder bCryptPasswordEncoder;

    public LoginResponse validateUserByEmailAndPassword(DTOLogin dtoLogin){

        Optional<User> optionalUser = userRepository.findByEmail(dtoLogin.getEmail());
        if(optionalUser.isEmpty()){
            return new LoginResponse(false, null, null, null, ResponseEnum.LOGIN_FAILED);
        }

        User user = optionalUser.get();

        if(!bCryptPasswordEncoder.matches(dtoLogin.getPassword(), user.getPassword())){
            return new LoginResponse(false, null, null, null, ResponseEnum.LOGIN_FAILED);
        }

        return new LoginResponse(true, user.getId(), user.getEmail(),user.getRole() ,null);

    }


}
