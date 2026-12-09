package com.hospital.model;

import java.time.LocalDate;
import java.time.LocalTime;

public sealed interface BookingResult permits
        BookingResult.Success,
        BookingResult.InvalidPatient,
        BookingResult.InvalidDoctor,
        BookingResult.DuplicateSlot {

    record Success(Appointment appointment) implements BookingResult {
    }

    record InvalidPatient(int patientId) implements BookingResult {
    }

    record InvalidDoctor(int doctorId) implements BookingResult {
    }

    record DuplicateSlot(String doctorName, LocalDate date, LocalTime time) implements BookingResult {
    }
}
