package com.example.maidrecruiting.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class CreateJobRequest {
    @NotBlank
    private String title;

    @NotBlank
    private String description;

    private String requirements; // JSON string
    private BigDecimal salaryMin;
    private BigDecimal salaryMax;
    private String salaryType;
    @NotBlank
    private String location;
    private String city;
    private String country;
    private String jobType;
    private Integer experienceRequired = 0;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private String status;
}
