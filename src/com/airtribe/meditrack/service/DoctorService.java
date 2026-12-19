
package com.airtribe.meditrack.service;

import com.airtribe.meditrack.entity.Doctor;
import com.airtribe.meditrack.constants.Specialization;
import com.airtribe.meditrack.entity.Patient;
import com.airtribe.meditrack.exception.DoctorNotFound;
import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.interfaces.Searchable;
import com.airtribe.meditrack.util.CSVUtil;
import com.airtribe.meditrack.util.IdGenerator;
import com.airtribe.meditrack.util.Validator;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class DoctorService implements Searchable<Doctor> {

    private final ArrayList<Doctor> doctors;

    public DoctorService() {
        doctors = new ArrayList<>();
    }

    public void addDoctor(Doctor doctor) {
        if (doctor == null) {
            throw new IllegalArgumentException("Doctor cannot be null");
        }
        doctors.add(doctor);
    }
    @Override
    public List<Doctor> search(String keyword) {
        List<Doctor> results = new ArrayList<>();

        if (keyword == null || keyword.trim().isEmpty()) {
            return results;
        }

        for (Doctor doctor : doctors) {
            if (doctor.getName().toLowerCase()
                    .contains(keyword.trim().toLowerCase())) {
                results.add(doctor);
            }
        }

        return results;
    }

    public ArrayList<Doctor> viewDoctors() {
        return new ArrayList<>(doctors);
    }

    public Doctor getDoctor(int id) throws DoctorNotFound {
        for (Doctor doctor : doctors) {
            if (doctor.getId() == id) {
                return doctor;
            }
        }
        throw new DoctorNotFound("Doctor with id: " + id + " not found");
    }

    public Doctor getDoctor(String name) throws DoctorNotFound {
        for (Doctor doctor : doctors) {
            if (doctor.getName().equalsIgnoreCase(name)) {
                return doctor;
            }
        }
        throw new DoctorNotFound("Doctor with name: " + name + " not found");
    }

    public ArrayList<Doctor> getDoctorsBySpecialization(
            Specialization specialization) {

        if (specialization == null) {
            throw new IllegalArgumentException(
                    "Specialization cannot be null");
        }

        ArrayList<Doctor> result = new ArrayList<>();

        for (Doctor doctor : doctors) {
            if (doctor.getSpecialization() == specialization) {
                result.add(doctor);
            }
        }

        return result;
    }
    public void saveDoctors() throws IOException {

        List<String> lines = new ArrayList<>();

        lines.add("id,name,age,specialization,consultationFees");

        for (Doctor d : doctors) {
            lines.add(
                    d.getId() + "," +
                            d.getName() + "," +
                            d.getAge() + "," +
                            d.getSpecialization().name() + "," +
                            d.getConsultationFees()
            );
        }

        CSVUtil.writeToCSV("data/doctors.csv", lines);
    }

    public void loadDoctors() throws IOException {

        List<String> lines = CSVUtil.readFromCSV("data/doctors.csv");

        doctors.clear();

        Set<Integer> doctorIds = new HashSet<>();

        if (lines.isEmpty()) {
            System.out.println("No doctor records found.");
            return;
        }

        for (int i = 1; i < lines.size(); i++) {

            String[] data = lines.get(i).split(",", -1);

            if (data.length != 5) {
                System.out.println("Skipping malformed row: " + lines.get(i));
                continue;
            }

            try {
                int id = Integer.parseInt(data[0].trim());
                String name = data[1].trim();
                int age = Integer.parseInt(data[2].trim());
                Specialization specialization =
                        Specialization.valueOf(data[3].trim().toUpperCase());
                double fees = Double.parseDouble(data[4].trim());

                if (id <= 0 || name.isEmpty() || age <= 0 ||
                        !Double.isFinite(fees) || fees <= 0) {
                    System.out.println("Skipping invalid doctor: " + lines.get(i));
                    continue;
                }

                if (!doctorIds.add(id)) {
                    System.out.println("Skipping duplicate doctor ID: " + id);
                    continue;
                }

                Doctor doctor = new Doctor(
                        id, name, age, specialization, fees
                );

                IdGenerator.getInstance().updateDoctorId(id);

                doctors.add(doctor);

            }catch (IllegalArgumentException e) {
                System.out.println("Skipping invalid doctor row: " + lines.get(i));
            }
        }

        System.out.println("Loaded " + doctors.size() + " doctors successfully.");
    }
    public void updateDoctor(int id, String newName, int newAge,
                             Specialization newSpecialization,
                             double newConsultationFees) {

        for (Doctor doctor : doctors) {
            if (doctor.getId() == id) {

                Validator.validateName(newName);
                Validator.validateAge(newAge);
                Validator.validatePositiveAmount(newConsultationFees);

                if (newSpecialization == null) {
                    throw new InvalidDataException("Specialization cannot be null");
                }

                doctor.setName(newName);
                doctor.setAge(newAge);
                doctor.setSpecialization(newSpecialization);
                doctor.setConsultationFees(newConsultationFees);

                return;
            }
        }

        throw new InvalidDataException("Doctor not found with ID: " + id);
    }
}
