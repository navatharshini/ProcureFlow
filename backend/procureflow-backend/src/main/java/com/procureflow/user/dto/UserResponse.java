package com.procureflow.user.dto;

import com.procureflow.user.User;

/** What the API sends back. The password hash is never included. */
public record UserResponse(Long id, String fullName, String email, String role, String managerName) {

    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole().name(),
                user.getManager() == null ? null : user.getManager().getFullName());
    }
}