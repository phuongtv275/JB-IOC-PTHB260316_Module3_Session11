package com.example.patientmanagement;

import com.example.patientmanagement.dto.CreatePatientRequest;
import com.example.patientmanagement.dto.PatientResponse;
import com.example.patientmanagement.exception.ResourceNotFoundException;
import com.example.patientmanagement.model.Patient;
import com.example.patientmanagement.repository.PatientRepository;
import com.example.patientmanagement.service.PatientServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PatientServiceImplTests {

    @Mock
    private PatientRepository patientRepository;

    @InjectMocks
    private PatientServiceImpl patientService;

    @Test
    void addPatient_whenValidRequest_shouldSaveAndReturnPatient() {
        // Given
        CreatePatientRequest request = new CreatePatientRequest("Nguyen Van A", 30, "Male", "Flu");
        Patient mockPatient = Patient.create(request.name(), request.age(), request.gender(), request.medicalCondition());
        when(patientRepository.save(any(Patient.class))).thenReturn(mockPatient);

        // When
        PatientResponse result = patientService.addPatient(request);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.name()).isEqualTo("Nguyen Van A");
        assertThat(result.age()).isEqualTo(30);
        verify(patientRepository).save(any(Patient.class));
    }

    @Test
    void addPatient_whenAgeOver120_shouldLogWarningAndSavePatient() {
        // Given
        CreatePatientRequest request = new CreatePatientRequest("Cu Ong B", 130, "Male", "Old Age");
        Patient mockPatient = Patient.create(request.name(), request.age(), request.gender(), request.medicalCondition());
        when(patientRepository.save(any(Patient.class))).thenReturn(mockPatient);

        // When
        PatientResponse result = patientService.addPatient(request);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.age()).isEqualTo(130);
        verify(patientRepository).save(any(Patient.class));
    }

    @Test
    void searchPatients_shouldReturnMatchingList() {
        // Given
        Patient mockPatient = Patient.create("Nguyen Van A", 30, "Male", "Flu");
        when(patientRepository.findByNameContainingIgnoreCase("Nguyen")).thenReturn(List.of(mockPatient));

        // When
        List<PatientResponse> results = patientService.searchPatients("Nguyen");

        // Then
        assertThat(results).hasSize(1);
        assertThat(results.get(0).name()).isEqualTo("Nguyen Van A");
    }

    @Test
    void getPatientById_whenNotFound_shouldThrowResourceNotFoundException() {
        // Given
        UUID randomId = UUID.randomUUID();
        when(patientRepository.findById(randomId)).thenReturn(Optional.empty());

        // When / Then
        assertThatThrownBy(() -> patientService.getPatientById(randomId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Patient not found with id: " + randomId);
    }

    @Test
    void triggerError_shouldThrowArithmeticException() {
        assertThatThrownBy(() -> patientService.triggerError())
                .isInstanceOf(ArithmeticException.class)
                .hasMessageContaining("Test division by zero");
    }
}
