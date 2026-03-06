package com.taskflow.dao;

import com.taskflow.model.PasswordResetTokenRecord;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class JdbcPasswordResetTokenDao implements PasswordResetTokenDao {

    private final JdbcTemplate jdbc;

    public JdbcPasswordResetTokenDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void create(String email, String token, LocalDateTime expiresAt) {
        jdbc.update("""
            INSERT INTO password_reset_tokens(email, token, expires_at, used)
            VALUES (?, ?, ?, FALSE)
        """, email, token, Timestamp.valueOf(expiresAt));
    }

    @Override
    public Optional<PasswordResetTokenRecord> findValid(String token) {
        List<PasswordResetTokenRecord> r = jdbc.query("""
            SELECT email, token, expires_at, used
            FROM password_reset_tokens
            WHERE token = ?
              AND used = FALSE
              AND expires_at > NOW()
        """, (rs, rowNum) -> new PasswordResetTokenRecord(
                rs.getString("email"),
                rs.getString("token"),
                rs.getTimestamp("expires_at").toLocalDateTime(),
                rs.getBoolean("used")
        ), token);

        return r.isEmpty() ? Optional.empty() : Optional.of(r.get(0));
    }

    @Override
    public void markUsed(String token) {
        jdbc.update("UPDATE password_reset_tokens SET used = TRUE WHERE token = ?", token);
    }
}

