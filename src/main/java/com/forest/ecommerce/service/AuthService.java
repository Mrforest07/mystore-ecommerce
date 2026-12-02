package com.forest.ecommerce.service;

import com.forest.ecommerce.dto.RegisterRequest;
import com.forest.ecommerce.entity.User;
import com.forest.ecommerce.entity.Role;
import com.forest.ecommerce.repository.UserRepository;
import com.forest.ecommerce.repository.RoleRepository;

import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Set;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(
            UserRepository userRepository,
            RoleRepository roleRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public String register(RegisterRequest request) {

        // Check whether username already exists
        if (userRepository.findByUsername(request.getUsername()).isPresent()) {
            throw new RuntimeException("Username already exists");
        }

        // Find default USER role
        Role userRole = roleRepository.findByName("ROLE_USER")
                .orElseThrow(() -> new RuntimeException("USER role not found"));

        // Create new user
        User user = new User();

        user.setUsername(request.getUsername());

        // Store encrypted password
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        user.setEnabled(true);

        // Assign USER role
        user.setRoles(Set.of(userRole));

        // Save user in MySQL
        userRepository.save(user);

        return "User registered successfully";


    }
    public void resetPassword(String username, String newPassword) {

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setPassword(passwordEncoder.encode(newPassword));

        userRepository.save(user);
    }
}
