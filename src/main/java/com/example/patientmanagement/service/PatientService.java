package com.example.patientmanagement.service;

import com.example.patientmanagement.dto.CreatePatientRequest;
import com.example.patientmanagement.dto.PatientResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.UUID;

public interface PatientService {
    PatientResponse addPatient(CreatePatientRequest request);
    List<PatientResponse> searchPatients(String name);
    PatientResponse getPatientById(UUID id);
    Page<PatientResponse> getAllPatients(Pageable pageable);
    void triggerError();
}
