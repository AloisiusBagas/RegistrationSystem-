package com.example.projectservice.service;

import com.example.projectservice.model.User;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class UserService {

    // In-memory storage: email -> User (with hashed password)
    private final Map<String, User> userStore = new HashMap<>();
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    /**
     * Register a new user.
     * - Checks if the email is already registered.
     * - Encrypts the password using BCrypt before storing.
     */
    public String register(String email, String password) {
        if (email == null || !email.matches("^[\\w.+\\-]+@[\\w\\-]+\\.[a-zA-Z]{2,}$")) {
            return "Invalid email format.";
        }
        if (userStore.containsKey(email)) {
            return "Email already registered.";
        }
        String hashedPassword = passwordEncoder.encode(password);
        User user = new User(email, hashedPassword);
        userStore.put(email, user);

        return "User registered successfully.";
    }

    /**
     * Login with email and password.
     * - Validates that the email exists.
     * - Verifies the raw password against the stored BCrypt hash.
     */
    public String login(String email, String password) {
        User user = userStore.get(email);

        if (user == null) {
            return "Invalid email or password.";
        }

        if (passwordEncoder.matches(password, user.getPassword())) {
            return "Login successful";
        } else {
            return "Invalid email or password.";
        }
    }
}
