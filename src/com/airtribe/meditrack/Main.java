
package com.airtribe.meditrack;

import com.airtribe.meditrack.constants.BillType;
import com.airtribe.meditrack.constants.Constants;
import com.airtribe.meditrack.constants.Specialization;
import com.airtribe.meditrack.entity.Appointment;
import com.airtribe.meditrack.entity.Bill;
import com.airtribe.meditrack.entity.BillSummary;
import com.airtribe.meditrack.entity.Doctor;
import com.airtribe.meditrack.entity.Patient;
import com.airtribe.meditrack.service.AppointmentService;
import com.airtribe.meditrack.service.BillingService;
import com.airtribe.meditrack.service.ConsoleAppointmentObserver;
import com.airtribe.meditrack.service.DoctorService;
import com.airtribe.meditrack.service.PatientService;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * Entry point and menu-driven console UI for MediTrack.
 * Run with --loadData to load existing CSV data.
 */
public class Main {

    private static final Scanner SC = new Scanner(System.in);

    private static final PatientService patientService = new PatientService();
    private static final DoctorService doctorService = new DoctorService();
    private static final AppointmentService appointmentService = new AppointmentService();
    private static final BillingService billingService = new BillingService();

    public static void main(String[] args) {

        System.out.println("Welcome to " + Constants.APPLICATION_NAME);

        appointmentService.addObserver(new ConsoleAppointmentObserver());

        boolean loadData = false;

        for (String arg : args) {
            if (arg.equals("--loadData")) {
                loadData = true;
            }
        }

        if (loadData) {
            try {
                patientService.loadPatients();
                doctorService.loadDoctors();
                appointmentService.loadAppointments(patientService, doctorService);

                System.out.println("Existing data loaded successfully.");

            } catch (IOException e) {
                System.out.println("Error loading application data: " + e.getMessage());
            }
        } else {
            System.out.println("Starting with fresh in-memory data.");
        }

        try {
            runMainMenu();
        } catch (NoSuchElementException e) {
            System.out.println("\nInput closed. Exiting MediTrack.");
        }
    }

    // ==================== MAIN MENU ====================

    private static void runMainMenu() {

        while (true) {

            System.out.println("\n===== " + Constants.APPLICATION_NAME.toUpperCase() + " =====");
            System.out.println("1. Patients");
            System.out.println("2. Doctors");
            System.out.println("3. Appointments");
            System.out.println("4. Billing");
            System.out.println("5. Save data");
            System.out.println("0. Exit");

            int choice = readInt("Choose: ");

            switch (choice) {
                case 1 -> patientMenu();
                case 2 -> doctorMenu();
                case 3 -> appointmentMenu();
                case 4 -> billingMenu();
                case 5 -> saveAll();

                case 0 -> {
                    if (readYesNo("Save data before exiting?")) {
                        saveAll();
                    }

                    System.out.println("Goodbye!");
                    return;
                }

                default -> System.out.println("Invalid choice.");
            }
        }
    }

    // ==================== PATIENT MENU ====================

    private static void patientMenu() {

        while (true) {

            System.out.println("\n--- Patients ---");
            System.out.println("1. Add patient");
            System.out.println("2. View all patients");
            System.out.println("3. Search by ID");
            System.out.println("4. Search by name");
            System.out.println("5. Update patient");
            System.out.println("6. Delete patient");
            System.out.println("0. Back");

            int choice = readInt("Choose: ");

            if (choice == 0) return;

            runSafely(() -> {

                switch (choice) {

                    case 1 -> addPatient();

                    case 2 -> printPatients(patientService.getAllPatients());

                    case 3 -> {
                        Patient p = patientService.getPatient(readInt("Patient ID: "));
                        printPatients(List.of(p));
                    }

                    case 4 -> searchPatientsByName();

                    case 5 -> updatePatient();

                    case 6 -> deletePatient();

                    default -> System.out.println("Invalid choice.");
                }
            });
        }
    }

    private static void addPatient() {

        String name = readLine("Name: ");
        int age = readInt("Age: ");

        Patient patient = new Patient(name, age);

        patientService.addPatient(patient);

        System.out.println("Patient added with ID " + patient.getId());
    }

    private static void searchPatientsByName() {

        String keyword = readLine("Name contains: ");

        List<Patient> matches = patientService.search(keyword);

        printPatients(matches);
    }

    private static void updatePatient() {

        int id = readInt("Patient ID to update: ");

        String name = readLine("New name: ");
        int age = readInt("New age: ");

        patientService.updatePatient(id, name, age);

        System.out.println("Patient updated successfully.");
    }

    private static void deletePatient() {

        int id = readInt("Patient ID to delete: ");

        if (readYesNo("Are you sure you want to delete this patient?")) {

            boolean deleted = patientService.deletePatient(id);

            if (deleted) {
                System.out.println("Patient deleted successfully.");
            } else {
                System.out.println("Patient could not be deleted.");
            }
        }
    }

    // ==================== DOCTOR MENU ====================

    private static void doctorMenu() {

        while (true) {

            System.out.println("\n--- Doctors ---");
            System.out.println("1. Add doctor");
            System.out.println("2. View all doctors");
            System.out.println("3. Search by ID");
            System.out.println("4. Search by name");
            System.out.println("5. Filter by specialization");
            System.out.println("6. Update doctor");
            System.out.println("7. Delete doctor");
            System.out.println("0. Back");

            int choice = readInt("Choose: ");

            if (choice == 0) return;

            runSafely(() -> {

                switch (choice) {

                    case 1 -> addDoctor();

                    case 2 -> printDoctors(doctorService.viewDoctors());

                    case 3 -> {
                        Doctor d = doctorService.getDoctor(readInt("Doctor ID: "));
                        printDoctors(List.of(d));
                    }

                    case 4 -> {
                        String keyword = readLine("Doctor name: ");
                        printDoctors(doctorService.search(keyword));
                    }

                    case 5 -> printDoctors(
                            doctorService.getDoctorsBySpecialization(readSpecialization())
                    );

                    case 6 -> updateDoctor();

                    case 7 -> deleteDoctor();

                    default -> System.out.println("Invalid choice.");
                }
            });
        }
    }

    private static void addDoctor() {

        String name = readLine("Name: ");
        int age = readInt("Age: ");
        Specialization specialization = readSpecialization();
        double fees = readDouble("Consultation fees: ");

        Doctor doctor = new Doctor(name, age, specialization, fees);

        doctorService.addDoctor(doctor);

        System.out.println("Doctor added with ID " + doctor.getId());
    }

    private static void updateDoctor() {

        int id = readInt("Doctor ID to update: ");

        String name = readLine("New name: ");
        int age = readInt("New age: ");
        Specialization specialization = readSpecialization();
        double fees = readDouble("New consultation fees: ");

        doctorService.updateDoctor(id, name, age, specialization, fees);

        System.out.println("Doctor updated successfully.");
    }

    private static void deleteDoctor() {

        int id = readInt("Doctor ID to delete: ");

        if (readYesNo("Are you sure you want to delete this doctor?")) {

            boolean deleted = doctorService.deleteDoctor(id);

            if (deleted) {
                System.out.println("Doctor deleted successfully.");
            } else {
                System.out.println("Doctor could not be deleted.");
            }
        }
    }

    // ==================== APPOINTMENT MENU ====================

    private static void appointmentMenu() {

        while (true) {

            System.out.println("\n--- Appointments ---");
            System.out.println("1. Book appointment");
            System.out.println("2. View all appointments");
            System.out.println("3. View appointments of a patient");
            System.out.println("4. View appointments of a doctor");
            System.out.println("5. Confirm appointment");
            System.out.println("6. Cancel appointment");
            System.out.println("7. Reschedule appointment");
            System.out.println("0. Back");

            int choice = readInt("Choose: ");

            if (choice == 0) return;

            runSafely(() -> {

                switch (choice) {

                    case 1 -> bookAppointment();

                    case 2 -> printAppointments(appointmentService.getAppointments());

                    case 3 -> {
                        Patient p = patientService.getPatient(readInt("Patient ID: "));
                        printAppointments(appointmentService.getAppointmentsByPatient(p));
                    }

                    case 4 -> {
                        Doctor d = doctorService.getDoctor(readInt("Doctor ID: "));
                        printAppointments(appointmentService.getAppointmentsByDoctor(d));
                    }

                    case 5 -> {
                        appointmentService.getAppointmentById(
                                readInt("Appointment ID: ")
                        ).confirm();

                        System.out.println("Appointment confirmed.");
                    }

                    case 6 -> appointmentService.cancelAppointment(
                            readInt("Appointment ID: ")
                    );

                    case 7 -> rescheduleAppointment();

                    default -> System.out.println("Invalid choice.");
                }
            });
        }
    }

    private static void bookAppointment() throws Exception {

        Patient patient = patientService.getPatient(readInt("Patient ID: "));
        Doctor doctor = doctorService.getDoctor(readInt("Doctor ID: "));

        LocalDate date = readDate("Date (yyyy-MM-dd): ");
        LocalTime time = readTime("Time (HH:mm): ");

        appointmentService.bookAppointment(patient, doctor, date, time);
    }

    private static void rescheduleAppointment() throws Exception {

        int id = readInt("Appointment ID: ");

        LocalDate date = readDate("New date (yyyy-MM-dd): ");
        LocalTime time = readTime("New time (HH:mm): ");

        appointmentService.rescheduleAppointment(id, time, date);
    }

    // ==================== BILLING MENU ====================

    private static void billingMenu() {

        while (true) {

            System.out.println("\n--- Billing ---");
            System.out.println("1. Generate bill for an appointment");
            System.out.println("2. View all bills");
            System.out.println("3. View bill summary");
            System.out.println("4. View bills of a patient");
            System.out.println("5. Mark bill as paid");
            System.out.println("0. Back");

            int choice = readInt("Choose: ");

            if (choice == 0) return;

            runSafely(() -> {

                switch (choice) {

                    case 1 -> generateBill();

                    case 2 -> printBills(billingService.getAllBills());

                    case 3 -> printSummary(
                            billingService.getBillSummary(readInt("Bill ID: "))
                    );

                    case 4 -> printBills(
                            billingService.getBillsByPatient(readInt("Patient ID: "))
                    );

                    case 5 -> {
                        billingService.markBillAsPaid(readInt("Bill ID: "));
                        System.out.println("Bill marked as paid.");
                    }

                    default -> System.out.println("Invalid choice.");
                }
            });
        }
    }

    private static void generateBill() throws Exception {

        Appointment appointment = appointmentService.getAppointmentById(
                readInt("Appointment ID: ")
        );

        System.out.println("1. Standard   2. Discounted (10%)");

        int choice = readInt("Bill type: ");

        BillType type = switch (choice) {
            case 1 -> BillType.STANDARD;
            case 2 -> BillType.DISCOUNTED;
            default -> throw new IllegalArgumentException("Invalid bill type");
        };

        Bill bill = billingService.generateBill(appointment, type);

        System.out.printf(
                "Bill %d generated. Total payable: %.2f%n",
                bill.getBillId(),
                bill.getAmountPayable()
        );
    }

    // ==================== DATA PERSISTENCE ====================

    private static void saveAll() {

        try {

            patientService.savePatients();
            doctorService.saveDoctors();
            appointmentService.saveAppointments();

            System.out.println("All data saved.");

        } catch (IOException e) {
            System.out.println("Error saving data: " + e.getMessage());
        }
    }

    // ==================== PRINTING ====================

    private static void printPatients(List<Patient> patients) {

        if (patients.isEmpty()) {
            System.out.println("No patients found.");
            return;
        }

        System.out.printf("%-5s %-20s %-5s%n", "ID", "Name", "Age");

        for (Patient p : patients) {
            System.out.printf(
                    "%-5d %-20s %-5d%n",
                    p.getId(), p.getName(), p.getAge()
            );
        }
    }

    private static void printDoctors(List<Doctor> doctors) {

        if (doctors.isEmpty()) {
            System.out.println("No doctors found.");
            return;
        }

        System.out.printf(
                "%-5s %-20s %-5s %-14s %-8s%n",
                "ID", "Name", "Age", "Specialization", "Fees"
        );

        for (Doctor d : doctors) {
            System.out.printf(
                    "%-5d %-20s %-5d %-14s %-8.2f%n",
                    d.getId(), d.getName(), d.getAge(),
                    d.getSpecialization(), d.getConsultationFees()
            );
        }
    }

    private static void printAppointments(List<Appointment> appointments) {

        if (appointments.isEmpty()) {
            System.out.println("No appointments found.");
            return;
        }

        System.out.printf(
                "%-5s %-18s %-18s %-12s %-6s %-10s%n",
                "ID", "Patient", "Doctor", "Date", "Time", "Status"
        );

        for (Appointment a : appointments) {
            System.out.printf(
                    "%-5d %-18s %-18s %-12s %-6s %-10s%n",
                    a.getId(),
                    a.getPatient().getName(),
                    a.getDoctor().getName(),
                    a.getAppointmentDate(),
                    a.getAppointmentTime(),
                    a.getStatus()
            );
        }
    }

    private static void printBills(List<Bill> bills) {

        if (bills.isEmpty()) {
            System.out.println("No bills found.");
            return;
        }

        System.out.printf(
                "%-5s %-18s %-10s %-9s %-10s %-8s%n",
                "ID", "Patient", "Fee", "Tax", "Total", "Status"
        );

        for (Bill b : bills) {
            System.out.printf(
                    "%-5d %-18s %-10.2f %-9.2f %-10.2f %-8s%n",
                    b.getBillId(),
                    b.getAppointment().getPatient().getName(),
                    b.getConsultationFees(),
                    b.getTaxAmount(),
                    b.getAmountPayable(),
                    b.getPaymentStatus()
            );
        }
    }

    private static void printSummary(BillSummary s) {

        System.out.println("Bill ID:   " + s.getBillId());
        System.out.println("Patient:   " + s.getPatientName());

        System.out.printf("Fee:       %.2f%n", s.getConsultationFees());
        System.out.printf("Tax:       %.2f%n", s.getTaxAmount());
        System.out.printf("Total:     %.2f%n", s.getTotalAmount());

        System.out.println("Status:    " + s.getPaymentStatus());
    }

    // ==================== INPUT HANDLING ====================

    @FunctionalInterface
    private interface Action {
        void run() throws Exception;
    }

    private static void runSafely(Action action) {

        try {
            action.run();

        } catch (NoSuchElementException e) {
            throw e;

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static String readLine(String prompt) {

        System.out.print(prompt);
        return SC.nextLine().trim();
    }

    private static int readInt(String prompt) {

        while (true) {
            try {
                return Integer.parseInt(readLine(prompt));

            } catch (NumberFormatException e) {
                System.out.println("Please enter a whole number.");
            }
        }
    }

    private static double readDouble(String prompt) {

        while (true) {
            try {
                return Double.parseDouble(readLine(prompt));

            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    private static LocalDate readDate(String prompt) {

        while (true) {
            try {
                return LocalDate.parse(readLine(prompt));

            } catch (DateTimeParseException e) {
                System.out.println("Invalid date. Use yyyy-MM-dd.");
            }
        }
    }

    private static LocalTime readTime(String prompt) {

        while (true) {
            try {
                return LocalTime.parse(readLine(prompt));

            } catch (DateTimeParseException e) {
                System.out.println("Invalid time. Use HH:mm.");
            }
        }
    }

    private static boolean readYesNo(String prompt) {

        while (true) {

            String answer = readLine(prompt + " (y/n): ").toLowerCase();

            if (answer.equals("y") || answer.equals("yes")) return true;

            if (answer.equals("n") || answer.equals("no")) return false;

            System.out.println("Please answer y or n.");
        }
    }

    private static Specialization readSpecialization() {

        Specialization[] values = Specialization.values();

        for (int i = 0; i < values.length; i++) {
            System.out.println((i + 1) + ". " + values[i]);
        }

        while (true) {

            int choice = readInt("Specialization: ");

            if (choice >= 1 && choice <= values.length) {
                return values[choice - 1];
            }

            System.out.println("Invalid choice.");
        }
    }
}
