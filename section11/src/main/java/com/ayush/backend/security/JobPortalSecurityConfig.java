package com.ayush.backend.security;

import com.ayush.backend.security.filters.JwtValidateFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;
import org.springframework.security.web.util.matcher.RegexRequestMatcher;

import java.util.List;

import static org.springframework.security.config.Customizer.withDefaults;

@Configuration
@EnableWebSecurity
public class JobPortalSecurityConfig {

    private final List<String> publicSwaggerRoutes;
    private final List<String> publicGetRoutes;
    private final List<String> securedPostRoutes;
    private final List<String> publicPostRoutes;
    private final JwtValidateFilter jwtValidateFilter;

    public JobPortalSecurityConfig(@Qualifier("publicSwaggerRoutes") List<String> publicSwaggerRoutes, @Qualifier("publicGetRoutes") List<String> publicGetRoutes, @Qualifier("securedPostRoutes") List<String> securedPostRoutes, @Qualifier("publicPostRoutes") List<String> publicPostRoutes, JwtValidateFilter jwtValidateFilter) {
        this.publicSwaggerRoutes= publicSwaggerRoutes;
        this.publicGetRoutes= publicGetRoutes;
        this.securedPostRoutes= securedPostRoutes;
        this.publicPostRoutes= publicPostRoutes;
        this.jwtValidateFilter= jwtValidateFilter;
    }

    @Bean
    SecurityFilterChain customSecurityFilterChain(HttpSecurity http) {
        return http
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(reqs -> {
                    this.publicSwaggerRoutes.forEach(path -> reqs.requestMatchers(path).permitAll());
                    this.publicGetRoutes.forEach(path -> reqs.requestMatchers(HttpMethod.GET, path).authenticated());
                    this.publicPostRoutes.forEach(path -> reqs.requestMatchers(HttpMethod.POST, path).permitAll());
                    this.securedPostRoutes.forEach(path -> reqs.requestMatchers(HttpMethod.POST, path).authenticated());
                })
                .addFilterBefore(this.jwtValidateFilter, BasicAuthenticationFilter.class)
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(withDefaults())
                .build();
    }

    @Bean
    public UserDetailsService userDetailsService() {
        UserDetails normalUser= User
                .builder()
                .username("user")
                .password("$2a$12$25Th6dPAW2ZWHgnwEEAUtuxzEmHP3Ue3KdFREy7YmhfgDQzJCIwoG") // user@123
                .authorities("read")
                .build();

        UserDetails adminUser= User
                .builder()
                .username("admin")
                .password("$2a$12$.0XfDE5WO2o6eqXq7iazn.R81VlhGaZPXY9vWeauNmgIMZVOfnKVW") // admin@123
                .authorities("admin")
                .build();

        return new InMemoryUserDetailsManager(normalUser, adminUser);
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager() {
        DaoAuthenticationProvider provider= new DaoAuthenticationProvider(userDetailsService());
        provider.setPasswordEncoder(passwordEncoder());
        return new ProviderManager(provider);
    }
}
