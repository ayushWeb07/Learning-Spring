package com.ayush.backend.security;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.util.matcher.RegexRequestMatcher;

import java.util.List;

import static org.springframework.security.config.Customizer.withDefaults;

@Configuration
@EnableWebSecurity
public class JobPortalSecurityConfig {

    private final List<String> publicSwaggerRoutes;
    private final List<String> publicGetRoutes;
    private final List<String> securedPostRoutes;

    public JobPortalSecurityConfig(@Qualifier("publicSwaggerRoutes") List<String> publicSwaggerRoutes, @Qualifier("publicGetRoutes") List<String> publicGetRoutes, @Qualifier("securedPostRoutes") List<String> securedPostRoutes) {
        this.publicSwaggerRoutes= publicSwaggerRoutes;
        this.publicGetRoutes= publicGetRoutes;
        this.securedPostRoutes= securedPostRoutes;
    }

    @Bean
    SecurityFilterChain customSecurityFilterChain(HttpSecurity http) {
        return http
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(reqs -> {
                            this.publicSwaggerRoutes.forEach(path -> reqs.requestMatchers(path).permitAll());
                            this.publicGetRoutes.forEach(path -> reqs.requestMatchers(HttpMethod.GET, path).permitAll());
                            this.securedPostRoutes.forEach(path -> reqs.requestMatchers(HttpMethod.POST, path).authenticated());
                })
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(withDefaults())
                .build();
    }
}
