package com.example.busloc8.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoginResponse {
    private String token;
    private String username;
    private Integer userType;
    private Long userId;
    private String fullName;
    private String assignedBusNumber;
    private String message;
}
