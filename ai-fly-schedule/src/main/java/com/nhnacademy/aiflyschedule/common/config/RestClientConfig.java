package com.nhnacademy.aiflyschedule.common.config;

import com.nhnacademy.aiflyschedule.common.properties.ApiProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
@RequiredArgsConstructor
public class RestClientConfig {

    private final ApiProperties apiProperties;

    @Bean
    public RestClient restClient() {
        return RestClient.builder()
                .defaultHeader("Accept", "application/json")
                .baseUrl(apiProperties.getUrl())
                .build();
    }
}
