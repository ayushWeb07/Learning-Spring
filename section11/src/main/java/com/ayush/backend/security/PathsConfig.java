package com.ayush.backend.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class PathsConfig {

    @Bean(name = "publicSwaggerRoutes")
    public List<String> publicSwaggerRoutes() {
        return List.of("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**");
    }

    @Bean(name = "publicGetRoutes")
    public List<String> publicGetRoutes() {
        return List.of("/api/companies/**", "/api/jobs/**", "/api/contacts/**");
    }

    @Bean(name = "publicPostRoutes")
    public List<String> publicPostRoutes() {
        return List.of("/api/auth/**");
    }

    @Bean(name = "securedPostRoutes")
    public List<String> securedPostRoutes() {
        return List.of("/api/companies", "/api/jobs", "/api/contacts");
    }
}
