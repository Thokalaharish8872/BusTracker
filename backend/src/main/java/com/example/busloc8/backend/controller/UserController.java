package com.example.busloc8.backend.controller;

import com.example.busloc8.backend.dto.UserDto;
import com.example.busloc8.backend.model.User;
import com.example.busloc8.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserRepository userRepository;

    @GetMapping
    public ResponseEntity<List<UserDto>> getUsers(@RequestParam(required = false) Integer userType) {
        List<User> users = (userType != null)
                ? userRepository.findByUserType(userType)
                : userRepository.findAll();

        List<UserDto> result = users.stream()
                .map(this::toDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(result);
    }

    @GetMapping("/by-email")
    public ResponseEntity<UserDto> getUserByEmail(@RequestParam String email) {
        if (email == null || email.trim().isEmpty()) {
            return ResponseEntity.badRequest().build();
        }
        return userRepository.findByEmail(email.trim().toLowerCase())
                .map(u -> ResponseEntity.ok(toDto(u)))
                .orElse(ResponseEntity.notFound().build());
    }


    @PostMapping
    public ResponseEntity<?> createUser(@RequestBody UserDto dto) {
        if (dto.getEmail() == null || dto.getEmail().trim().isEmpty()
                || dto.getPassword() == null || dto.getPassword().trim().isEmpty()) {
            return ResponseEntity.badRequest().body("Email and password are required");
        }
        String email = dto.getEmail().trim().toLowerCase();
        if (userRepository.existsByEmail(email)) {
            return ResponseEntity.badRequest().body("User with this email already exists");
        }

        User user = User.builder()
                .email(email)
                .password(dto.getPassword().trim())
                .fullName(dto.getFullName() != null && !dto.getFullName().trim().isEmpty()
                        ? dto.getFullName().trim() : email.split("@")[0])
                .phone(dto.getPhone() != null ? dto.getPhone().trim() : "")
                .userType(dto.getUserType() != null ? dto.getUserType() : 1)
                .assignedBusNumber(dto.getAssignedBusNumber() != null ? dto.getAssignedBusNumber().trim() : "")
                .build();

        return ResponseEntity.status(HttpStatus.CREATED).body(toDto(userRepository.save(user)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateUser(@PathVariable Long id, @RequestBody UserDto dto) {
        return userRepository.findById(id).map(user -> {
            if (dto.getFullName() != null && !dto.getFullName().trim().isEmpty()) {
                user.setFullName(dto.getFullName().trim());
            }
            if (dto.getPhone() != null) {
                user.setPhone(dto.getPhone().trim());
            }
            if (dto.getAssignedBusNumber() != null) {
                user.setAssignedBusNumber(dto.getAssignedBusNumber().trim());
            }
            if (dto.getPassword() != null && !dto.getPassword().trim().isEmpty()) {
                user.setPassword(dto.getPassword().trim());
            }
            if (dto.getUserType() != null) {
                user.setUserType(dto.getUserType());
            }
            return ResponseEntity.ok(toDto(userRepository.save(user)));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        if (!userRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        userRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    private UserDto toDto(User user) {
        return UserDto.builder()
                .id(user.getId())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .phone(user.getPhone())
                .userType(user.getUserType())
                .assignedBusNumber(user.getAssignedBusNumber())
                .build();
    }
}
