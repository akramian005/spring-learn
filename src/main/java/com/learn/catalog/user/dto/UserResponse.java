package com.learn.catalog.user.dto;

import com.learn.catalog.user.Role;
import com.learn.catalog.user.User;

import java.time.Instant;

// Пароля (даже хеша) здесь нет и быть не должно
public record UserResponse(
        Long id,
        String username,
        Role role,
        Instant createdAt
) {

    public static UserResponse from(User user) {
        return new UserResponse(user.getId(), user.getUsername(), user.getRole(), user.getCreatedAt());
    }
}
