package com.certimeter.easyadmin_microservice_bff.mapper;

import com.certimeter.easyadmin_microservice_bff.dto.employee.DTOUserEmployee;
import com.certimeter.easyadmin_microservice_bff.dto.user.DTOBasicUser;
import com.certimeter.easyadmin_microservice_bff.dto.user.DTOUser;
import com.certimeter.easyadmin_microservice_bff.model.User;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapper {

    DTOUser userToDTOUser(User user);

    User dtoUserToUser(DTOUser dtoUser);

    DTOUserEmployee dtoUserToDTOUserEmployee(DTOUser dtoUser);

    DTOUser dtoUserEmployeeToDTOUser(DTOUserEmployee dtoUserEmployee);

    DTOBasicUser dtoUserToDTOBasicUser(DTOUser dtoUser);

    DTOUser dtoBasicUserToDTOUser(DTOBasicUser dtoBasicUser);

}
