package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.util.IdGenerator;
import com.airtribe.meditrack.util.Validator;

public class Patient extends Person implements Cloneable{

    private int id;
    @Override
    public Patient clone() throws CloneNotSupportedException {
        return (Patient) super.clone();
    }
    @Override
    public String getEntityType() {
        return "Patient";
    }

    public Patient(String name, int age) {
        super(name, age);

        this.id = IdGenerator.getInstance().getPatientId();
    }

    public Patient(int id, String name, int age) {
        super(name, age);

        Validator.validateId(id);

        this.id = id;
    }

    public int getId(){
        return this.id;
    }

}
