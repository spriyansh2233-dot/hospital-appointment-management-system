package com.hospital.model;

import java.util.Map;
import java.util.Optional;

public record HospitalStats(
        long totalAppointments,
        long bookedAppointments,
        long cancelledAppointments,
        Map<String, Long> appointmentsByDoctor,
        Optional<Map.Entry<String, Long>> topDoctor
) {
}
