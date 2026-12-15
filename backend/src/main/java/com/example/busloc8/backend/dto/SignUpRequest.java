package com.example.busloc8.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SignUpRequest {
    private String email;
    private String password;
    private String fullName;
    private String phone;
    // 1 = STUDENT, 2 = DRIVER, 3 = ADMIN (default: 1)
    private Integer userType;
    private String assignedBusNumber;
}
