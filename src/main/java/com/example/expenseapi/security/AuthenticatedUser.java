package com.example.expenseapi.security;

public record AuthenticatedUser(Long userId, String email, String fullName, String sessionTokenHash) {
}
