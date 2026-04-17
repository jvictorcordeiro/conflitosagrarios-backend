package com.bcccoworking.conflitosagrarios.dto;

public record AuthResponse(
        String accessToken,
        String refreshToken,
        String tipo
) {}
