package com.reliaquest.api.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

/** Configuration for the REST client used to communicate with the mock server. */
@Configuration
public class RestClientConfig {

    @Value("${mock-server.base-url:http://localhost:8112}")
    private String mockServerBaseUrl;

    @Bean
    public RestClient restClient() {
        return RestClient.builder().baseUrl(mockServerBaseUrl).build();
    }
}
