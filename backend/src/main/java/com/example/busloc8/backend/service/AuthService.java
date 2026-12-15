package com.example.busloc8.backend.service;

import com.example.busloc8.backend.dto.LoginRequest;
import com.example.busloc8.backend.dto.LoginResponse;
import com.example.busloc8.backend.dto.SignUpRequest;
import com.example.busloc8.backend.model.User;
import com.example.busloc8.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;

    public LoginResponse login(LoginRequest request) {
        if (request.getEmail() == null || request.getPassword() == null) {
            throw new IllegalArgumentException("Email and password cannot be empty");
        }

        Optional<User> optionalUser = userRepository.findByEmail(request.getEmail().trim().toLowerCase());
        if (optionalUser.isEmpty() || !optionalUser.get().getPassword().equals(request.getPassword().trim())) {
            throw new IllegalArgumentException("Invalid email or password");
        }

        User user = optionalUser.get();
        String token = UUID.randomUUID().toString();

        return LoginResponse.builder()
                .token(token)
                .username(user.getEmail())
                .userType(user.getUserType())
                .userId(user.getId())
                .fullName(user.getFullName())
                .assignedBusNumber(user.getAssignedBusNumber())
                .message("Login successful")
                .build();
    }

    public LoginResponse register(SignUpRequest request) {
        if (request.getEmail() == null || request.getPassword() == null) {
            throw new IllegalArgumentException("Email and password are required");
        }

        String email = request.getEmail().trim().toLowerCase();
        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("User with this email already exists");
        }

        int role = (request.getUserType() != null) ? request.getUserType() : 1; // 1 = student default

        User user = User.builder()
                .email(email)
                .password(request.getPassword().trim())
                .fullName(request.getFullName() != null ? request.getFullName().trim() : email.split("@")[0])
                .phone(request.getPhone())
                .userType(role)
                .assignedBusNumber(request.getAssignedBusNumber())
                .build();

        user = userRepository.save(user);

        return LoginResponse.builder()
                .token(UUID.randomUUID().toString())
                .username(user.getEmail())
                .userType(user.getUserType())
                .userId(user.getId())
                .fullName(user.getFullName())
                .assignedBusNumber(user.getAssignedBusNumber())
                .message("Registration successful")
                .build();
    }
}
