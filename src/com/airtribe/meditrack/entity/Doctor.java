package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.constants.Specialization;
import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.util.IdGenerator;
import com.airtribe.meditrack.util.Validator;

public class Doctor extends Person implements Cloneable{
    private int id;
    private Specialization specialization;
    private double consultationFees;

    @Override
    public Doctor clone() throws CloneNotSupportedException {
        return (Doctor) super.clone();
    }
    @Override
    public String getEntityType() {
        return "Doctor";
    }

    public Doctor (String name, int age, Specialization specialization,  double consultationFees){
        super(name, age);
        if(specialization == null){
            throw new IllegalArgumentException("Specialization can not be null");
        }
        Validator.validatePositiveAmount(consultationFees);
        this.id = IdGenerator.getInstance().getDoctorId();
        this.specialization = specialization;
        this.consultationFees = consultationFees;
    }

    public Doctor(int id, String name, int age,
                  Specialization specialization, double consultationFees) {

        super(name, age);

        Validator.validateId(id);

        if (specialization == null) {
            throw new IllegalArgumentException("Specialization cannot be null");
        }

        Validator.validatePositiveAmount(consultationFees);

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
    public void setSpecialization(Specialization specialization) {
        if (specialization == null) {
            throw new InvalidDataException("Specialization cannot be null");
        }

        this.specialization = specialization;
    }

    public void setConsultationFees(double consultationFees) {
        Validator.validatePositiveAmount(consultationFees);
        this.consultationFees = consultationFees;
    }

}
