package com.example.patientmanagement.repository;

import com.example.patientmanagement.model.Patient;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class PatientRepositoryTests {

    @Autowired
    private PatientRepository patientRepository;

    @Test
    void findByNameContainingIgnoreCase_whenPatientNameMatches_shouldReturnPatient() {
        patientRepository.saveAndFlush(Patient.create("Nguyen Van A", 35, "Male", "Flu"));

        var patients = patientRepository.findByNameContainingIgnoreCase("nguyen");

        assertThat(patients)
                .extracting(Patient::getName)
                .containsExactly("Nguyen Van A");
    }
}
