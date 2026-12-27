package com.example.hospital.exception;

public class DuplicateAppointmentException extends RuntimeException {

    public DuplicateAppointmentException() {
        super("This patient already has an appointment at the selected date and time.");
    }
}
