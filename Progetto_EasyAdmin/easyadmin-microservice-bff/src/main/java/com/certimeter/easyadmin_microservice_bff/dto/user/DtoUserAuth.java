package com.certimeter.easyadmin_microservice_bff.dto.user;

import com.certimeter.easyadmin_microservice_bff.enumeration.UserRoleEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class DtoUserAuth {

    private Long idUser;
    private String email;
    private UserRoleEnum role;

}
