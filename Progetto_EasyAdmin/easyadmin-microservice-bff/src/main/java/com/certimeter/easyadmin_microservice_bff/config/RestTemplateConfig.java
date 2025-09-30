package com.certimeter.easyadmin_microservice_bff.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;

@Configuration
public class RestTemplateConfig {

    @Value("${usermicroservice.url}")
    private String userMicroserviceUrl;

    @Value("${assetmicroservice.url}")
    private String assetMicroserviceUrl;

    @Value("${ticketmicroservice.url}")
    private String ticketMicroserviceUrl;

    @Value("${config.timeoutconnection}")
    private Long TIMEOUT_CONNECTION_SECONDS;

    @Value("${config.timeoutread}")
    private Long TIMEOUT_READ_SECONDS;

    @Bean
    public RestTemplate restTemplateUserMicroservice(RestTemplateBuilder builder){
        return builder
                .rootUri(userMicroserviceUrl)
                .connectTimeout(Duration.ofSeconds(TIMEOUT_CONNECTION_SECONDS))
                .readTimeout(Duration.ofSeconds(TIMEOUT_READ_SECONDS))
                .build();
    }

    @Bean
    public RestTemplate restTemplateAssetMicroservice(RestTemplateBuilder builder){
        return builder
                .rootUri(assetMicroserviceUrl)
                .connectTimeout(Duration.ofSeconds(TIMEOUT_CONNECTION_SECONDS))
                .readTimeout(Duration.ofSeconds(TIMEOUT_READ_SECONDS))
                .build();
    }

    @Bean
    public RestTemplate restTemplateTicketMicroservice(RestTemplateBuilder builder){
        return builder
                .rootUri(ticketMicroserviceUrl)
                .connectTimeout(Duration.ofSeconds(TIMEOUT_CONNECTION_SECONDS))
                .readTimeout(Duration.ofSeconds(TIMEOUT_READ_SECONDS))
                .build();
    }


}
