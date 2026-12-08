package com.ayush.backend.auth.dtos;

public record LoginResponseDto(
        String jwtToken,
        String message
) { }
