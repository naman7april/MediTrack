package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.constants.PaymentStatus;

public final class BillSummary {
    private final int billId;
    private final String patientName;
    private final double consultationFees;
    private final double taxAmount;
    private final double totalAmount;
    private final PaymentStatus paymentStatus;

    public BillSummary(int billId, String patientName, double consultationFees, double taxAmount, double totalAmount, PaymentStatus paymentStatus) {
        this.billId = billId;
        this.patientName = patientName;
        this.consultationFees = consultationFees;
        this.taxAmount = taxAmount;
        this.totalAmount = totalAmount;
        this.paymentStatus = paymentStatus;
    }
    public int getBillId() {
        return billId;
    }
    public String getPatientName() {
        return patientName;
    }
    public double getConsultationFees() {
        return consultationFees;
    }
    public double getTaxAmount() {
        return taxAmount;
    }
    public double getTotalAmount() {
        return totalAmount;
    }
    public PaymentStatus getPaymentStatus() {
        return paymentStatus;
    }

}
