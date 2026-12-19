
package com.airtribe.meditrack.util;
import java.util.concurrent.atomic.AtomicInteger;

public class IdGenerator {
    private static volatile IdGenerator instance;

    private AtomicInteger patientId = new AtomicInteger(0);
    private AtomicInteger doctorId = new AtomicInteger(0);
    private AtomicInteger appointmentId = new AtomicInteger(0);
    private AtomicInteger billId = new AtomicInteger(0);

    private IdGenerator(){
    }

    public static IdGenerator getInstance(){
        if(instance!=null) return instance;
        synchronized(IdGenerator.class){
            if(instance==null) instance = new IdGenerator();
        }
        return instance;
    }

    public int getPatientId(){
        return patientId.incrementAndGet();
    }
    public int getDoctorId(){
        return doctorId.incrementAndGet();
    }
    public int getAppointmentId(){
        return appointmentId.incrementAndGet();
    }
    public int getBillId(){return billId.incrementAndGet();}

    public void updatePatientId(int existingId) {
        patientId.accumulateAndGet(existingId, Math::max);
    }

    public void updateDoctorId(int existingId) {
        doctorId.accumulateAndGet(existingId, Math::max);
    }

    public void updateAppointmentId(int existingId) {
        appointmentId.accumulateAndGet(existingId, Math::max);
    }
}
