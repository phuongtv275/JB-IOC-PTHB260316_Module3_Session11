package com.example.patientmanagement.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreatePatientRequest(
    @NotBlank(message = "Patient name is required")
    String name,

    @NotNull(message = "Age is required")
    @Min(value = 0, message = "Age must be greater than or equal to 0")
    @Max(value = 200, message = "Age must be less than or equal to 200")
    Integer age,

    @NotBlank(message = "Gender is required")
    String gender,

    String medicalCondition
) {}
