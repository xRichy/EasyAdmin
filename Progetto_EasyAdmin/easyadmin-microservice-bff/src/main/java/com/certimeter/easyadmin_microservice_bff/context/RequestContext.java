package com.certimeter.easyadmin_microservice_bff.context;

import com.certimeter.easyadmin_microservice_bff.enumeration.UserRoleEnum;
import com.certimeter.easyadmin_microservice_bff.model.User;
import lombok.Getter;
import lombok.Setter;
import org.springframework.context.annotation.Scope;
import org.springframework.context.annotation.ScopedProxyMode;
import org.springframework.stereotype.Component;
import org.springframework.web.context.WebApplicationContext;

@Component
@Scope(value = WebApplicationContext.SCOPE_REQUEST, proxyMode = ScopedProxyMode.TARGET_CLASS)
@Getter
@Setter
public class RequestContext {
    private Long id_user;
    private String email;
    private UserRoleEnum role;
    private String accessToken;

}
