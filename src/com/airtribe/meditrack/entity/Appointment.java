package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.constants.AppointmentStatus;
import com.airtribe.meditrack.util.IdGenerator;

import java.time.LocalDate;
import java.time.LocalTime;

public class Appointment implements Cloneable{
    private Patient patient;
    private Doctor doctor;
    private int appointmentId;
    private LocalDate appointmentDate;
    private LocalTime appointmentTime;
    private AppointmentStatus status;

    @Override
    public Appointment clone() throws CloneNotSupportedException {
        return (Appointment) super.clone();
    }

    public Appointment(Patient patient, Doctor doctor,  LocalDate appointmentDate,
                       LocalTime appointmentTime) {
        if(patient == null){
            throw new IllegalArgumentException("Patient Time cannot be null");
        }
        if(doctor == null){
            throw new IllegalArgumentException("Doctor cannot be null");
        }
        if(appointmentDate == null){
            throw new IllegalArgumentException("Appointment Date cannot be null");
        }
        if(appointmentTime == null){
            throw new IllegalArgumentException("Appointment Time cannot be null");
        }

        this.patient = patient;
        this.doctor = doctor;
        this.appointmentId= IdGenerator.getInstance().getAppointmentId();
        this.status = AppointmentStatus.PENDING;
        this.appointmentDate = appointmentDate;
        this.appointmentTime = appointmentTime;
    }

    public Appointment(int appointmentId, Patient patient, Doctor doctor,
                       LocalDate appointmentDate, LocalTime appointmentTime,
                       AppointmentStatus status) {

        if (appointmentId <= 0) {
            throw new IllegalArgumentException("Appointment ID must be positive");
        }
        if (patient == null) {
            throw new IllegalArgumentException("Patient cannot be null");
        }
        if (doctor == null) {
            throw new IllegalArgumentException("Doctor cannot be null");
        }
        if (appointmentDate == null) {
            throw new IllegalArgumentException("Appointment date cannot be null");
        }
        if (appointmentTime == null) {
            throw new IllegalArgumentException("Appointment time cannot be null");
        }
        if (status == null) {
            throw new IllegalArgumentException("Appointment status cannot be null");
        }

        this.appointmentId = appointmentId;
        this.patient = patient;
        this.doctor = doctor;
        this.appointmentDate = appointmentDate;
        this.appointmentTime = appointmentTime;
        this.status = status;
    }


    public int getId() {
        return this.appointmentId;
    }

    public void cancel() {
        this.status = AppointmentStatus.CANCELLED;
    }

    public void reschedule(LocalTime time, LocalDate date) {
        if(this.status == AppointmentStatus.CANCELLED){
            throw new IllegalStateException("Can't change time for a cancelled appointment");
        }
        if(date == null || time == null){
            throw new IllegalArgumentException("Date and Time cannot be null");
        }
        this.appointmentTime = time;
        this.appointmentDate = date;
    }

    public Patient getPatient() {
        return this.patient;
    }
    public Doctor getDoctor() {
        return this.doctor;
    }
    public LocalDate getAppointmentDate() {
        return this.appointmentDate;
    }
    public LocalTime getAppointmentTime() {
        return this.appointmentTime;
    }
    public AppointmentStatus getStatus() {
        return this.status;
    }
    public void confirm(){
        if(this.status == AppointmentStatus.CANCELLED){
            throw new IllegalStateException("Can't confirm a cancelled appointment");
        }
        this.status = AppointmentStatus.CONFIRMED;
    }
}
