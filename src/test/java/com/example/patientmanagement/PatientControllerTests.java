package com.example.patientmanagement;

import com.example.patientmanagement.controller.PatientController;
import com.example.patientmanagement.dto.CreatePatientRequest;
import com.example.patientmanagement.dto.PatientResponse;
import com.example.patientmanagement.exception.GlobalExceptionHandler;
import com.example.patientmanagement.exception.ResourceNotFoundException;
import com.example.patientmanagement.filter.MdcLoggingFilter;
import com.example.patientmanagement.service.PatientService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.hamcrest.Matchers.notNullValue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PatientController.class)
@Import({GlobalExceptionHandler.class, MdcLoggingFilter.class})
class PatientControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private PatientService patientService;

    @Test
    void addPatient_withValidRequest_shouldReturn201AndEnvelope() throws Exception {
        UUID id = UUID.randomUUID();
        CreatePatientRequest request = new CreatePatientRequest("Tran Van B", 45, "Male", "Headache");
        PatientResponse response = new PatientResponse(id, "Tran Van B", 45, "Male", "Headache", Instant.now());

        when(patientService.addPatient(any())).thenReturn(response);

        mockMvc.perform(post("/api/v1/patients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(header().exists("X-Request-ID"))
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.name").value("Tran Van B"))
                .andExpect(jsonPath("$.data.age").value(45))
                .andExpect(jsonPath("$.timestamp").value(notNullValue()));
    }

    @Test
    void addPatient_withAgeOver120_shouldReturn201() throws Exception {
        UUID id = UUID.randomUUID();
        CreatePatientRequest request = new CreatePatientRequest("Cu Ba C", 125, "Female", "Hypertension");
        PatientResponse response = new PatientResponse(id, "Cu Ba C", 125, "Female", "Hypertension", Instant.now());

        when(patientService.addPatient(any())).thenReturn(response);

        mockMvc.perform(post("/api/v1/patients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.age").value(125));
    }

    @Test
    void addPatient_withInvalidRequest_shouldReturn400() throws Exception {
        CreatePatientRequest invalidRequest = new CreatePatientRequest("", -5, "", null);

        mockMvc.perform(post("/api/v1/patients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.error.code").value("VALIDATION_FAILED"));
    }

    @Test
    void searchPatients_shouldReturn200() throws Exception {
        PatientResponse response = new PatientResponse(UUID.randomUUID(), "Nguyen Van A", 30, "Male", "Cold", Instant.now());
        when(patientService.searchPatients("Nguyen")).thenReturn(List.of(response));

        mockMvc.perform(get("/api/v1/patients/search").param("name", "Nguyen"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data[0].name").value("Nguyen Van A"));
    }

    @Test
    void getPatientById_whenNotFound_shouldReturn404() throws Exception {
        UUID id = UUID.randomUUID();
        when(patientService.getPatientById(id)).thenThrow(new ResourceNotFoundException("Patient not found with id: " + id));

        mockMvc.perform(get("/api/v1/patients/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.error.code").value("NOT_FOUND"));
    }

    @Test
    void getPatientById_withMalformedUuid_shouldReturn400ValidationEnvelope() throws Exception {
        mockMvc.perform(get("/api/v1/patients/not-a-uuid"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.error.code").value("VALIDATION_FAILED"));
    }

    @Test
    void triggerError_shouldReturn500() throws Exception {
        doThrow(new ArithmeticException("Division by zero test")).when(patientService).triggerError();

        mockMvc.perform(get("/api/v1/patients/trigger-error"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.error.code").value("INTERNAL_ERROR"));
    }
}
