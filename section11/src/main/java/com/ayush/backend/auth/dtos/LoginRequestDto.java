package com.ayush.backend.auth.dtos;

public record LoginRequestDto(
        String username,
        String password
) { }
