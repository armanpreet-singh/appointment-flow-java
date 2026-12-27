package com.example.hospital.repository;

import com.example.hospital.model.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.time.LocalTime;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    boolean existsByPatient_IdAndAppointmentDateAndAppointmentTime(
        Long patientId, LocalDate appointmentDate, LocalTime appointmentTime
    );
}
