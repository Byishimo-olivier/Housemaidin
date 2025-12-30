package com.example.maidrecruiting.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class CreateContractRequest {
    @NotNull
    private Integer jobId;

    @NotNull
    private Integer maidId;

    @NotBlank
    private String title;

    private String description;

    @NotNull
    private LocalDateTime startDate;

    private LocalDateTime endDate;

    @NotNull
    private BigDecimal salary;

    private String salaryType;

    private String terms;
}
