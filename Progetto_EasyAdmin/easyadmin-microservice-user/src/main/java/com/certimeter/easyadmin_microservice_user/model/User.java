package com.certimeter.easyadmin_microservice_user.model;

import com.certimeter.easyadmin_microservice_user.enumeration.UserRoleEnum;
import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String surname;
    private String password;

    @Column(unique = true)
    private String email;

    private String phone;
    private String imageUrl;
    private UserRoleEnum role;
}
