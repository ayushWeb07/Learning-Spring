package com.ayush.backend.auth.controllers;

import com.ayush.backend.auth.dtos.LoginRequestDto;
import com.ayush.backend.auth.dtos.LoginResponseDto;
import com.ayush.backend.auth.services.JwtService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDto> loginUser(@RequestBody @Valid LoginRequestDto loginRequestDto) {

        try {
            // authenticate the credentials
            Authentication authenticationResult = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                    loginRequestDto.username(),
                    loginRequestDto.password()
                )
            );

            // generate jwt
            String jwtToken= this.jwtService.generateToken(authenticationResult);

            // send out the response
            LoginResponseDto loginResponseDto= new LoginResponseDto(jwtToken, "Successfully logged in the user");

            return ResponseEntity
                    .status(HttpStatus.OK)
                    .body(loginResponseDto);
        }

        catch (BadCredentialsException exception) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(
                        new LoginResponseDto(null, "Invalid credentials has been provided!")
                    );
        }

        catch (AuthenticationException exception) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(
                        new LoginResponseDto(null, "Authentication failed!")
                    );
        }

        catch (Exception exception) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(
                        new LoginResponseDto(null, "Something went wrong while authentication!")
                    );
        }
    }

}
