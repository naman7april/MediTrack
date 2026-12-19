
package com.airtribe.meditrack.service;

import com.airtribe.meditrack.entity.Appointment;
import com.airtribe.meditrack.interfaces.AppointmentObserver;

public class ConsoleAppointmentObserver implements AppointmentObserver {

    @Override
    public void onAppointmentBooked(Appointment appointment) {
        System.out.println("NOTIFICATION: Appointment booked successfully!");
        System.out.println("Appointment ID: " + appointment.getId());
    }

    @Override
    public void onAppointmentCancelled(Appointment appointment) {
        System.out.println("NOTIFICATION: Appointment has been cancelled.");
        System.out.println("Appointment ID: " + appointment.getId());
    }

    @Override
    public void onAppointmentRescheduled(Appointment appointment) {
        System.out.println("NOTIFICATION: Appointment has been rescheduled.");
        System.out.println("Appointment ID: " + appointment.getId());
    }
}
