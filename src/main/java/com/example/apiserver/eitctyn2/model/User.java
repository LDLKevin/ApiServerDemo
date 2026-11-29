package com.example.apiserver.eitctyn2.model;

import java.time.LocalDateTime;

public record User(Long id, String email, String name, String role, String status, LocalDateTime createdAt) {
}
