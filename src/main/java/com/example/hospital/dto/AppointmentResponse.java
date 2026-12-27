package com.example.hospital.dto;

import java.time.LocalDate;
import java.time.LocalTime;

public record AppointmentResponse(
    Long id,
    Long patientId,
    String patientName,
    LocalDate appointmentDate,
    LocalTime appointmentTime,
    String reason
) {
}
