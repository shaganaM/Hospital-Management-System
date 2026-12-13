
public class Billing extends Payment {

    @Override
    public double calculateAmount(
            double consultationFee, double serviceCharge) {

        return consultationFee + serviceCharge;
    }

    public void generateBill(Patient patient, Doctor doctor) {

        double serviceCharge = 200;

        double total = calculateAmount(
            doctor.getConsultationFee(), serviceCharge
        );

        System.out.println("\n========== HOSPITAL BILL ==========");
        System.out.println("Patient ID: " + patient.getPatientId());
        System.out.println("Patient Name: " + patient.getName());
        System.out.println("Doctor Name: " + doctor.getName());
        System.out.println("Consultation Fee: Rs." +
                           doctor.getConsultationFee());
        System.out.println("Service Charge: Rs." + serviceCharge);
        System.out.println("-----------------------------------");
        System.out.println("Total Amount: Rs." + total);
        System.out.println("===================================");
    }
}