package com.certimeter.easyadmin_microservice_bff.filter;


import com.certimeter.easyadmin_microservice_bff.context.RequestContext;
import com.certimeter.easyadmin_microservice_bff.enumeration.ResponseEnum;
import com.certimeter.easyadmin_microservice_bff.enumeration.UserRoleEnum;
import com.certimeter.easyadmin_microservice_bff.exception.FailureException;
import com.certimeter.easyadmin_microservice_bff.mapper.UserMapper;
import com.certimeter.easyadmin_microservice_bff.model.User;
import com.certimeter.easyadmin_microservice_bff.response.FailureResponse;
import com.certimeter.easyadmin_microservice_bff.service.auth.AuthenticationService;
import com.certimeter.easyadmin_microservice_bff.service.microservice.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import io.swagger.v3.oas.models.PathItem;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class AuthenticationFilter extends OncePerRequestFilter {

    private final AuthenticationService authenticationService;

    private final UserService userService;

    private final RequestContext requestContext;

    private final UserMapper userMapper;

    private void returnCustomResponse(ServletResponse response, HttpStatus httpStatus, ResponseEnum responseEnum) throws IOException {
        FailureResponse customObjectResponse = new FailureResponse(responseEnum); //Response mia
        byte[] responseToSend = restResponseBytes(customObjectResponse, MediaType.APPLICATION_JSON);
        ((HttpServletResponse) response).setHeader("Content-Type", MediaType.APPLICATION_JSON_VALUE);
        ((HttpServletResponse) response).setStatus(httpStatus.value());
        response.getOutputStream().write(responseToSend);
    }

    private byte[] restResponseBytes(FailureResponse response, MediaType mediaType) throws IOException {
        ObjectMapper mapper = mediaType == MediaType.APPLICATION_JSON ? new ObjectMapper() : new XmlMapper();
        String serialized = mapper.writeValueAsString(response);
        return serialized.getBytes();
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {



        String authorizationHeader = request.getHeader("Authorization");

        if(authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")){
            returnCustomResponse(response, HttpStatus.UNAUTHORIZED, ResponseEnum.INVALID_ACCESS_TOKEN);
            return;
        }

        String token = authorizationHeader.substring(7);

        try {

            Long id_user = authenticationService.getFieldFromAccessToken(token, "id_user", Long.class);
            String email_user = authenticationService.getFieldFromAccessToken(token, "email", String.class);
            String roleString = authenticationService.getFieldFromAccessToken(token, "role", String.class);
            UserRoleEnum role_user = UserRoleEnum.valueOf(roleString);

            requestContext.setAccessToken(token);
            requestContext.setId_user(id_user);
            requestContext.setEmail(email_user);
            requestContext.setRole(role_user);

            filterChain.doFilter(request, response);
        } catch (FailureException e) {
            returnCustomResponse(response,e.getResponseEnum().status, e.getResponseEnum() );
        } catch (Exception e) {
            System.out.println(e);
            returnCustomResponse(response, HttpStatus.UNAUTHORIZED, ResponseEnum.EXPIRED_ACCESS_TOKEN);
        }
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) throws ServletException {
        String method  = request.getMethod();

        return method.equals(PathItem.HttpMethod.OPTIONS.toString());
    }
}

