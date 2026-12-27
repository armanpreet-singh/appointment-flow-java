package com.example.hospital.service;

import com.example.hospital.dto.AppointmentRequest;
import com.example.hospital.dto.AppointmentResponse;
import com.example.hospital.exception.DuplicateAppointmentException;
import com.example.hospital.exception.InvalidAppointmentException;
import com.example.hospital.exception.ResourceNotFoundException;
import com.example.hospital.model.Appointment;
import com.example.hospital.model.Patient;
import com.example.hospital.repository.AppointmentRepository;
import com.example.hospital.repository.PatientRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final PatientRepository patientRepository;

    public AppointmentService(AppointmentRepository appointmentRepository,
                              PatientRepository patientRepository) {
        this.appointmentRepository = appointmentRepository;
        this.patientRepository = patientRepository;
    }

    public AppointmentResponse bookAppointment(AppointmentRequest request) {
        Patient patient = patientRepository.findById(request.getPatientId())
            .orElseThrow(() -> new ResourceNotFoundException("Patient", request.getPatientId()));

        LocalDateTime appointmentDateTime = LocalDateTime.of(
            request.getAppointmentDate(), request.getAppointmentTime()
        );
        if (appointmentDateTime.isBefore(LocalDateTime.now())) {
            throw new InvalidAppointmentException("Appointment date and time cannot be in the past.");
        }

        boolean alreadyBooked = appointmentRepository
            .existsByPatient_IdAndAppointmentDateAndAppointmentTime(
                patient.getId(), request.getAppointmentDate(), request.getAppointmentTime()
            );
        if (alreadyBooked) {
            throw new DuplicateAppointmentException();
        }

        Appointment appointment = new Appointment(
            patient, request.getAppointmentDate(), request.getAppointmentTime(), request.getReason()
        );

        try {
            return toResponse(appointmentRepository.saveAndFlush(appointment));
        } catch (DataIntegrityViolationException exception) {
            // The database constraint protects against simultaneous duplicate requests too.
            throw new DuplicateAppointmentException();
        }
    }

    public AppointmentResponse getAppointmentById(Long appointmentId) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
            .orElseThrow(() -> new ResourceNotFoundException("Appointment", appointmentId));
        return toResponse(appointment);
    }

    private AppointmentResponse toResponse(Appointment appointment) {
        return new AppointmentResponse(
            appointment.getId(),
            appointment.getPatient().getId(),
            appointment.getPatient().getName(),
            appointment.getAppointmentDate(),
            appointment.getAppointmentTime(),
            appointment.getReason()
        );
    }
}
