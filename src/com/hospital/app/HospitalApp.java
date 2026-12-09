package com.hospital.app;

import com.hospital.model.BookingResult;
import com.hospital.service.AnalyticsService;
import com.hospital.service.AppointmentService;
import com.hospital.service.DoctorPatientService;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class HospitalApp {

    private static final String MENU_TEXT = """
            =====================================
            HOSPITAL APPOINTMENT MANAGEMENT
            =====================================
            1. Display All Doctors
            2. Search Doctor By Specialization
            3. Search Patient By ID
            4. Book Appointment
            5. Display All Appointments
            6. Search Appointment By ID
            7. Cancel Appointment
            8. Display Today's Appointments
            9. Generate Hospital Report
            10. Generate Async Report
            11. Exit""";

    private final DoctorPatientService doctorPatientService;
    private final AppointmentService appointmentService;
    private final AnalyticsService analyticsService;
    private final Scanner scanner;

    public HospitalApp() {
        this.doctorPatientService = new DoctorPatientService();
        this.appointmentService = new AppointmentService(doctorPatientService);
        this.analyticsService = new AnalyticsService(appointmentService);
        this.scanner = new Scanner(System.in);
    }

    public static void main(String[] args) {
        new HospitalApp().run();
    }

    public void run() {
        var running = true;
        while (running) {
            System.out.println();
            System.out.println(MENU_TEXT);

            Optional<Integer> choiceOpt = readInt("Enter Your Choice: ");
            if (choiceOpt.isEmpty()) {
                System.out.println("Invalid input. Please enter a number between 1 and 11.");
                continue;
            }

            running = handleMenuChoice(choiceOpt.get());
        }
        scanner.close();
    }

    private boolean handleMenuChoice(int choice) {
        return switch (choice) {
            case 1 -> {
                handleDisplayDoctors();
                yield true;
            }
            case 2 -> {
                handleSearchDoctorBySpecialization();
                yield true;
            }
            case 3 -> {
                handleSearchPatientById();
                yield true;
            }
            case 4 -> {
                handleBookAppointment();
                yield true;
            }
            case 5 -> {
                appointmentService.displayAppointments(
                        appointmentService.getAllAppointments(),
                        "No appointments booked yet."
                );
                yield true;
            }
            case 6 -> {
                handleSearchAppointmentById();
                yield true;
            }
            case 7 -> {
                handleCancelAppointment();
                yield true;
            }
            case 8 -> {
                appointmentService.displayAppointments(
                        appointmentService.getTodaysAppointments(),
                        "No appointments scheduled for today."
                );
                yield true;
            }
            case 9 -> {
                analyticsService.generateHospitalReport();
                yield true;
            }
            case 10 -> {
                analyticsService.generateAsyncReport();
                yield true;
            }
            case 11 -> {
                System.out.println("Exiting Smart Hospital Appointment Management System. Goodbye!");
                yield false;
            }
            default -> {
                System.out.println("Invalid choice. Please select an option from 1 to 11.");
                yield true;
            }
        };
    }

    private void handleDisplayDoctors() {
        doctorPatientService.displayDoctors(
                doctorPatientService.getAllDoctors(),
                () -> "No doctors available."
        );

        System.out.print("Filter/Sort (1: Fee > Rs.600 | 2: Sort by Fee | Enter: Back): ");
        String subChoice = scanner.nextLine();
        if (subChoice.isBlank()) {
            return;
        }

        switch (subChoice.strip()) {
            case "1" -> doctorPatientService.displayDoctors(
                    doctorPatientService.getDoctorsWithFeeAbove600(),
                    () -> "No doctors found with consultation fee above Rs.600."
            );
            case "2" -> doctorPatientService.displayDoctors(
                    doctorPatientService.getDoctorsSortedByFee(),
                    () -> "No doctors available to sort."
            );
            default -> System.out.println("Returning to main menu.");
        }
    }

    private void handleSearchDoctorBySpecialization() {
        System.out.print("Enter Specialization: ");
        String specialization = scanner.nextLine();
        var matches = doctorPatientService.searchDoctorsBySpecialization(specialization);
        doctorPatientService.displayDoctors(
                matches,
                () -> "No doctors found for specialization: " + specialization.strip()
        );
    }

    private void handleSearchPatientById() {
        Optional<Integer> patientIdOpt = readInt("Enter Patient ID: ");
        if (patientIdOpt.isEmpty()) {
            System.out.println("Invalid Patient ID format.");
            return;
        }

        int patientId = patientIdOpt.get();
        doctorPatientService.findPatientById(patientId).ifPresentOrElse(
                patient -> System.out.println("Patient Found -> ID: " + patient.id() + " | Name: " + patient.name()),
                () -> System.out.println("Patient ID " + patientId + " not found.")
        );
    }

    private void handleBookAppointment() {
        System.out.println("========== BOOK APPOINTMENT ==========");

        Optional<Integer> patientIdOpt = readInt("Enter Patient ID: ");
        if (patientIdOpt.isEmpty()) {
            System.out.println("Invalid Patient ID format.");
            return;
        }

        Optional<Integer> doctorIdOpt = readInt("Enter Doctor ID: ");
        if (doctorIdOpt.isEmpty()) {
            System.out.println("Invalid Doctor ID format.");
            return;
        }

        System.out.print("Enter Date (yyyy-MM-dd): ");
        Optional<LocalDate> dateOpt = appointmentService.parseDate(scanner.nextLine());
        if (dateOpt.isEmpty()) {
            System.out.println("Invalid date format. Expected yyyy-MM-dd (e.g., 2026-12-10).");
            return;
        }

        System.out.print("Enter Time (HH:mm): ");
        Optional<LocalTime> timeOpt = appointmentService.parseTime(scanner.nextLine());
        if (timeOpt.isEmpty()) {
            System.out.println("Invalid time format. Expected HH:mm (e.g., 10:30).");
            return;
        }

        BookingResult result = appointmentService.bookAppointment(
                patientIdOpt.get(),
                doctorIdOpt.get(),
                dateOpt.get(),
                timeOpt.get()
        );
        System.out.println(appointmentService.formatBookingOutcome(result));
    }

    private void handleSearchAppointmentById() {
        Optional<Integer> appointmentIdOpt = readInt("Enter Appointment ID: ");
        if (appointmentIdOpt.isEmpty()) {
            System.out.println("Invalid Appointment ID format.");
            return;
        }

        int appointmentId = appointmentIdOpt.get();
        appointmentService.findAppointmentById(appointmentId).ifPresentOrElse(
                appointment -> appointmentService.displayAppointments(List.of(appointment), ""),
                () -> System.out.println("Appointment ID " + appointmentId + " not found.")
        );
    }

    private void handleCancelAppointment() {
        Optional<Integer> appointmentIdOpt = readInt("Enter Appointment ID to cancel: ");
        if (appointmentIdOpt.isEmpty()) {
            System.out.println("Invalid Appointment ID format.");
            return;
        }
        System.out.println(appointmentService.cancelAppointment(appointmentIdOpt.get()));
    }

    private Optional<Integer> readInt(String prompt) {
        System.out.print(prompt);
        String raw = scanner.nextLine();
        if (raw.isBlank()) {
            return Optional.empty();
        }
        try {
            return Optional.of(Integer.parseInt(raw.strip()));
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }
}
