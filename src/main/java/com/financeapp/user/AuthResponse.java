package com.financeapp.user;

import java.util.UUID;

public record AuthResponse(
        UUID id,
        String name,
        String email,
        String token
) {
    public AuthResponse(User user, String token) {
        this(user.getId(), user.getName(), user.getEmail(), token);
    }
}