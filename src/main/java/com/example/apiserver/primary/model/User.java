package com.example.apiserver.primary.model;

import java.time.LocalDateTime;

public record User(Long id, String email, String name, String role, String status, LocalDateTime createdAt) {
}
