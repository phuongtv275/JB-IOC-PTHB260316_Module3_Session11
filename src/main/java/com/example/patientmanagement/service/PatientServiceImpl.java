package com.example.patientmanagement.service;

import com.example.patientmanagement.dto.CreatePatientRequest;
import com.example.patientmanagement.dto.PatientResponse;
import com.example.patientmanagement.exception.ResourceNotFoundException;
import com.example.patientmanagement.model.Patient;
import com.example.patientmanagement.repository.PatientRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class PatientServiceImpl implements PatientService {

    private final PatientRepository patientRepository;

    @Override
    @Transactional
    public PatientResponse addPatient(CreatePatientRequest request) {
        log.info("Received request to add patient with name: {}", request.name());
        log.trace("Patient request details: age={}, gender={}, condition={}",
                request.age(), request.gender(), request.medicalCondition());

        if (request.age() != null && request.age() > 120) {
            log.warn("Patient age is abnormally high: {} years old for patient {}", request.age(), request.name());
        }

        Patient patient = Patient.create(
                request.name(),
                request.age(),
                request.gender(),
                request.medicalCondition()
        );

        Patient saved = patientRepository.save(patient);
        log.trace("Successfully saved patient with ID: {}", saved.getId());
        return PatientResponse.from(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PatientResponse> searchPatients(String name) {
        log.trace("Searching patients with keyword: {}", name);
        List<Patient> patients = patientRepository.findByNameContainingIgnoreCase(name);
        log.trace("Found {} patients matching search query '{}'", patients.size(), name);
        return patients.stream().map(PatientResponse::from).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PatientResponse getPatientById(UUID id) {
        log.trace("Fetching patient details for ID: {}", id);
        Patient patient = patientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found with id: " + id));
        return PatientResponse.from(patient);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PatientResponse> getAllPatients(Pageable pageable) {
        log.trace("Retrieving paginated list of patients. Page: {}, Size: {}", pageable.getPageNumber(), pageable.getPageSize());
        return patientRepository.findAll(pageable).map(PatientResponse::from);
    }

    @Override
    public void triggerError() {
        log.trace("Triggering intentional runtime error for logging demonstration");
        throw new ArithmeticException("Test division by zero: system error simulation");
    }
}
