package com.certimeter.easyadmin_microservice_bff.model;

import com.certimeter.easyadmin_microservice_bff.enumeration.UserRoleEnum;
import lombok.Data;

@Data
public class User {

    private Long id;
    private String name;
    private String surname;
    private String password;
    private String email;
    private String phone;
    private String imageUrl;
    private UserRoleEnum role;

}
