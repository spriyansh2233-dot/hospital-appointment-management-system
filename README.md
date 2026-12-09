# Smart Hospital Appointment Management System

Console-based **Core Java (JDK 21)** application built for Assessment 2C. It manages doctors, patient lookups, appointment bookings/cancellations, and dynamic hospital reports.

## Structure

- `com.hospital.model` — `Doctor`, `Patient`, `Appointment`, `AppointmentStatus`, `BookingResult` (sealed interface), `HospitalStats`
- `com.hospital.service` — `DoctorPatientService`, `AppointmentService`, `AnalyticsService`
- `com.hospital.app` — `HospitalApp` (11-option console menu)

## Modules

1. **Doctor & Patient Management**
   - Predefined doctors (`101`–`105`) and patient (`201` - Rahul) stored with `List.of()` and `Map.of()`.
   - View all doctors, filter fees `> Rs.600`, sort by fee, search by specialization, and search patient by ID.
   - Uses records, lambdas, `Predicate`, `Function`, `Consumer`, `Supplier`, method references, and Streams.
   - *Note:* Only Patient `201` (`Rahul`) is present in the assessment specification; any other ID tests the `Optional` invalid-ID path.

2. **Appointment Booking & Management**
   - Book appointments by Patient ID and Doctor ID (auto-calculates fee, starts IDs at `5001`).
   - Prevents duplicate bookings for the same doctor, date, and time.
   - Search by ID, view all appointments, cancel (`BOOKED` -> `CANCELLED`), and view today's schedule.
   - Uses `Optional`, `LocalDate`, `LocalTime`, records, switch expressions, sealed interfaces with pattern matching, `strip()`, and `isBlank()`.

3. **Hospital Analytics & Async Report**
   - Dynamically computes total, booked, and cancelled counts, revenue (`BOOKED` only), doctor-wise grouping, and top doctor.
   - Generates synchronous reports (Option 9) and two-task async reports (Option 10).
   - Uses Streams, `Collectors`, `ExecutorService`, `Callable`, `Future`, `CompletableFuture` (`thenApply`, `thenAccept`), text blocks, and `var`.

## Build & Run

```bash
javac -d out src/com/hospital/model/*.java src/com/hospital/service/*.java src/com/hospital/app/HospitalApp.java
java -cp out com.hospital.app.HospitalApp
```
