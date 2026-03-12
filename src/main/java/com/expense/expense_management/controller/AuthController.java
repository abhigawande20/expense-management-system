package com.expense.expense_management.controller;

import lombok.RequiredArgsConstructor;
import java.util.Map;
import java.util.UUID;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import com.expense.expense_management.model.User;
import com.expense.expense_management.repository.UserRepository;
import com.expense.expense_management.security.JwtUtil;
import com.expense.expense_management.dto.LoginRequest;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@CrossOrigin
public class AuthController {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    // ================= REGISTER =================
    @PostMapping("/register")
    public User register(@RequestBody User user) {

        // Prevent duplicate email
        if (userRepository.findByEmail(user.getEmail()).isPresent()) {
            throw new RuntimeException("Email already registered");
        }

        // Default role
        if (user.getRole() == null) {
            user.setRole("USER");
        }

        // Encrypt password
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        // If admin create new company
        if ("ADMIN".equalsIgnoreCase(user.getRole())) {
            user.setCompanyId(UUID.randomUUID().toString());
        }

        return userRepository.save(user);
    }

    // ================= LOGIN =================
    @PostMapping("/login")
    public Map<String, String> login(@RequestBody LoginRequest request) {

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Validate password
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("Invalid password");
        }

        // Generate JWT token
        String token = jwtUtil.generateToken(user.getEmail(), user.getRole());

        return Map.of(
                "token", token,
                "role", user.getRole(),
                "companyId", user.getCompanyId()
        );
    }
}