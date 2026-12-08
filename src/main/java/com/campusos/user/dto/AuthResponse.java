package com.campusos.user.dto;

public record AuthResponse(String accessToken, String tokenType, long expiresIn, UserResponse user) {
}
