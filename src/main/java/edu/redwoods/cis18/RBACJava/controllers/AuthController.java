package edu.redwoods.cis18.RBACJava.controllers;

import edu.redwoods.cis18.RBACJava.models.User;
import edu.redwoods.cis18.RBACJava.repositories.UserRepository;
import edu.redwoods.cis18.RBACJava.security.RequiresPermission;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest loginRequest) {
        System.out.println("🔐 Login attempt for user: " + loginRequest.getUsername());
        System.out.println("🔐 Raw password received: " + loginRequest.getPassword());

        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.getUsername(),
                            loginRequest.getPassword()
                    )
            );

            SecurityContextHolder.getContext().setAuthentication(authentication);

            System.out.println("✅ Authentication successful for: " + loginRequest.getUsername());
            // Get user details for response
            User user = userRepository.findByUserUsername(loginRequest.getUsername())
                    .orElseThrow(() -> new RuntimeException("User not found"));

            Map<String, Object> response = new HashMap<>();
            response.put("message", "Login successful");
            response.put("username", user.getUserUsername());
            response.put("userId", user.getUserId());
            response.put("authenticated", true);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            System.out.println("❌ Authentication failed: " + e.getMessage());
            //e.printStackTrace(); // This will show the exact error
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Invalid credentials", "authenticated", false));
        }
    }

    @PostMapping("/register")
    @RequiresPermission("USER_CREATE") // Only users with USER_CREATE can register new users
    public ResponseEntity<?> register(@RequestBody RegisterRequest registerRequest) {
        try {
            // Check if username already exists
            if (userRepository.findByUserUsername(registerRequest.getUsername()).isPresent()) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Username already exists"));
            }

            // Create new user
            User user = new User();
            user.setUserUsername(registerRequest.getUsername());

            // Hash password with salt
            String salt = UUID.randomUUID().toString();
            String hashedPassword = passwordEncoder.encode(registerRequest.getPassword() + salt);

            user.setUserPasswordHash(hashedPassword);
            user.setUserSalt(salt);

            userRepository.save(user);

            return ResponseEntity.ok(Map.of("message", "User registered successfully", "userId", user.getUserId()));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Registration failed: " + e.getMessage()));
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout() {
        SecurityContextHolder.clearContext();
        return ResponseEntity.ok(Map.of("message", "Logout successful", "authenticated", false));
    }

    @GetMapping("/current-user")
    public ResponseEntity<?> getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.ok(Map.of("authenticated", false));
        }

        String username = authentication.getName();
        Optional<User> user = userRepository.findByUserUsername(username);

        if (user.isPresent()) {
            Map<String, Object> userInfo = new HashMap<>();
            userInfo.put("authenticated", true);
            userInfo.put("username", user.get().getUserUsername());
            userInfo.put("userId", user.get().getUserId());
            // Don't expose password hash and salt in response

            return ResponseEntity.ok(userInfo);
        }

        return ResponseEntity.ok(Map.of("authenticated", false));
    }

    // Request DTOs
    public static class LoginRequest {
        private String username;
        private String password;

        // Getters and setters
        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
    }

    public static class RegisterRequest {
        private String username;
        private String password;

        // Getters and setters
        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
    }
}