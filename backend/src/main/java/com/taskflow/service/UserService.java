package com.taskflow.service;

import com.taskflow.exceptions.NotFoundException;
import com.taskflow.model.User;
import com.taskflow.security.JwtUtils;
import com.taskflow.storage.UserStorage;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    @Autowired
    private UserStorage userStorage;

    private List<User> users;

    @Autowired
    @Lazy
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private AppointmentService appointmentService;

    @PostConstruct
    public void init() {
        this.users = userStorage.loadUsers();
    }

    //  REGISTER
    public void register(User user) {

        if (user == null)
            throw new IllegalArgumentException("User object cannot be null!");

        // Trim fields
        if (user.getEmail() != null) user.setEmail(user.getEmail().trim());
        if (user.getName() != null) user.setName(user.getName().trim());

        // NAME VAL.
        if (user.getName() == null || user.getName().isBlank())
            throw new IllegalArgumentException("Name cannot be empty!");

        // EMAIL VALIDATION (via regex)
        if (user.getEmail() == null ||
                !user.getEmail().matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$"))
            throw new IllegalArgumentException("Invalid email format!");

        // DUPLICATE EMAIL CHECK
        if (users.stream().anyMatch(u -> u.getEmail().equalsIgnoreCase(user.getEmail())))
            throw new IllegalArgumentException("Email already registered!");

        // PASSWORD VAL.
        if (user.getPassword() == null || user.getPassword().length() < 6)
            throw new IllegalArgumentException("Password too short!");

        if (user.getPassword().contains(" "))
            throw new IllegalArgumentException("Password cannot contain spaces!");

        // ROLE VAL.
        if (user.getRole() == null || user.getRole().isBlank())
            user.setRole("USER");

        if (!user.getRole().equals("USER") && !user.getRole().equals("ADMIN"))
            throw new IllegalArgumentException("Invalid role!");

        // USER ID
        user.setId(users.size() + 1);

        // ENCODE PASSWORD
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        // SAVE USER
        users.add(user);
        userStorage.saveUsers(users);

        System.out.println("✅ Registered user: " + user.getEmail());
    }

    //  LOGIN
    public String login(String email, String password) {

        if (email == null || email.isBlank())
            throw new IllegalArgumentException("Email required!");

        if (password == null || password.isBlank())
            throw new IllegalArgumentException("Password required!");

        User existing = users.stream()
                .filter(u -> u.getEmail().equalsIgnoreCase(email))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("User not found."));

        if (!passwordEncoder.matches(password, existing.getPassword()))
            throw new RuntimeException("Invalid password.");

        System.out.println("🔑 Login successful for " + email);
        return jwtUtils.generateToken(existing.getEmail());
    }

    //  DELETE USER
    public boolean deleteUser(String email, String requestedBy, String role) {

        Optional<User> target = users.stream()
                .filter(u -> u.getEmail().equalsIgnoreCase(email))
                .findFirst();

        if (target.isEmpty())
            throw new NotFoundException("User with email " + email + " not found.");

        boolean isAdmin = "ADMIN".equalsIgnoreCase(role);
        boolean isSelf = requestedBy.equalsIgnoreCase(email);

        if (!isAdmin && !isSelf)
            throw new SecurityException("You are not allowed to delete this user.");

        users.remove(target.get());
        userStorage.saveUsers(users);

        appointmentService.deleteAppointmentsByUser(email);

        System.out.println("🗑️ User " + email + " deleted by " + requestedBy);
        return true;
    }

    // FIND USER
    public User findByEmail(String email) {
        return users.stream()
                .filter(u -> u.getEmail().equalsIgnoreCase(email))
                .findFirst()
                .orElse(null);
    }

    // LIST ALL USERS
    public List<User> getAllUsers() {
        return users;
    }

    // RELOAD FILE
    public void reloadfromFile() {
        this.users = userStorage.loadUsers();
        System.out.println("🔄 Users reloaded from file.");
    }
}
