package com.taskflow.model;

import java.time.LocalDateTime;

public record PasswordResetTokenRecord(
        String email,
        String token,
        LocalDateTime expiresAt,
        boolean used
) {}
