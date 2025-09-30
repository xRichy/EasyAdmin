package com.certimeter.easyadmin_microservice_bff.filter;

import com.certimeter.easyadmin_microservice_bff.context.RequestContext;
import com.certimeter.easyadmin_microservice_bff.dto.user.DtoUserAuth;
import com.certimeter.easyadmin_microservice_bff.enumeration.UserRoleEnum;
import com.certimeter.easyadmin_microservice_bff.service.auth.AuthorizationService;
import io.swagger.v3.oas.models.PathItem;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.EnumSet;

@Component
@RequiredArgsConstructor
public class AuthorizationFilter extends OncePerRequestFilter {

    private final AuthorizationService authorizationService;

    private final RequestContext requestContext;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {

        String requestURI = request.getRequestURI();
        String method = request.getMethod();
        UserRoleEnum role = requestContext.getRole();

        if(requestURI.startsWith("/auth")){
            filterChain.doFilter(request, response);
            return;
        }

        if(requestURI.startsWith("/users")){
            if(requestURI.startsWith("/users/search") ||"POST".equals(method) || "DELETE".equals(method)){
                if(!authorizationService.isAuthorized(role, EnumSet.of(UserRoleEnum.SUPERADMIN))){
                    response.setStatus(HttpStatus.FORBIDDEN.value());
                    response.getWriter().write("Unauthorized");
                    return;
                }
            }
        }
        if(requestURI.startsWith("/assets")){
            if("POST".equals(method)||"PATCH".equals(method) || "DELETE".equals(method)){
                if(!authorizationService.isAuthorized(role, EnumSet.of(UserRoleEnum.SUPERADMIN))){
                    response.setStatus(HttpStatus.FORBIDDEN.value());
                    response.getWriter().write("Unauthorized");
                    return;
                }
            }
        }

        if(requestURI.startsWith("/tickets") && "DELETE".equals(method)) {
            if(!authorizationService.isAuthorized(role, EnumSet.of(UserRoleEnum.SUPERADMIN, UserRoleEnum.ADMIN))){
                response.setStatus(HttpStatus.FORBIDDEN.value());
                response.getWriter().write("Unauthorized");
                return;
            }
        }

        filterChain.doFilter(request, response);

    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) throws ServletException {
        String method  = request.getMethod();

        return method.equals(PathItem.HttpMethod.OPTIONS.toString());
    }
}
