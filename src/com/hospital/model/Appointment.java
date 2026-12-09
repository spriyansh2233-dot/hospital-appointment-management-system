package com.hospital.model;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public record Appointment(
        int appointmentId,
        String patientName,
        String doctorName,
        LocalDate appointmentDate,
        LocalTime appointmentTime,
        int fee,
        AppointmentStatus status
) {
    private static final DateTimeFormatter DISPLAY_DATE = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    private static final DateTimeFormatter DISPLAY_TIME = DateTimeFormatter.ofPattern("hh:mm a", Locale.ENGLISH);

    public Appointment withStatus(AppointmentStatus newStatus) {
        return new Appointment(
                appointmentId,
                patientName,
                doctorName,
                appointmentDate,
                appointmentTime,
                fee,
                newStatus
        );
    }

    public String formattedDate() {
        return appointmentDate.format(DISPLAY_DATE);
    }

    public String formattedTime() {
        return appointmentTime.format(DISPLAY_TIME);
    }
}
