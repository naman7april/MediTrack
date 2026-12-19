package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.constants.Constants;
import com.airtribe.meditrack.constants.PaymentStatus;
import com.airtribe.meditrack.interfaces.Payable;
import com.airtribe.meditrack.util.IdGenerator;

public class Bill implements Payable {
    private int billId;
    private Appointment appointment;
    private double consultationFees;
    private double taxAmount;
    private double taxRate;
    private double totalAmount;
    private PaymentStatus paymentStatus;

    public Bill(Appointment appointment) {
        this(appointment, getOriginalFee(appointment));
    }

    protected Bill(Appointment appointment, double fee) {
        if (appointment == null) {
            throw new IllegalArgumentException("Appointment cannot be null");
        }

        if (!Double.isFinite(fee) || fee <= 0) {
            throw new IllegalArgumentException("Invalid consultation fee");
        }

        this.billId = IdGenerator.getInstance().getBillId();
        this.appointment = appointment;
        this.consultationFees = fee;

        this.taxRate = Constants.TAX_RATE;
        this.taxAmount = fee * taxRate;
        this.totalAmount = fee + taxAmount;
        this.paymentStatus = PaymentStatus.PENDING;
    }

    private static double getOriginalFee(Appointment appointment) {
        if (appointment == null) {
            throw new IllegalArgumentException("Appointment cannot be null");
        }
        return appointment.getDoctor().getConsultationFees();
    }

    public double getConsultationFees() {
        return consultationFees;
    }
    @Override
    public double getAmountPayable() {
        return totalAmount;
    }
    @Override
    public void markAsPaid() {
        this.paymentStatus = PaymentStatus.PAID;
    }
    public int getBillId() {
        return billId;
    }

    public Appointment getAppointment() {
        return appointment;
    }

    public double getTaxAmount() {
        return taxAmount;
    }

    public PaymentStatus getPaymentStatus() {
        return paymentStatus;
    }
    public BillSummary generateSummary() {
        return new BillSummary(
                billId,
                appointment.getPatient().getName(),
                consultationFees,
                taxAmount,
                totalAmount,
                paymentStatus
        );
    }

}
