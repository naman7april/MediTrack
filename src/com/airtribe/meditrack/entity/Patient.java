package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.util.IdGenerator;

public class Patient extends Person implements Cloneable{

    private int id;
    @Override
    public Patient clone() throws CloneNotSupportedException {
        return (Patient) super.clone();
    }

    public Patient(String name, int age) {
        super(name, age);

        this.id = IdGenerator.getInstance().getPatientId();
    }

    public Patient(int id, String name, int age) {
        super(name, age);

        if (id <= 0) {
            throw new IllegalArgumentException("Patient ID must be positive");
        }

        this.id = id;
    }

    public int getId(){
        return this.id;
    }

}
