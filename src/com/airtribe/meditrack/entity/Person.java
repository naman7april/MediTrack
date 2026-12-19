package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.util.Validator;

public abstract class Person extends MedicalEntity {
    private String name;
    private int age;
    public Person (String name, int age)  {
        Validator.validateName(name);
        Validator.validateAge(age);
        this.name = name;
        this.age = age;
    }
    public String getName(){
        return this.name;
    }
    public int getAge(){
        return this.age;
    }
    public void setName(String name) {
        Validator.validateName(name);
        this.name = name;
    }

    public void setAge(int age) {
        Validator.validateAge(age);
        this.age = age;
    }
}
