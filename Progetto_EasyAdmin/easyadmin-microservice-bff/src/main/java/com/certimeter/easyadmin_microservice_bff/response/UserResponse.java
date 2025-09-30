package com.certimeter.easyadmin_microservice_bff.response;

import com.certimeter.easyadmin_microservice_bff.dto.user.DTOUser;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class UserResponse {
    private DTOUser user;
}
