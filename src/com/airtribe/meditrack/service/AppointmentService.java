package com.airtribe.meditrack.service;
import com.airtribe.meditrack.constants.AppointmentStatus;
import com.airtribe.meditrack.entity.Appointment;
import com.airtribe.meditrack.entity.Doctor;
import com.airtribe.meditrack.entity.Patient;
import com.airtribe.meditrack.exception.AppointmentConflictException;
import com.airtribe.meditrack.exception.AppointmentNotFound;
import com.airtribe.meditrack.interfaces.AppointmentObserver;
import com.airtribe.meditrack.util.CSVUtil;
import com.airtribe.meditrack.util.IdGenerator;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;

public class AppointmentService {

    private final ArrayList<Appointment> appointments;
    private final List<AppointmentObserver> observers = new ArrayList<>();

    public AppointmentService() {
        appointments = new ArrayList<>();
    }

    public void bookAppointment(Patient patient, Doctor doctor, LocalDate appointmentDate,
                                LocalTime appointmentTime) throws AppointmentConflictException{
        Appointment newAppointment = new Appointment(patient, doctor, appointmentDate, appointmentTime);
        if (!hasConflict(newAppointment)) {
            appointments.add(newAppointment);

            notifyAppointmentBooked(newAppointment);

            return;
        }
        throw new AppointmentConflictException("Doctor. "+ doctor.getName()+" does not have a free slot at this time");
    }
    // Register an observer
    public void addObserver(AppointmentObserver observer) {
        observers.add(observer);
    }

    // Remove an observer
    public void removeObserver(AppointmentObserver observer) {
        observers.remove(observer);
    }

    // Notify all observers when an appointment is booked
    private void notifyAppointmentBooked(Appointment appointment) {
        for (AppointmentObserver observer : observers) {
            observer.onAppointmentBooked(appointment);
        }
    }

    // Notify all observers when an appointment is cancelled
    private void notifyAppointmentCancelled(Appointment appointment) {
        for (AppointmentObserver observer : observers) {
            observer.onAppointmentCancelled(appointment);
        }
    }

    // Notify all observers when an appointment is rescheduled
    private void notifyAppointmentRescheduled(Appointment appointment) {
        for (AppointmentObserver observer : observers) {
            observer.onAppointmentRescheduled(appointment);
        }
    }

    public Appointment getAppointmentById(int appointmentId) throws AppointmentNotFound {
        for (Appointment appointment : appointments) {
            if (appointmentId == appointment.getId()) {
                return appointment;
            }
        }
        throw new AppointmentNotFound("Appointment with id " + appointmentId + " not found");
    }

    public ArrayList<Appointment> getAppointments() {
        return new ArrayList<>(appointments);
    }

    public void cancelAppointment(int id) throws AppointmentNotFound {
        for (Appointment appointment : appointments) {
            if (appointment.getId() == id) {
                appointment.cancel();

                notifyAppointmentCancelled(appointment);

                return;
            }
        }
        throw new AppointmentNotFound("Appointment with id " + id + " not found");
    }

    public void rescheduleAppointment(int id, LocalTime time, LocalDate date) throws AppointmentConflictException, AppointmentNotFound {
        Appointment appointment = getAppointmentById(id);
        if (appointment.getStatus() == AppointmentStatus.CANCELLED) {
            throw new IllegalStateException("Cancelled appointments cannot be rescheduled");
        }
        if(!hasConflict(time, date, appointment)){
            appointment.reschedule(time, date);

            notifyAppointmentRescheduled(appointment);

            return;
        }
        throw new AppointmentConflictException("Doctor. "+ appointment.getDoctor().getName()+" does not have a free slot at this time");

    }

    public ArrayList<Appointment> getAppointmentsByPatient(Patient patient) {
        ArrayList<Appointment> patientAppointment = new ArrayList<>();
        for (Appointment appointment : appointments) {
            if (appointment.getPatient() == patient) {
                patientAppointment.add(appointment);
            }
        }
        return patientAppointment;
    }

    public ArrayList<Appointment> getAppointmentsByDoctor(Doctor doctor) {
        ArrayList<Appointment> docAppointments = new ArrayList<>();
        for (Appointment appointment : appointments) {
            if (appointment.getDoctor() == doctor) {
                docAppointments.add(appointment);
            }
        }
        return docAppointments;
    }

    public boolean hasConflict(Appointment newAppointment) {
        for (Appointment existingAppointment : appointments) {
            if (existingAppointment.getDoctor().getId() == newAppointment.getDoctor().getId()
                    && existingAppointment.getAppointmentDate().equals(newAppointment.getAppointmentDate())
                    && existingAppointment.getAppointmentTime().equals(newAppointment.getAppointmentTime())
                    && existingAppointment.getStatus() != AppointmentStatus.CANCELLED) {
                return true;
            }
        }
        return false;
    }


    public boolean hasConflict(LocalTime time, LocalDate date, Appointment appointment) {
        for (Appointment existingAppointment : appointments) {
            if(existingAppointment.getId()==appointment.getId()) continue;
            if (existingAppointment.getDoctor().getId() == appointment.getDoctor().getId()
                    && existingAppointment.getAppointmentDate().equals(date)
                    && existingAppointment.getAppointmentTime().equals(time)
                    && existingAppointment.getStatus() != AppointmentStatus.CANCELLED) {
                return true;
            }

        }
        return false;
    }

    public void saveAppointments() throws IOException {

        List<String> lines = new ArrayList<>();

        lines.add("appointmentId,patientId,doctorId,date,time,status");

        for (Appointment appointment : appointments) {

            lines.add(
                    appointment.getId() + "," +
                            appointment.getPatient().getId() + "," +
                            appointment.getDoctor().getId() + "," +
                            appointment.getAppointmentDate() + "," +
                            appointment.getAppointmentTime() + "," +
                            appointment.getStatus().name()
            );
        }

        CSVUtil.writeToCSV("data/appointments.csv", lines);

        System.out.println("Appointments saved successfully.");
    }

    public void loadAppointments(PatientService patientService,
                                 DoctorService doctorService) throws IOException {

        List<String> lines = CSVUtil.readFromCSV("data/appointments.csv");

        appointments.clear();

        if (lines.isEmpty()) {
            System.out.println("No appointment records found.");
            return;
        }

        // Build lookup maps using IDs
        Map<Integer, Patient> patientMap = new HashMap<>();

        for (Patient patient : patientService.getAllPatients()) {
            patientMap.put(patient.getId(), patient);
        }

        Map<Integer, Doctor> doctorMap = new HashMap<>();

        for (Doctor doctor : doctorService.viewDoctors()) {
            doctorMap.put(doctor.getId(), doctor);
        }

        Set<Integer> appointmentIds = new HashSet<>();

        for (int i = 1; i < lines.size(); i++) {

            String row = lines.get(i);
            String[] data = row.split(",", -1);

            if (data.length != 6) {
                System.out.println("Skipping malformed row: " + row);
                continue;
            }

            try {
                int appointmentId = Integer.parseInt(data[0].trim());
                int patientId = Integer.parseInt(data[1].trim());
                int doctorId = Integer.parseInt(data[2].trim());

                LocalDate date = LocalDate.parse(data[3].trim());
                LocalTime time = LocalTime.parse(data[4].trim());

                AppointmentStatus status =
                        AppointmentStatus.valueOf(data[5].trim().toUpperCase());

                // Validate appointment ID
                if (appointmentId <= 0) {
                    System.out.println("Skipping invalid appointment ID: " + row);
                    continue;
                }

                // Check duplicate appointment IDs
                if (!appointmentIds.add(appointmentId)) {
                    System.out.println("Skipping duplicate appointment ID: " + appointmentId);
                    continue;
                }

                // Find existing Patient and Doctor objects
                Patient patient = patientMap.get(patientId);
                Doctor doctor = doctorMap.get(doctorId);

                if (patient == null || doctor == null) {
                    System.out.println("Skipping appointment with missing Patient or Doctor: " + row);
                    continue;
                }

                // Reconstruct appointment
                Appointment appointment = new Appointment(
                        appointmentId,
                        patient,
                        doctor,
                        date,
                        time,
                        status
                );

                // Restore ID generator
                IdGenerator.getInstance().updateAppointmentId(appointmentId);

                appointments.add(appointment);

            } catch (IllegalArgumentException e) {
                System.out.println("Skipping invalid appointment row: " + row);
            }
        }

        System.out.println("Loaded " + appointments.size() + " appointments successfully.");
    }
}
