package com.taskflow.service;

import com.taskflow.dao.PasswordResetTokenDao;
import com.taskflow.dao.UserDao;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class PasswordResetService {

    private final UserDao userDao;
    private final PasswordResetTokenDao tokenDao;
    private final JavaMailSender mailSender;
    private final PasswordEncoder passwordEncoder;

    @Value("${taskflow.mail.from}")
    private String from;

    public PasswordResetService(UserDao userDao,
                                PasswordResetTokenDao tokenDao,
                                JavaMailSender mailSender,
                                PasswordEncoder passwordEncoder) {
        this.userDao = userDao;
        this.tokenDao = tokenDao;
        this.mailSender = mailSender;
        this.passwordEncoder = passwordEncoder;
    }

    public void requestReset(String email) {
        if (email == null || email.isBlank())
            throw new IllegalArgumentException("Email required");

        if (userDao.findByEmail(email).isEmpty()) return;

        String token = UUID.randomUUID().toString();
        LocalDateTime expires = LocalDateTime.now().plusMinutes(30);
        tokenDao.create(email, token, expires);

        String link = "http://localhost:3000/reset-password?token=" + token;

        SimpleMailMessage msg = new SimpleMailMessage();
        msg.setFrom(from);
        msg.setTo(email);
        msg.setSubject("TaskFlow password reset");
        msg.setText("Use this link to reset your password (valid 30 minutes):\n" + link);

        mailSender.send(msg);
    }

    public void confirmReset(String token, String newPassword) {
        if (token == null || token.isBlank())
            throw new IllegalArgumentException("Token required");

        if (newPassword == null || newPassword.isBlank() || newPassword.length() < 6 || newPassword.contains(" "))
            throw new IllegalArgumentException("Invalid password");

        var rec = tokenDao.findValid(token)
                .orElseThrow(() -> new IllegalArgumentException("Invalid/expired token"));

        String encoded = passwordEncoder.encode(newPassword);

        boolean ok = userDao.updatePasswordByEmail(rec.email(), encoded);
        if (!ok) throw new IllegalStateException("User not found");

        tokenDao.markUsed(token);
    }
}
