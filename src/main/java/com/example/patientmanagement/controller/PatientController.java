package com.example.patientmanagement.controller;

import com.example.patientmanagement.dto.CreatePatientRequest;
import com.example.patientmanagement.dto.PatientResponse;
import com.example.patientmanagement.dto.response.ApiResponse;
import com.example.patientmanagement.service.PatientService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/v1/patients")
@RequiredArgsConstructor
public class PatientController {

    private final PatientService patientService;

    @PostMapping
    public ResponseEntity<ApiResponse<PatientResponse>> addPatient(@Valid @RequestBody CreatePatientRequest request) {
        log.info("PatientController: Received request to add patient with name: {}", request.name());

        PatientResponse response = patientService.addPatient(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(response));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<PatientResponse>>> searchPatients(@RequestParam(defaultValue = "") String name) {
        log.info("PatientController: Searching patients with name: {}", name);
        List<PatientResponse> response = patientService.searchPatients(name);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<PatientResponse>> getPatientById(@PathVariable UUID id) {
        log.info("PatientController: Getting patient by id: {}", id);
        PatientResponse response = patientService.getPatientById(id);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Page<PatientResponse>>> getAllPatients(Pageable pageable) {
        log.info("PatientController: Fetching page of patients");
        Page<PatientResponse> response = patientService.getAllPatients(pageable);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @GetMapping("/trigger-error")
    public ResponseEntity<ApiResponse<Void>> triggerError() {
        log.info("PatientController: Triggering intentional error endpoint");
        patientService.triggerError();
        return ResponseEntity.ok(ApiResponse.ok(null));
    }
}
