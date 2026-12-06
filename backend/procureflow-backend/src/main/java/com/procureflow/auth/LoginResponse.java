package com.procureflow.auth;

public record LoginResponse(String token, String fullName, String role) {
}