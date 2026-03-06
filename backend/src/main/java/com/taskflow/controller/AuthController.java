package com.taskflow.controller;

import com.taskflow.controller.dto.ForgotPasswordRequest;
import com.taskflow.controller.dto.ResetPasswordRequest;
import com.taskflow.model.User;
import com.taskflow.service.PasswordResetService;
import com.taskflow.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:3000")
public class AuthController {

    private final UserService userService;
    private final PasswordResetService resetService;

    public AuthController(UserService userService, PasswordResetService resetService) {
        this.userService = userService;
        this.resetService = resetService;
    }

    // REGISTER
    @PostMapping("/register")
    public String register(@RequestBody User user) {
        userService.register(user);
        return "✅ User registered successfully!";
    }

    // LOGIN
    @PostMapping("/login")
    public Map<String, String> login(@RequestBody User user) {
        String token = userService.login(user.getEmail(), user.getPassword());
        User existingUser = userService.findByEmail(user.getEmail());

        return Map.of(
                "token", token,
                "role", existingUser.getRole(),
                "email", existingUser.getEmail(),
                "message", "🔑 Login successful!"
        );
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<String> forgot(@RequestBody ForgotPasswordRequest req) {
        resetService.requestReset(req.email);
        return ResponseEntity.ok("If the email exists, a reset link was sent.");
    }

    @PostMapping("/reset-password")
    public ResponseEntity<String> reset(@RequestBody ResetPasswordRequest req) {
        resetService.confirmReset(req.token, req.newPassword);
        return ResponseEntity.ok("Password updated.");
    }
}
