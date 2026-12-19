package com.airtribe.meditrack.service;

import com.airtribe.meditrack.entity.Patient;
import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.exception.PatientNotFound;
import com.airtribe.meditrack.interfaces.Searchable;
import com.airtribe.meditrack.util.CSVUtil;
import com.airtribe.meditrack.util.IdGenerator;
import com.airtribe.meditrack.util.Validator;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;


public class PatientService implements Searchable<Patient> {
    private final ArrayList<Patient> patients;

    public PatientService() {
        patients = new ArrayList<>();
    }

    public void addPatient(Patient patient) {
        if (patient == null) {
            throw new IllegalArgumentException("Patient cannot be null");
        }
        patients.add(patient);
    }
    @Override
    public List<Patient> search(String keyword) {
        List<Patient> results = new ArrayList<>();

        if (keyword == null || keyword.trim().isEmpty()) {
            return results;
        }

        for (Patient patient : patients) {
            if (patient.getName().toLowerCase()
                    .contains(keyword.trim().toLowerCase())) {
                results.add(patient);
            }
        }

        return results;
    }

    public ArrayList<Patient> getAllPatients() {
        return new ArrayList<>(this.patients);
    }

    public Patient getPatient(int id) throws PatientNotFound {
        for (Patient p : patients) {
            if(p.getId() == id) return p;
        }
        throw new PatientNotFound("Patient with id: " + id+" not found");
    }
    public Patient getPatient(String name) throws PatientNotFound {
        for (Patient p : patients) {
            if(p.getName().equals(name)) return p;
        }
        throw new PatientNotFound("Patient with name: " + name +" not found");
    }
    public void savePatients() throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add("id,name,age");

        for(Patient p : patients) {
            lines.add(p.getId() + "," + p.getName() + "," + p.getAge());
        }
        CSVUtil.writeToCSV("data/patients.csv", lines);

    }

    public void loadPatients() throws IOException {

        List<String> lines = CSVUtil.readFromCSV("data/patients.csv");

        patients.clear();

        Set<Integer> patientIds = new HashSet<>();

        if (lines.isEmpty()) {
            System.out.println("No patient records found.");
            return;
        }

        for (int i = 1; i < lines.size(); i++) {

            String[] data = lines.get(i).split(",", -1);

            // Check number of columns
            if (data.length != 3) {
                System.out.println("Skipping malformed row: " + lines.get(i));
                continue;
            }

            try {
                int id = Integer.parseInt(data[0].trim());
                String name = data[1].trim();
                int age = Integer.parseInt(data[2].trim());

                // Validate fields
                if (id <= 0 || name.isEmpty() || age <= 0) {
                    System.out.println("Skipping invalid patient: " + lines.get(i));
                    continue;
                }

                // Check duplicate IDs
                if (!patientIds.add(id)) {
                    System.out.println("Skipping duplicate patient ID: " + id);
                    continue;
                }

                // Reconstruct patient
                Patient patient = new Patient(id, name, age);

                // Update ID generator
                IdGenerator.getInstance().updatePatientId(id);

                patients.add(patient);

            } catch (NumberFormatException e) {
                System.out.println("Skipping row with invalid numeric values: " + lines.get(i));
            }
        }

        System.out.println("Loaded " + patients.size() + " patients successfully.");
    }
    public void updatePatient(int id, String newName, int newAge) {

        for (Patient patient : patients) {
            if (patient.getId() == id) {

                Validator.validateName(newName);
                Validator.validateAge(newAge);

                patient.setName(newName);
                patient.setAge(newAge);

                return;
            }
        }

        throw new InvalidDataException("Patient not found with ID: " + id);
    }

}
