package com.certimeter.easyadmin_microservice_ticket.config;

import com.certimeter.easyadmin_microservice_ticket.filter.LogEndpointFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
public class FilterConfig {

    private final LogEndpointFilter logEndpointFilter;

    @Bean
    public FilterRegistrationBean<LogEndpointFilter> logEndpointFilterFilterRegistrationBean() {
        FilterRegistrationBean<LogEndpointFilter> registrationBean = new FilterRegistrationBean<>();
        registrationBean.setFilter(logEndpointFilter);
        registrationBean.addUrlPatterns("/tickets/*", "/ticket-history/*");
        registrationBean.setOrder(1);
        return registrationBean;
    }
}