package com.ayush.backend.security.filters;

import com.ayush.backend.auth.services.JwtService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
@RequiredArgsConstructor
public class JwtValidateFilter extends OncePerRequestFilter {
    private final JwtService jwtService;
    private final String BEARER_PREFIX= "Bearer ";

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {

        // get the header
        String authHeader= request.getHeader(HttpHeaders.AUTHORIZATION);

        if (authHeader == null || !authHeader.startsWith(BEARER_PREFIX)) {
            filterChain.doFilter(request, response);
            return;
        }

        // fetch the token
        String token= authHeader.substring(this.BEARER_PREFIX.length());

        try {
            // get the parsed payload
            Claims claims = this.jwtService.parseClaims(token);

            // fetch the username and authorities from the payload
            String username= claims.get("username").toString();
            List<String> authoritiesList= claims.get("authorities", List.class);

            List<SimpleGrantedAuthority> authorities= authoritiesList.stream()
                    .map(SimpleGrantedAuthority::new)
                    .toList();

            // create the token authentication and set inside the spring context
           Authentication authentication = new UsernamePasswordAuthenticationToken(username, null, authorities);

           SecurityContextHolder.getContext().setAuthentication(authentication);
        }

        catch (JwtException | IllegalArgumentException exception) {
            SecurityContextHolder.clearContext();
        }

        filterChain.doFilter(request, response);
    }
}
