
package com.airtribe.meditrack.test;

import com.airtribe.meditrack.constants.BillType;
import com.airtribe.meditrack.constants.Specialization;
import com.airtribe.meditrack.entity.*;
import com.airtribe.meditrack.service.BillingService;

import java.time.LocalDate;
import java.time.LocalTime;

public class BillingFactoryTest {

    public static void main(String[] args) {

        // 1. Create a patient
        Patient patient = new Patient("Test Patient", 25);

        // 2. Create a doctor with consultation fee of Rs. 500
        Doctor doctor = new Doctor(
                "Dr. Sharma",
                40,
                Specialization.GENERAL,
                500.0
        );

        // 3. Create an appointment
        Appointment appointment = new Appointment(
                patient,
                doctor,
                LocalDate.now().plusDays(1),
                LocalTime.of(10, 0)
        );

        // 4. Create BillingService
        BillingService billingService = new BillingService();

        // 5. Generate standard and discounted bills
        Bill standardBill = billingService.generateBill(
                appointment, BillType.STANDARD
        );

        Bill discountedBill = billingService.generateBill(
                appointment, BillType.DISCOUNTED
        );

        // 6. Display standard bill
        System.out.println("===== STANDARD BILL =====");
        System.out.println("Consultation Fee: " + standardBill.getConsultationFees());
        System.out.println("Tax: " + standardBill.getTaxAmount());
        System.out.println("Total: " + standardBill.getAmountPayable());

        // 7. Display discounted bill
        System.out.println("\n===== DISCOUNTED BILL =====");
        System.out.println("Consultation Fee: " + discountedBill.getConsultationFees());
        System.out.println("Tax: " + discountedBill.getTaxAmount());
        System.out.println("Total: " + discountedBill.getAmountPayable());

        DiscountedBill db = (DiscountedBill) discountedBill;
        System.out.println("Discount: " + db.getDiscountPercentage() + "%");

        // 8. Verify bills were stored
        System.out.println("\nTotal bills stored: "
                + billingService.getAllBills().size());
    }
}
