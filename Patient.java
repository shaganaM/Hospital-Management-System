
public class Patient extends Person {

    private int patientId;
    private String disease;

    public Patient(int patientId, String name,
                   int age, String gender, String disease) {

        super(name, age, gender);

        this.patientId = patientId;
        this.disease = disease;
    }

    public int getPatientId() {
        return patientId;
    }

    public String getDisease() {
        return disease;
    }

    @Override
    public void displayDetails() {
        System.out.println("\nPatient ID: " + patientId);
        super.displayDetails();
        System.out.println("Disease: " + disease);
    }
}