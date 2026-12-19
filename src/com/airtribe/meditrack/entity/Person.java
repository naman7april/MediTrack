package com.airtribe.meditrack.entity;

public class Person {
    private String name;
    private int age;
    public Person (String name, int age)  {
        if(name==null|| name.isBlank()){
            throw new IllegalArgumentException("Name can not be empty");
        }
        if(age<0||age>100){
            throw new IllegalArgumentException("Age should be a positive number");
        }
        this.name = name;
        this.age = age;
    }
    public String getName(){
        return this.name;
    }
    public int getAge(){
        return this.age;
    }
}
