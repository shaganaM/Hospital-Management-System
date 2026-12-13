
import java.util.ArrayList;
import java.util.Scanner;

public class Main {

    static Scanner sc = new Scanner(System.in);

    static ArrayList<Patient> patients = new ArrayList<>();
    static ArrayList<Doctor> doctors = new ArrayList<>();
    static ArrayList<Appointment> appointments = new ArrayList<>();

    static int patientCounter = 101;
    static int appointmentCounter = 1;

    public static void main(String[] args) {

        // Adding sample doctors
        doctors.add(new Doctor(1, "Arun", 40, "Male",
                "Cardiologist", 500));

        doctors.add(new Doctor(2, "Priya", 35, "Female",
                "Neurologist", 600));

        doctors.add(new Doctor(3, "Kumar", 45, "Male",
                "General Physician", 300));

        int choice;

        do {
            System.out.println("\n================================");
            System.out.println("   HOSPITAL MANAGEMENT SYSTEM");
            System.out.println("================================");
            System.out.println("1. Patient Registration");
            System.out.println("2. View Patients");
            System.out.println("3. View Doctors");
            System.out.println("4. Book Appointment");
            System.out.println("5. View Appointments");
            System.out.println("6. Generate Bill");
            System.out.println("7. Search Patient");
            System.out.println("8. Exit");

            System.out.print("Enter your choice: ");

            choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {

                case 1:
                    registerPatient();
                    break;

                case 2:
                    viewPatients();
                    break;

                case 3:
                    viewDoctors();
                    break;

                case 4:
                    bookAppointment();
                    break;

                case 5:
                    viewAppointments();
                    break;

                case 6:
                    generateBill();
                    break;

                case 7:
                    searchPatient();
                    break;

                case 8:
                    System.out.println("Thank you for using our system!");
                    break;

                default:
                    System.out.println("Invalid choice!");
            }

        } while (choice != 8);

        sc.close();
    }

    // Patient Registration
    public static void registerPatient() {

        System.out.print("Enter Patient Name: ");
        String name = sc.nextLine();

        System.out.print("Enter Age: ");
        int age = sc.nextInt();
        sc.nextLine();

        System.out.print("Enter Gender: ");
        String gender = sc.nextLine();

        System.out.print("Enter Disease: ");
        String disease = sc.nextLine();

        Patient p = new Patient(patientCounter++,
                name, age, gender, disease);

        patients.add(p);

        System.out.println("Patient Registered Successfully!");
        System.out.println("Patient ID: " + p.getPatientId());
    }

    // View Patients
    public static void viewPatients() {

        if (patients.isEmpty()) {
            System.out.println("No patients registered.");
            return;
        }

        for (Patient p : patients) {
            p.displayDetails();
        }
    }

    // View Doctors
    public static void viewDoctors() {

        for (Doctor d : doctors) {
            d.displayDetails();
        }
    }

    // Book Appointment
    public static void bookAppointment() {

        if (patients.isEmpty()) {
            System.out.println("Register a patient first.");
            return;
        }

        viewPatients();

        System.out.print("\nEnter Patient ID: ");
        int pid = sc.nextInt();
        sc.nextLine();

        Patient selectedPatient = null;

        for (Patient p : patients) {
            if (p.getPatientId() == pid) {
                selectedPatient = p;
                break;
            }
        }

        if (selectedPatient == null) {
            System.out.println("Patient not found!");
            return;
        }

        viewDoctors();

        System.out.print("\nEnter Doctor ID: ");
        int did = sc.nextInt();
        sc.nextLine();

        Doctor selectedDoctor = null;

        for (Doctor d : doctors) {
            if (d.getDoctorId() == did) {
                selectedDoctor = d;
                break;
            }
        }

        if (selectedDoctor == null) {
            System.out.println("Doctor not found!");
            return;
        }

        System.out.print("Enter Appointment Date (DD-MM-YYYY): ");
        String date = sc.nextLine();

        Appointment a = new Appointment(
                appointmentCounter++,
                selectedPatient,
                selectedDoctor,
                date
        );

        appointments.add(a);

        System.out.println("Appointment Booked Successfully!");
    }

    // View Appointments
    public static void viewAppointments() {

        if (appointments.isEmpty()) {
            System.out.println("No appointments available.");
            return;
        }

        for (Appointment a : appointments) {
            a.displayAppointment();
        }
    }

    // Generate Bill
    public static void generateBill() {

        System.out.print("Enter Patient ID: ");
        int pid = sc.nextInt();

        System.out.print("Enter Doctor ID: ");
        int did = sc.nextInt();

        Patient selectedPatient = null;
        Doctor selectedDoctor = null;

        for (Patient p : patients) {
            if (p.getPatientId() == pid) {
                selectedPatient = p;
                break;
            }
        }

        for (Doctor d : doctors) {
            if (d.getDoctorId() == did) {
                selectedDoctor = d;
                break;
            }
        }

        if (selectedPatient == null || selectedDoctor == null) {
            System.out.println("Invalid Patient ID or Doctor ID!");
            return;
        }

        Billing billing = new Billing();
        Payment payment = billing;

        double total = payment.calculateAmount(
                selectedDoctor.getConsultationFee(), 200
        );

        billing.generateBill(selectedPatient, selectedDoctor);
    }

    // Search Patient
    public static void searchPatient() {

        System.out.print("Enter Patient ID: ");
        int id = sc.nextInt();

        for (Patient p : patients) {

            if (p.getPatientId() == id) {
                System.out.println("Patient Found!");
                p.displayDetails();
                return;
            }
        }

        System.out.println("Patient Not Found!");
    }
}