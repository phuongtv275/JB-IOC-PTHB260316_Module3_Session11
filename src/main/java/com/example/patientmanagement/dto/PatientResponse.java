package com.example.patientmanagement.dto;

import com.example.patientmanagement.model.Patient;

import java.time.Instant;
import java.util.UUID;

public record PatientResponse(
    UUID id,
    String name,
    Integer age,
    String gender,
    String medicalCondition,
    Instant createdAt
) {
    public static PatientResponse from(Patient patient) {
        return new PatientResponse(
            patient.getId(),
            patient.getName(),
            patient.getAge(),
            patient.getGender(),
            patient.getMedicalCondition(),
            patient.getCreatedAt()
        );
    }
}
