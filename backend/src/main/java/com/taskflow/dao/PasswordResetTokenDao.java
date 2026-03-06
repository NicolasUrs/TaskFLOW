package com.taskflow.dao;

import com.taskflow.model.PasswordResetTokenRecord;

import java.time.LocalDateTime;
import java.util.Optional;

public interface PasswordResetTokenDao {
    void create(String email, String token, LocalDateTime expiresAt);
    Optional<PasswordResetTokenRecord> findValid(String token);
    void markUsed(String token);
}
