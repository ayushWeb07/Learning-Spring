package com.ayush.backend.auth.controllers;

import com.ayush.backend.auth.dtos.LoginRequestDto;
import com.ayush.backend.auth.dtos.LoginResponseDto;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDto> loginUser(@RequestBody @Valid LoginRequestDto loginRequestDto) {
        LoginResponseDto loginResponseDto= new LoginResponseDto("jwt", "Successfully logged in the user");

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(loginResponseDto);
    }

}
