package com.example.airtable.config;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class AirtableConfig {

    @Value("${airtable.api-token}")
    private String apiToken;

    @Value("${airtable.base-id}")
    private String baseId;

    @Bean
    public WebClient taskClient() {
        return WebClient.builder()
                .baseUrl("https://api.airtable.com/v0/" + baseId + "/Tasks")
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + apiToken)
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .build();
    }

    @Bean
    public WebClient customerClient() {
        return WebClient.builder()
                .baseUrl("https://api.airtable.com/v0/" + baseId + "/Customers")
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + apiToken)
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .build();
    }
}
