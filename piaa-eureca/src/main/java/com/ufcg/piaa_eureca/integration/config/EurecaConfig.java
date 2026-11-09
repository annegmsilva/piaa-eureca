package com.ufcg.piaa_eureca.integration.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class EurecaConfig {

    @Bean
    public RestClient eurecaRestClient() {
        return RestClient.builder().build();
    }
}