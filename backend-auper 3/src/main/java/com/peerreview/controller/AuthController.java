package com.peerreview.controller;

import com.peerreview.dto.AuthResponse;
import com.peerreview.dto.LoginRequest;
import com.peerreview.entity.User;
import com.peerreview.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest request) {
        Optional<User> userOpt = userRepository.findByEmail(request.getIdentifier());
        if (userOpt.isEmpty()) {
            userOpt = userRepository.findByUsername(request.getIdentifier());
        }

        if (userOpt.isPresent() && userOpt.get().getPassword().equals(request.getPassword())) {
            return ResponseEntity.ok(new AuthResponse(userOpt.get(), null));
        }

        return ResponseEntity.status(401).body(new AuthResponse(null, "Invalid credentials"));
    }

    @PostMapping("/signup")
    public ResponseEntity<?> signup(@RequestBody User user) {
        try {
            System.out.println("Signup request for: " + user.getEmail());
            if (userRepository.existsByEmail(user.getEmail())) {
                return ResponseEntity.badRequest().body(new AuthResponse(null, "Email already exists"));
            }
            if (user.getUsername() != null && !user.getUsername().isEmpty() && userRepository.existsByUsername(user.getUsername())) {
                return ResponseEntity.badRequest().body(new AuthResponse(null, "Username already exists"));
            }

            User savedUser = userRepository.save(user);
            System.out.println("User saved successfully: " + savedUser.getId());
            return ResponseEntity.ok(new AuthResponse(savedUser, null));
        } catch (Throwable t) {
            t.printStackTrace();
            return ResponseEntity.status(500).body(new AuthResponse(null, "Backend Error: " + t.getMessage()));
        }
    }

    @GetMapping("/users")
    public ResponseEntity<?> getAllUsers() {
        try {
            return ResponseEntity.ok(userRepository.findAll());
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Database Error: " + e.getMessage());
        }
    }

    @PutMapping("/users/{id}")
    public ResponseEntity<?> updateUser(@PathVariable String id, @RequestBody User userDetails) {
        try {
            Optional<User> userOpt = userRepository.findById(id);
            if (userOpt.isEmpty()) return ResponseEntity.notFound().build();
            
            User user = userOpt.get();
            user.setFullName(userDetails.getFullName());
            user.setEmail(userDetails.getEmail());
            user.setUsername(userDetails.getUsername());
            user.setSubjectIds(userDetails.getSubjectIds());
            if (userDetails.getSection() != null) user.setSection(userDetails.getSection());
            if (userDetails.getEmployeeNumber() != null) user.setEmployeeNumber(userDetails.getEmployeeNumber());
            if (userDetails.getRegisterNumber() != null) user.setRegisterNumber(userDetails.getRegisterNumber());
            
            return ResponseEntity.ok(userRepository.save(user));
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Update Error: " + e.getMessage());
        }
    }
}
