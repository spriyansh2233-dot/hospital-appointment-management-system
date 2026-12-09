package com.hospital.service;

import com.hospital.model.Appointment;
import com.hospital.model.AppointmentStatus;
import com.hospital.model.BookingResult;
import com.hospital.model.Doctor;
import com.hospital.model.Patient;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class AppointmentService {

    private final DoctorPatientService doctorPatientService;
    private final Map<Integer, Appointment> appointments = new LinkedHashMap<>();
    private int nextAppointmentId = 5001;

    public AppointmentService(DoctorPatientService doctorPatientService) {
        this.doctorPatientService = doctorPatientService;
    }

    public Optional<LocalDate> parseDate(String rawDate) {
        if (rawDate == null || rawDate.isBlank()) {
            return Optional.empty();
        }
        try {
            return Optional.of(LocalDate.parse(rawDate.strip()));
        } catch (DateTimeParseException e) {
            return Optional.empty();
        }
    }

    public Optional<LocalTime> parseTime(String rawTime) {
        if (rawTime == null || rawTime.isBlank()) {
            return Optional.empty();
        }
        try {
            return Optional.of(LocalTime.parse(rawTime.strip()));
        } catch (DateTimeParseException e) {
            return Optional.empty();
        }
    }

    public BookingResult bookAppointment(int patientId, int doctorId, LocalDate date, LocalTime time) {
        Optional<Patient> patientOpt = doctorPatientService.findPatientById(patientId);
        if (patientOpt.isEmpty()) {
            return new BookingResult.InvalidPatient(patientId);
        }

        Optional<Doctor> doctorOpt = doctorPatientService.findDoctorById(doctorId);
        if (doctorOpt.isEmpty()) {
            return new BookingResult.InvalidDoctor(doctorId);
        }

        Patient patient = patientOpt.get();
        Doctor doctor = doctorOpt.get();

        if (isDuplicateSlot(doctor.name(), date, time)) {
            return new BookingResult.DuplicateSlot(doctor.name(), date, time);
        }

        Appointment appointment = new Appointment(
                nextAppointmentId++,
                patient.name(),
                doctor.name(),
                date,
                time,
                doctor.fee(),
                AppointmentStatus.BOOKED
        );
        appointments.put(appointment.appointmentId(), appointment);
        return new BookingResult.Success(appointment);
    }

    public String formatBookingOutcome(BookingResult result) {
        return switch (result) {
            case BookingResult.Success s -> formatConfirmation(s.appointment());
            case BookingResult.InvalidPatient p ->
                    "Booking failed: Patient ID " + p.patientId() + " not found.";
            case BookingResult.InvalidDoctor d ->
                    "Booking failed: Doctor ID " + d.doctorId() + " not found.";
            case BookingResult.DuplicateSlot dup ->
                    "Booking failed: " + dup.doctorName() + " already has a booking on "
                            + dup.date() + " at " + dup.time() + ".";
        };
    }

    public Optional<Appointment> findAppointmentById(int appointmentId) {
        return Optional.ofNullable(appointments.get(appointmentId));
    }

    public List<Appointment> getAllAppointments() {
        return List.copyOf(appointments.values());
    }

    public List<Appointment> getTodaysAppointments() {
        LocalDate today = LocalDate.now();
        return appointments.values().stream()
                .filter(appointment -> appointment.appointmentDate().equals(today))
                .toList();
    }

    public String cancelAppointment(int appointmentId) {
        Optional<Appointment> existingOpt = findAppointmentById(appointmentId);
        if (existingOpt.isEmpty()) {
            return "Appointment ID " + appointmentId + " not found.";
        }

        Appointment existing = existingOpt.get();
        return switch (existing.status()) {
            case CANCELLED -> "Appointment " + appointmentId + " is already cancelled.";
            case BOOKED -> {
                appointments.put(appointmentId, existing.withStatus(AppointmentStatus.CANCELLED));
                yield "Appointment " + appointmentId + " cancelled successfully.";
            }
        };
    }

    public void displayAppointments(List<Appointment> list, String emptyMessage) {
        if (list.isEmpty()) {
            System.out.println(emptyMessage);
            return;
        }
        System.out.println("--------------------------------------------------------------------------------");
        list.forEach(a -> System.out.printf(
                "ID: %d | Patient: %-8s | Doctor: %-10s | %s %s | Rs.%d | %s%n",
                a.appointmentId(),
                a.patientName(),
                a.doctorName(),
                a.formattedDate(),
                a.formattedTime(),
                a.fee(),
                a.status()
        ));
        System.out.println("--------------------------------------------------------------------------------");
    }

    public String formatConfirmation(Appointment a) {
        return String.join(System.lineSeparator(),
                "========== CONFIRMATION ==========",
                "",
                "Appointment ID  : " + a.appointmentId(),
                "Patient Name    : " + a.patientName(),
                "Doctor Name     : " + a.doctorName(),
                "Appointment     : " + a.formattedDate(),
                "Time            : " + a.formattedTime(),
                "Consultation Fee: Rs." + a.fee(),
                "Status          : " + a.status(),
                "",
                "Appointment booked successfully!"
        );
    }

    private boolean isDuplicateSlot(String doctorName, LocalDate date, LocalTime time) {
        return appointments.values().stream()
                .anyMatch(a -> a.status() == AppointmentStatus.BOOKED
                        && a.doctorName().equals(doctorName)
                        && a.appointmentDate().equals(date)
                        && a.appointmentTime().equals(time));
    }
}
