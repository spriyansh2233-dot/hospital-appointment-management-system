package com.hospital.service;

import com.hospital.model.Doctor;
import com.hospital.model.Patient;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

public class DoctorPatientService {

    private static final int FEE_FILTER_THRESHOLD = 600;

    private final List<Doctor> doctors = List.of(
            new Doctor(101, "Dr. Amit", "Cardiologist", 800),
            new Doctor(102, "Dr. Priya", "Dermatologist", 600),
            new Doctor(103, "Dr. Rahul", "Neurologist", 1000),
            new Doctor(104, "Dr. Neha", "Dentist", 500),
            new Doctor(105, "Dr. Karan", "Orthopedic", 700)
    );

    private final Map<Integer, Doctor> doctorById = Map.of(
            101, doctors.get(0),
            102, doctors.get(1),
            103, doctors.get(2),
            104, doctors.get(3),
            105, doctors.get(4)
    );

    private final Map<Integer, Patient> patientById = Map.of(
            201, new Patient(201, "Rahul")
    );

    private final Function<Doctor, String> formatDoctor =
            doctor -> String.format("ID: %d | %-10s | %-13s | Rs.%d",
                    doctor.id(), doctor.name(), doctor.specialization(), doctor.fee());

    private final Consumer<String> linePrinter = System.out::println;

    private final Consumer<Doctor> printDoctor =
            doctor -> linePrinter.accept(formatDoctor.apply(doctor));

    private final Predicate<Doctor> feeAbove600 =
            doctor -> doctor.fee() > FEE_FILTER_THRESHOLD;

    public List<Doctor> getAllDoctors() {
        return doctors;
    }

    public List<Doctor> searchDoctorsBySpecialization(String specialization) {
        if (specialization == null || specialization.isBlank()) {
            return List.of();
        }
        String query = specialization.strip();
        Predicate<Doctor> matchesSpecialization =
                doctor -> doctor.specialization().equalsIgnoreCase(query);
        return filterDoctors(matchesSpecialization);
    }

    public List<Doctor> getDoctorsWithFeeAbove600() {
        return filterDoctors(feeAbove600);
    }

    public List<Doctor> getDoctorsSortedByFee() {
        return doctors.stream()
                .sorted(Comparator.comparingInt(Doctor::fee))
                .toList();
    }

    public Optional<Doctor> findDoctorById(int doctorId) {
        return Optional.ofNullable(doctorById.get(doctorId));
    }

    public Optional<Patient> findPatientById(int patientId) {
        return Optional.ofNullable(patientById.get(patientId));
    }

    public void displayDoctors(List<Doctor> list, Supplier<String> emptyMessageSupplier) {
        if (list.isEmpty()) {
            linePrinter.accept(emptyMessageSupplier.get());
            return;
        }
        linePrinter.accept("--------------------------------------------------");
        list.forEach(printDoctor);
        linePrinter.accept("--------------------------------------------------");
    }

    private List<Doctor> filterDoctors(Predicate<Doctor> condition) {
        return doctors.stream()
                .filter(condition)
                .toList();
    }
}
