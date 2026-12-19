package com.airtribe.meditrack.entity;

public class DiscountedBill extends Bill {

    private final double discountPercentage;

    public DiscountedBill(Appointment appointment, double discountPercentage) {
        super(appointment, calculateDiscountedFee(appointment, discountPercentage));
        this.discountPercentage = discountPercentage;
    }

    private static double calculateDiscountedFee(
            Appointment appointment, double discountPercentage) {

        if (appointment == null) {
            throw new IllegalArgumentException("Appointment cannot be null");
        }

        if (!Double.isFinite(discountPercentage)
                || discountPercentage < 0
                || discountPercentage >= 100) {
            throw new IllegalArgumentException("Invalid discount percentage");
        }

        double originalFee = appointment.getDoctor().getConsultationFees();

        return originalFee - (originalFee * discountPercentage / 100);
    }

    public double getDiscountPercentage() {
        return discountPercentage;
    }
}