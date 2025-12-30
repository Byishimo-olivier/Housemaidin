package com.example.maidrecruiting.dto;

import com.example.maidrecruiting.domain.enums.UserType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class RegisterRequest {
    @Email
    @NotBlank
    private String email;

    @NotBlank
    private String password;

    // Optional: EMPLOYER or MAID
    private UserType userType;
}
