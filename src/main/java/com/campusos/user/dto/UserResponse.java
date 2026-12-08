package com.campusos.user.dto;

import com.campusos.user.entity.UserEntity;

public record UserResponse(Long id, String email, String displayName, String role) {
    public static UserResponse from(UserEntity user) {
        return new UserResponse(user.getId(), user.getEmail(), user.getDisplayName(), user.getRole());
    }
}
