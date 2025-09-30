package com.certimeter.easyadmin_microservice_user.mapper;

import com.certimeter.easyadmin_microservice_user.dto.user.DTOBasicUser;
import com.certimeter.easyadmin_microservice_user.dto.user.DTOUser;
import com.certimeter.easyadmin_microservice_user.model.User;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapper {

    DTOUser userToDTOUser(User user);

    User dtoUserToUser(DTOUser dtoUser);

    DTOBasicUser userToDTOBasicUser(User user);

    User dtoBasicUserToUser(DTOBasicUser dtoBasicUser);
}
