# MediTrack

A console-based clinic management system written in core Java. MediTrack manages patients, doctors, appointments and billing, with CSV persistence and a menu-driven interface.

Built as a learning project covering JVM basics, OOP, collections, exception handling, file I/O, and design patterns.

## Features

- **Patients** – add, list, search by ID, search by (partial) name
- **Doctors** – add, list, search by ID or name, filter by specialization
- **Appointments** – book, view (all / by patient / by doctor), confirm, cancel, reschedule, with doctor double-booking prevention
- **Billing** – standard and discounted bills with 5% tax, bill summaries, mark as paid
- **Notifications** – observer-based console notifications on booking, cancelling and rescheduling
- **Persistence** – save and load patients, doctors and appointments as CSV; load on start with `--loadData`

## Requirements

- JDK 17 or newer

See [`docs/Setup_Instructions.md`](docs/Setup_Instructions.md) for full installation steps with screenshots.

## Build and run

Run from the project root (the `data/` folder is resolved relative to it).

```bash
# compile (macOS / Linux)
mkdir -p out/production/MediTrack
javac -d out/production/MediTrack $(find src -name "*.java")

# run with fresh data
java -cp out/production/MediTrack com.airtribe.meditrack.Main

# run and load saved CSV data
java -cp out/production/MediTrack com.airtribe.meditrack.Main --loadData

# manual billing test
java -cp out/production/MediTrack com.airtribe.meditrack.test.BillingFactoryTest
```

On Windows, see the compile instructions in the setup guide.

## Using the application

The main menu has Patients, Doctors, Appointments, Billing, Save data and Exit. Choose **Save data** (or answer `y` when exiting) to write the CSV files.

Dates use `yyyy-MM-dd` (e.g. `2026-12-25`) and times use `HH:mm` (e.g. `10:30`).

Sample data is included in `data/`.

## Project structure

```
src/com/airtribe/meditrack/
├── Main.java                        # menu-driven console UI, --loadData
├── entity/        Person, Patient, Doctor, Appointment, Bill, DiscountedBill, BillSummary
├── service/       PatientService, DoctorService, AppointmentService,
│                  BillingService, BillFactory, ConsoleAppointmentObserver
├── interfaces/    Payable, AppointmentObserver
├── constants/     Constants, Specialization, AppointmentStatus, BillType, PaymentStatus
├── exception/     PatientNotFound, DoctorNotFound, AppointmentNotFound,
│                  BillNotFound, AppointmentConflictException
├── util/          CSVUtil, IdGenerator
└── test/          BillingFactoryTest
data/              patients.csv, doctors.csv, appointments.csv
docs/              Setup_Instructions.md, JVM_Report.md, javadoc/, screenshots/
```

## Concepts demonstrated

| Concept | Where |
|---------|-------|
| Inheritance | `Person` → `Patient`, `Doctor`; `Bill` → `DiscountedBill` |
| Encapsulation | Private fields with getters; defensive copies returned from services |
| Polymorphism | Overloaded `getPatient(int)` / `getPatient(String)`, `getDoctor(...)`; `Payable` implemented by `Bill` |
| Interfaces | `Payable`, `AppointmentObserver` |
| Enums | `Specialization`, `AppointmentStatus`, `BillType`, `PaymentStatus` |
| Immutability | `BillSummary` – final class, final fields, no setters |
| Cloning | `Patient`, `Doctor`, `Appointment` implement `Cloneable` |
| Custom exceptions | `PatientNotFound`, `DoctorNotFound`, `AppointmentNotFound`, `BillNotFound`, `AppointmentConflictException` |
| Collections | `ArrayList`, `HashMap`, `HashSet` |
| File I/O | `CSVUtil` using `java.nio.file` and try-with-resources; `String.split(",")` parsing with row validation |
| Concurrency basics | `AtomicInteger` counters in `IdGenerator` |
| Streams / lambdas | Name search in `Main` |

### Design patterns

- **Singleton** – `IdGenerator` (lazy, thread-safe double-checked locking) generates unique IDs and is re-synchronised with loaded data.
- **Factory** – `BillFactory.createBill(...)` returns a `Bill` or `DiscountedBill` depending on `BillType`.
- **Observer** – `AppointmentService` notifies registered `AppointmentObserver`s (e.g. `ConsoleAppointmentObserver`) when appointments are booked, cancelled or rescheduled.

## Data format

CSV files in `data/`, each with a header row:

```
patients.csv      id,name,age
doctors.csv       id,name,age,specialization,consultationFees
appointments.csv  appointmentId,patientId,doctorId,date,time,status
```

On load, malformed rows, invalid values, duplicate IDs and appointments that reference missing patients or doctors are skipped with a message. Names containing commas are not supported.

## Documentation

- [Setup Instructions](docs/Setup_Instructions.md)
- [JVM Report](docs/JVM_Report.md)
- JavaDocs – generate with:
  ```bash
  javadoc -d docs/javadoc -sourcepath src -subpackages com.airtribe.meditrack
  ```
  then open `docs/javadoc/index.html`.

## Known limitations

- Bills are held in memory only and are not saved to CSV.
- Patients and doctors can be added and viewed but not edited or deleted.
- CSV fields can't contain commas.
