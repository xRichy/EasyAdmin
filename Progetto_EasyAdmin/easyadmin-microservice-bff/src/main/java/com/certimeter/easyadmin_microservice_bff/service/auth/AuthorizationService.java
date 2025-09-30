package com.certimeter.easyadmin_microservice_bff.service.auth;

import com.certimeter.easyadmin_microservice_bff.dto.user.DtoUserAuth;
import com.certimeter.easyadmin_microservice_bff.enumeration.ResponseEnum;
import com.certimeter.easyadmin_microservice_bff.enumeration.UserRoleEnum;
import com.certimeter.easyadmin_microservice_bff.exception.FailureException;
import com.certimeter.easyadmin_microservice_bff.model.User;
import org.springframework.stereotype.Service;

import java.util.EnumSet;

@Service
public class AuthorizationService {
    public boolean isAuthorized(UserRoleEnum role, EnumSet<UserRoleEnum> roles){
        if(role == null){
            throw new FailureException(ResponseEnum.FORBIDDEN);
        }

        if(!roles.contains(role)){
            throw new FailureException(ResponseEnum.FORBIDDEN);
        }

        return true;
    }

}