package com.certimeter.easyadmin_microservice_bff.dto.user;

import com.certimeter.easyadmin_microservice_bff.enumeration.UserRoleEnum;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public class DTOCreateUser {


    @NotBlank(message = "Il nome dell'utente è obbligatorio.")
    private String name;

    @NotBlank(message = "Il cognome dell'utente è obbligatorio.")
    private String surname;

    @NotBlank(message = "Email is mandatory")
    @Email(message = "Email should be valid")
    private String email;

    @NotBlank(message = "La password dell'utente è obbligatorio.")
    private String password;

    @Pattern(regexp = "^[0-9]{10}$", message = "Phone number must be 10 digits")
    private String phone;

    private String imageUrl;

    @NotBlank(message = "Il ruolo dell'utente è obbligatorio.")
    private UserRoleEnum role;

}
