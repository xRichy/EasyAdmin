package com.certimeter.easyadmin_microservice_user.response;

import com.certimeter.easyadmin_microservice_user.dto.user.DTOUser;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class Response {
    private DTOUser user;
}
