package com.certimeter.easyadmin_microservice_bff.config;

//import com.certimeter.easyadmin_microservice_bff.filter.AuthenticationFilter;
import com.certimeter.easyadmin_microservice_bff.filter.AuthenticationFilter;
import com.certimeter.easyadmin_microservice_bff.filter.AuthorizationFilter;
import com.certimeter.easyadmin_microservice_bff.filter.LogEndpointFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
public class FilterConfig {

    private final AuthenticationFilter authenticationFilter;

    private final AuthorizationFilter authorizationFilter;

    private final LogEndpointFilter logEndpointFilter;

    @Bean
    public FilterRegistrationBean<AuthenticationFilter> filterFilterRegistrationBean(){
        FilterRegistrationBean<AuthenticationFilter> registrationBean = new FilterRegistrationBean<>();

        registrationBean.setFilter(authenticationFilter);
        registrationBean.addUrlPatterns("/users/*", "/assets/*", "/tickets/*", "/ticket-history/*","/notifications/*");
        registrationBean.setOrder(2);
        return registrationBean;
    }

    @Bean
    public FilterRegistrationBean<AuthorizationFilter> authorizationFilterRegistration() {
        FilterRegistrationBean<AuthorizationFilter> registrationBean = new FilterRegistrationBean<>();

        registrationBean.setFilter(authorizationFilter);
        registrationBean.addUrlPatterns("/users/*", "/assets/*", "/tickets/*", "/ticket-history/*","/notifications/*");
        registrationBean.setOrder(3);
        return registrationBean;
    }

    @Bean
    public FilterRegistrationBean<LogEndpointFilter> logEndpointFilterFilterRegistrationBean(){
        FilterRegistrationBean<LogEndpointFilter> registrationBean = new FilterRegistrationBean<>();

        registrationBean.setFilter(logEndpointFilter);
        registrationBean.addUrlPatterns("/users/*", "/assets/*", "/tickets/*", "/auth/*", "/ticket-history/*", "/ws/*","/notifications/*");
        registrationBean.setOrder(4);
        return registrationBean;
    }
}
