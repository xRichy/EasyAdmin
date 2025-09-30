package com.certimeter.easyadmin_microservice_bff.filter;


import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class LogEndpointFilter extends OncePerRequestFilter {
    private static final Logger LOGGER = LoggerFactory.getLogger(LogEndpointFilter.class);

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String endpoint = request.getRequestURI();
        String method = request.getMethod();

        String queryString = request.getQueryString();
        String queryParams = queryString != null ? "?" + queryString : "";

        LOGGER.info("--------- START - {} {}{} ------", method, endpoint, queryParams);
        LOGGER.info("- endpoint: {}", endpoint);
        LOGGER.info("- method: {}", method);
        LOGGER.info("- querystring: {}", getFormattedParams(queryString,request));

        // metodo per far eseguire la richiesta
        filterChain.doFilter(request, response);

        LOGGER.info("- response status: {}", response.getStatus());
        LOGGER.info("--------- END - " + method + " ------");
    }

    private String getFormattedParams(String queryString,HttpServletRequest request){
        String formattedParams = "[]";
        if (queryString != null) {
            Map<String, String[]> paramMap = request.getParameterMap();
            formattedParams = paramMap.entrySet().stream()
                    .map(entry -> "\"" + entry.getKey() + "\":" + "\"" + String.join(",", entry.getValue()) + "\"")
                    .collect(Collectors.joining(", ", "[", "]"));
        }
        return formattedParams;
    }
}