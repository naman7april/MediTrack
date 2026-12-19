
package com.airtribe.meditrack.util;

import com.airtribe.meditrack.exception.InvalidDataException;

public final class Validator {

    private Validator() {
        // Prevent object creation
    }

    public static void validateName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new InvalidDataException("Name cannot be empty");
        }
    }

    public static void validateAge(int age) {
        if (age <= 0) {
            throw new InvalidDataException("Age must be positive");
        }
    }
    public static void validateId(int id) {
        if (id <= 0) {
            throw new InvalidDataException("ID must be positive");
        }
    }

    public static void validatePositiveAmount(double amount) {
        if (!Double.isFinite(amount) || amount <= 0) {
            throw new InvalidDataException("Amount must be positive and finite");
        }
    }
}
