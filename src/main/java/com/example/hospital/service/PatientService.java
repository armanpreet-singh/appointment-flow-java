package com.example.hospital.service;

import com.example.hospital.dto.PatientRequest;
import com.example.hospital.dto.PatientResponse;
import com.example.hospital.model.Patient;
import com.example.hospital.repository.PatientRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PatientService {

    private final PatientRepository patientRepository;

    public PatientService(PatientRepository patientRepository) {
        this.patientRepository = patientRepository;
    }

    public PatientResponse registerPatient(PatientRequest request) {
        Patient patient = new Patient(
            request.getName(), request.getAge(), request.getContactNumber()
        );
        return toResponse(patientRepository.save(patient));
    }

    public List<PatientResponse> getAllPatients() {
        return patientRepository.findAll().stream().map(this::toResponse).toList();
    }

    private PatientResponse toResponse(Patient patient) {
        return new PatientResponse(
            patient.getId(), patient.getName(), patient.getAge(), patient.getContactNumber()
        );
    }
}
