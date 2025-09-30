package com.certimeter.easyadmin_microservice_user.mapper;

import com.certimeter.easyadmin_microservice_user.dto.user.DTOUpdateUser;
import com.certimeter.easyadmin_microservice_user.model.User;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UpdateUserMapper {

    DTOUpdateUser userToDTOUpdateUser(User user);

    User dtoUpdateUserToUser(DTOUpdateUser dtoUpdateUser);
}
