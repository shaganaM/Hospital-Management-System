
public class Doctor extends Person {

    private int doctorId;
    private String specialization;
    private double consultationFee;

    public Doctor(int doctorId, String name, int age,
                  String gender, String specialization,
                  double consultationFee) {

        super(name, age, gender);

        this.doctorId = doctorId;
        this.specialization = specialization;
        this.consultationFee = consultationFee;
    }

    public int getDoctorId() {
        return doctorId;
    }

    public String getSpecialization() {
        return specialization;
    }

    public double getConsultationFee() {
        return consultationFee;
    }

    @Override
    public void displayDetails() {
        System.out.println("\nDoctor ID: " + doctorId);
        super.displayDetails();
        System.out.println("Specialization: " + specialization);
        System.out.println("Consultation Fee: Rs." + consultationFee);
    }
}