package com.hospital.service;

import com.hospital.model.Appointment;
import com.hospital.model.AppointmentStatus;
import com.hospital.model.HospitalStats;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.Collectors;

public class AnalyticsService {

    private final AppointmentService appointmentService;

    private record ReportPayload(HospitalStats stats, int totalRevenue) {
    }

    public AnalyticsService(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    public HospitalStats calculateAppointmentStats(List<Appointment> appointments) {
        var statusCounts = appointments.stream()
                .collect(Collectors.groupingBy(Appointment::status, Collectors.counting()));

        var bookedCount = statusCounts.getOrDefault(AppointmentStatus.BOOKED, 0L);
        var cancelledCount = statusCounts.getOrDefault(AppointmentStatus.CANCELLED, 0L);

        var byDoctor = appointments.stream()
                .collect(Collectors.groupingBy(
                        Appointment::doctorName,
                        LinkedHashMap::new,
                        Collectors.counting()
                ));

        var topDoctor = byDoctor.entrySet().stream()
                .collect(Collectors.maxBy(Map.Entry.comparingByValue()));

        return new HospitalStats(
                appointments.size(),
                bookedCount,
                cancelledCount,
                Collections.unmodifiableMap(byDoctor),
                topDoctor
        );
    }

    public int calculateTotalRevenue(List<Appointment> appointments) {
        return appointments.stream()
                .filter(appointment -> appointment.status() == AppointmentStatus.BOOKED)
                .collect(Collectors.summingInt(Appointment::fee));
    }

    public void generateHospitalReport() {
        var snapshot = appointmentService.getAllAppointments();
        var stats = calculateAppointmentStats(snapshot);
        var revenue = calculateTotalRevenue(snapshot);
        System.out.print(formatReport(stats, revenue, "HOSPITAL REPORT"));
    }

    public void generateAsyncReport() {
        var snapshot = appointmentService.getAllAppointments();

        try (var executor = Executors.newFixedThreadPool(2)) {
            Callable<HospitalStats> statsTask = () -> calculateAppointmentStats(snapshot);
            Callable<Integer> revenueTask = () -> calculateTotalRevenue(snapshot);

            Future<HospitalStats> statsFuture = executor.submit(statsTask);
            Future<Integer> revenueFuture = executor.submit(revenueTask);

            CompletableFuture<Void> asyncPipeline = CompletableFuture
                    .supplyAsync(() -> awaitResults(statsFuture, revenueFuture))
                    .thenApply(payload -> formatReport(
                            payload.stats(),
                            payload.totalRevenue(),
                            "ASYNC HOSPITAL REPORT"))
                    .thenAccept(System.out::print);

            asyncPipeline.join();
        }
    }

    private ReportPayload awaitResults(Future<HospitalStats> statsFuture, Future<Integer> revenueFuture) {
        try {
            return new ReportPayload(statsFuture.get(), revenueFuture.get());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Async report generation was interrupted.", e);
        } catch (ExecutionException e) {
            throw new IllegalStateException("Async report task failed.", e.getCause());
        }
    }

    private String formatReport(HospitalStats stats, int totalRevenue, String title) {
        var doctorSection = stats.appointmentsByDoctor().isEmpty()
                ? "No appointments recorded."
                : stats.appointmentsByDoctor().entrySet().stream()
                        .map(entry -> String.format("%-12s: %d", entry.getKey(), entry.getValue()))
                        .collect(Collectors.joining(System.lineSeparator()));

        var topDoctorText = stats.topDoctor()
                .map(entry -> entry.getKey() + " (" + entry.getValue() + " appointments)")
                .orElse("N/A");

        return """
                ========== %s ==========

                Total Appointments  : %d
                Booked Appointments : %d
                Cancelled           : %d

                Total Revenue       : Rs.%d
                Top Doctor          : %s

                Doctor Wise Appointments:

                %s

                Report Generated Successfully!
                """.formatted(
                title,
                stats.totalAppointments(),
                stats.bookedAppointments(),
                stats.cancelledAppointments(),
                totalRevenue,
                topDoctorText,
                doctorSection
        );
    }
}
