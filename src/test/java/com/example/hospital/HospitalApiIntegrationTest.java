package com.example.hospital;

import com.example.hospital.model.Patient;
import com.example.hospital.repository.AppointmentRepository;
import com.example.hospital.repository.PatientRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class HospitalApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private AppointmentRepository appointmentRepository;

    @BeforeEach
    void clearDatabase() {
        appointmentRepository.deleteAll();
        patientRepository.deleteAll();
    }

    @Test
    void registersPatientSuccessfully() throws Exception {
        mockMvc.perform(post("/api/patients")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "name": "Aarav Sharma",
                      "age": 21,
                      "contactNumber": "9876543210"
                    }
                    """))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").isNumber())
            .andExpect(jsonPath("$.name").value("Aarav Sharma"));
    }

    @Test
    void getsAllPatients() throws Exception {
        savePatient();

        mockMvc.perform(get("/api/patients"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].name").value("Aarav Sharma"));
    }

    @Test
    void booksAppointmentSuccessfully() throws Exception {
        long patientId = savePatient();

        mockMvc.perform(post("/api/appointments")
                .contentType(MediaType.APPLICATION_JSON)
                .content(appointmentJson(patientId, LocalDate.now().plusDays(1))))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").isNumber())
            .andExpect(jsonPath("$.patientId").value(patientId))
            .andExpect(jsonPath("$.patientName").value("Aarav Sharma"))
            .andExpect(jsonPath("$.reason").value("Regular check-up"));
    }

    @Test
    void retrievesAnExistingAppointment() throws Exception {
        long patientId = savePatient();

        String response = mockMvc.perform(post("/api/appointments")
                .contentType(MediaType.APPLICATION_JSON)
                .content(appointmentJson(patientId, LocalDate.now().plusDays(1))))
            .andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString();

        Number appointmentIdValue = com.jayway.jsonpath.JsonPath.read(response, "$.id");
        long appointmentId = appointmentIdValue.longValue();

        mockMvc.perform(get("/api/appointments/" + appointmentId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.patientId").value(patientId));
    }

    @Test
    void rejectsDuplicateAppointment() throws Exception {
        long patientId = savePatient();
        String request = appointmentJson(patientId, LocalDate.now().plusDays(1));

        mockMvc.perform(post("/api/appointments")
                .contentType(MediaType.APPLICATION_JSON)
                .content(request))
            .andExpect(status().isCreated());

        mockMvc.perform(post("/api/appointments")
                .contentType(MediaType.APPLICATION_JSON)
                .content(request))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.message").value(
                "This patient already has an appointment at the selected date and time."
            ));
    }

    @Test
    void rejectsBookingForUnknownPatient() throws Exception {
        mockMvc.perform(post("/api/appointments")
                .contentType(MediaType.APPLICATION_JSON)
                .content(appointmentJson(999999L, LocalDate.now().plusDays(1))))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.message").value("Patient not found with ID: 999999"));
    }

    @Test
    void returnsNotFoundForUnknownAppointmentId() throws Exception {
        mockMvc.perform(get("/api/appointments/999999"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.message").value("Appointment not found with ID: 999999"));
    }

    @Test
    void rejectsInvalidPatientInformation() throws Exception {
        mockMvc.perform(post("/api/patients")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "name": " ",
                      "age": 0,
                      "contactNumber": ""
                    }
                    """))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void rejectsAppointmentInThePast() throws Exception {
        long patientId = savePatient();

        mockMvc.perform(post("/api/appointments")
                .contentType(MediaType.APPLICATION_JSON)
                .content(appointmentJson(patientId, LocalDate.now().minusDays(1))))
            .andExpect(status().isBadRequest());
    }

    @Test
    void rejectsInvalidAppointmentDateAndTimeFormats() throws Exception {
        long patientId = savePatient();

        mockMvc.perform(post("/api/appointments")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "patientId": %d,
                      "appointmentDate": "not-a-date",
                      "appointmentTime": "not-a-time",
                      "reason": "Check-up"
                    }
                    """.formatted(patientId)))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message").exists());
    }

    private long savePatient() {
        Patient patient = patientRepository.save(
            new Patient("Aarav Sharma", 21, "9876543210")
        );
        return patient.getId();
    }

    private String appointmentJson(long patientId, LocalDate date) {
        return """
            {
              "patientId": %d,
              "appointmentDate": "%s",
              "appointmentTime": "10:30:00",
              "reason": "Regular check-up"
            }
            """.formatted(patientId, date);
    }
}
