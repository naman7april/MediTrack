package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.constants.Specialization;
import com.airtribe.meditrack.util.IdGenerator;

public class Doctor extends Person implements Cloneable{
    private int id;
    private Specialization specialization;
    private double consultationFees;

    @Override
    public Doctor clone() throws CloneNotSupportedException {
        return (Doctor) super.clone();
    }

    public Doctor (String name, int age, Specialization specialization,  double consultationFees){
        super(name, age);
        if(specialization == null){
            throw new IllegalArgumentException("Specialization can not be null");
        }
        if(consultationFees <= 0 || Double.isNaN(consultationFees)){
            throw new IllegalArgumentException("Consultation fees should be a positive number");
        }
        this.id = IdGenerator.getInstance().getDoctorId();
        this.specialization = specialization;
        this.consultationFees = consultationFees;
    }

    public Doctor(int id, String name, int age,
                  Specialization specialization, double consultationFees) {

        super(name, age);

        if (id <= 0) {
            throw new IllegalArgumentException("Doctor ID must be positive");
        }

        if (specialization == null) {
            throw new IllegalArgumentException("Specialization cannot be null");
        }

        if (!Double.isFinite(consultationFees) || consultationFees <= 0) {
            throw new IllegalArgumentException("Invalid consultation fees");
        }

        this.id = id;
        this.specialization = specialization;
        this.consultationFees = consultationFees;
    }

    public int getId(){
        return this.id;
    }
    public Specialization getSpecialization(){
        return this.specialization;
    }
    public double getConsultationFees(){
        return this.consultationFees;
    }

}
