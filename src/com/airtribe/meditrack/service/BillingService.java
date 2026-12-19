package com.airtribe.meditrack.service;

import com.airtribe.meditrack.constants.BillType;
import com.airtribe.meditrack.entity.Appointment;
import com.airtribe.meditrack.entity.Bill;
import com.airtribe.meditrack.entity.BillSummary;
import com.airtribe.meditrack.exception.BillNotFound;

import java.util.ArrayList;

public class BillingService {

    private final ArrayList<Bill> bills;

    public BillingService() {
        bills = new ArrayList<>();
    }

    // Generate and store a bill
    public Bill generateBill(Appointment appointment, BillType type) {
        if (appointment == null) {
            throw new IllegalArgumentException("Appointment cannot be null");
        }

        Bill bill = BillFactory.createBill(appointment, type);
        bills.add(bill);
        return bill;
    }

    // Retrieve bill by ID
    public Bill getBillById(int billId) throws BillNotFound {
        for (Bill bill : bills) {
            if (bill.getBillId() == billId) {
                return bill;
            }
        }

        throw new BillNotFound("Bill with ID " + billId + " not found");
    }

    // Retrieve all bills
    public ArrayList<Bill> getAllBills() {
        return new ArrayList<>(bills);
    }

    // Retrieve bills belonging to a patient
    public ArrayList<Bill> getBillsByPatient(int patientId) {
        ArrayList<Bill> result = new ArrayList<>();

        for (Bill bill : bills) {
            if (bill.getAppointment().getPatient().getId() == patientId) {
                result.add(bill);
            }
        }

        return result;
    }

    // Mark bill as paid
    public void markBillAsPaid(int billId) throws BillNotFound {
        Bill bill = getBillById(billId);
        bill.markAsPaid();
    }

    // Generate immutable bill summary
    public BillSummary getBillSummary(int billId) throws BillNotFound {
        Bill bill = getBillById(billId);
        return bill.generateSummary();
    }
}