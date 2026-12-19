package com.airtribe.meditrack.service;

import com.airtribe.meditrack.constants.BillType;
import com.airtribe.meditrack.entity.Appointment;
import com.airtribe.meditrack.entity.Bill;
import com.airtribe.meditrack.entity.DiscountedBill;

public class BillFactory {
    public static Bill createBill(Appointment appointment, BillType type) {

        if (type == BillType.STANDARD) {
            return new Bill(appointment);
        }

        if (type == BillType.DISCOUNTED) {
            return new DiscountedBill(appointment, 10);
        }

        throw new IllegalArgumentException("Unknown bill type");
    }
}
