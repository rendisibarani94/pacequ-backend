package com.example.pacequ.api.auth.dto;

import java.time.Instant;

public record UserResponse(
        Long id,
        String email,
        Instant createdAt
) {}
