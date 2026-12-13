
import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.io.IOException;
import java.util.*;

public class HospitalWebApp {

    static final String[] FILES = {
        "patients.txt", "doctors.txt", "appointments.txt",
        "prescriptions.txt", "bills.txt", "medicines.txt",
        "labreports.txt"
    };

    public static void main(String[] args) throws Exception {

        HttpServer server = HttpServer.create(
            new InetSocketAddress(8080), 0
        );

        // HOME PAGE
        server.createContext("/", e -> {
            String body =
                "<h1>Hospital Management System</h1>" +
                "<p>Select your dashboard</p>" +
                "<div class='grid'>" +
                "<a class='card' href='/admin'>Admin Dashboard</a>" +
                "<a class='card' href='/doctor'>Doctor Dashboard</a>" +
                "<a class='card' href='/patient'>Patient Dashboard</a>" +
                "</div>";

            page(e, "Hospital Management", body);
        });

        // ADMIN DASHBOARD
        server.createContext("/admin", e -> {

            String body = "<h1>Admin Dashboard</h1>";

            body += "<div class='grid'>" +
                card("Total Patients", count("patients.txt")) +
                card("Total Doctors", count("doctors.txt")) +
                card("Appointments", count("appointments.txt")) +
                card("Bills", count("bills.txt")) +
                "</div>";

            body += "<h2>Register Doctor</h2>" +
                "<form action='/add-doctor' method='post'>" +
                "<input name='name' placeholder='Doctor Name' required>" +
                "<input name='specialization' placeholder='Specialization' required>" +
                "<input name='phone' placeholder='Phone Number' required>" +
                "<button>Register Doctor</button></form>";

            body += "<h2>Registered Doctors</h2>" +
                table("doctors.txt", "Doctor,Specialization,Phone");

            body += "<h2>Registered Patients</h2>" +
                table("patients.txt", "Name,Age,Gender,Phone");

            body += "<h2>Appointments</h2>" +
                table("appointments.txt", "Patient,Doctor,Date,Reason");

            body += "<h2>Billing</h2>" +
                "<form action='/add-bill' method='post'>" +
                "<input name='patient' placeholder='Patient Name' required>" +
                "<input name='amount' type='number' min='0' placeholder='Amount' required>" +
                "<input name='status' placeholder='Payment Status' required>" +
                "<button>Create Bill</button></form>" +
                table("bills.txt", "Patient,Amount,Status");

            body += "<h2>Pharmacy Inventory</h2>" +
                "<form action='/add-medicine' method='post'>" +
                "<input name='medicine' placeholder='Medicine Name' required>" +
                "<input name='quantity' type='number' min='0' placeholder='Quantity' required>" +
                "<button>Add Medicine</button></form>" +
                table("medicines.txt", "Medicine,Quantity");

            body += "<h2>Laboratory Reports</h2>" +
                table("labreports.txt", "Patient,Test,Result");

            body += "<p><a href='/'>Home</a></p>";

            page(e, "Admin Dashboard", body);
        });

        // DOCTOR DASHBOARD
        server.createContext("/doctor", e -> {

            String body = "<h1>Doctor Dashboard</h1>";

            body += "<h2>Appointments</h2>" +
                table("appointments.txt", "Patient,Doctor,Date,Reason");

            body += "<h2>Add Prescription</h2>" +
                "<form action='/add-prescription' method='post'>" +
                "<input name='patient' placeholder='Patient Name' required>" +
                "<input name='doctor' placeholder='Doctor Name' required>" +
                "<input name='medicine' placeholder='Medicine' required>" +
                "<input name='instructions' placeholder='Instructions' required>" +
                "<button>Save Prescription</button></form>";

            body += "<h2>Patient Prescriptions</h2>" +
                table("prescriptions.txt", "Patient,Doctor,Medicine,Instructions");

            body += "<h2>Add Laboratory Report</h2>" +
                "<form action='/add-lab' method='post'>" +
                "<input name='patient' placeholder='Patient Name' required>" +
                "<input name='test' placeholder='Test Name' required>" +
                "<input name='result' placeholder='Result' required>" +
                "<button>Save Report</button></form>";

            body += "<h2>Laboratory Reports</h2>" +
                table("labreports.txt", "Patient,Test,Result");

            body += "<p><a href='/'>Home</a></p>";

            page(e, "Doctor Dashboard", body);
        });

        // PATIENT DASHBOARD
        server.createContext("/patient", e -> {

            String body = "<h1>Patient Dashboard</h1>";

            body += "<h2>Patient Registration</h2>" +
                "<form action='/register' method='post'>" +
                "<input name='name' placeholder='Patient Name' required>" +
                "<input name='age' type='number' min='1' max='120' placeholder='Age' required>" +
                "<input name='gender' placeholder='Gender' required>" +
                "<input name='phone' placeholder='Phone Number' required>" +
                "<button>Register Patient</button></form>";

            body += "<h2>Book Appointment</h2>" +
                "<form action='/book' method='post'>" +
                "<input name='patient' placeholder='Patient Name' required>" +
                "<input name='doctor' placeholder='Doctor Name' required>" +
                "<input name='date' type='date' required>" +
                "<input name='reason' placeholder='Reason for Appointment' required>" +
                "<button>Book Appointment</button></form>";

            body += "<h2>Available Doctors</h2>" +
                table("doctors.txt", "Doctor,Specialization,Phone");

            body += "<h2>Appointments</h2>" +
                table("appointments.txt", "Patient,Doctor,Date,Reason");

            body += "<h2>Prescriptions</h2>" +
                table("prescriptions.txt", "Patient,Doctor,Medicine,Instructions");

            body += "<h2>Bills</h2>" +
                table("bills.txt", "Patient,Amount,Status");

            body += "<h2>Laboratory Reports</h2>" +
                table("labreports.txt", "Patient,Test,Result");

            body += "<p><a href='/'>Home</a></p>";

            page(e, "Patient Dashboard", body);
        });

        // REGISTER PATIENT
        server.createContext("/register", e -> {
            Map<String, String> d = readForm(e);

            String age = d.getOrDefault("age", "");

            try {
                int a = Integer.parseInt(age);

                if (a < 1 || a > 120 ||
                    !valid(d, "name", "gender", "phone")) {
                    message(e, "Invalid patient details");
                    return;
                }
            } catch (NumberFormatException ex) {
                message(e, "Enter a valid age");
                return;
            }

            save("patients.txt", d, "name", "age", "gender", "phone");
            message(e, "Patient registered successfully!");
        });

        // ADD DOCTOR
        server.createContext("/add-doctor", e -> {
            Map<String, String> d = readForm(e);

            if (!valid(d, "name", "specialization", "phone")) {
                message(e, "Enter all doctor details");
                return;
            }

            save("doctors.txt", d, "name", "specialization", "phone");
            message(e, "Doctor registered successfully!");
        });

        // BOOK APPOINTMENT
        server.createContext("/book", e -> {
            Map<String, String> d = readForm(e);

            if (!valid(d, "patient", "doctor", "date", "reason")) {
                message(e, "Enter all appointment details");
                return;
            }

            save("appointments.txt", d, "patient", "doctor", "date", "reason");
            message(e, "Appointment booked successfully!");
        });

        // ADD PRESCRIPTION
        server.createContext("/add-prescription", e -> {
            Map<String, String> d = readForm(e);

            if (!valid(d, "patient", "doctor", "medicine", "instructions")) {
                message(e, "Enter all prescription details");
                return;
            }

            save("prescriptions.txt", d,
                "patient", "doctor", "medicine", "instructions");

            message(e, "Prescription saved successfully!");
        });

        // ADD BILL
        server.createContext("/add-bill", e -> {
            Map<String, String> d = readForm(e);

            if (!valid(d, "patient", "amount", "status")) {
                message(e, "Enter all billing details");
                return;
            }

            try {
                if (Double.parseDouble(d.get("amount")) < 0) {
                    message(e, "Enter a valid amount");
                    return;
                }
            } catch (NumberFormatException ex) {
                message(e, "Enter a valid amount");
                return;
            }

            save("bills.txt", d, "patient", "amount", "status");
            message(e, "Bill created successfully!");
        });

        // ADD MEDICINE
        server.createContext("/add-medicine", e -> {
            Map<String, String> d = readForm(e);

            if (!valid(d, "medicine", "quantity")) {
                message(e, "Enter medicine details");
                return;
            }

            try {
                if (Integer.parseInt(d.get("quantity")) < 0) {
                    message(e, "Enter a valid quantity");
                    return;
                }
            } catch (NumberFormatException ex) {
                message(e, "Enter a valid quantity");
                return;
            }

            save("medicines.txt", d, "medicine", "quantity");
            message(e, "Medicine added successfully!");
        });

        // ADD LAB REPORT
        server.createContext("/add-lab", e -> {
            Map<String, String> d = readForm(e);

            if (!valid(d, "patient", "test", "result")) {
                message(e, "Enter all laboratory details");
                return;
            }

            save("labreports.txt", d, "patient", "test", "result");
            message(e, "Laboratory report saved!");
        });

        server.start();

        System.out.println("Hospital Management System Started!");
        System.out.println("Open http://localhost:8080");
    }

    // SAVE DATA TO FILE
    static void save(String file, Map<String, String> data,
                     String... fields) throws IOException {

        StringJoiner line = new StringJoiner("|");

        for (String field : fields) {
            String value = data.getOrDefault(field, "");
            value = value.replace("|", " ").replace("\n", " ");
            line.add(value);
        }

        Files.writeString(
            Paths.get(file),
            line + System.lineSeparator(),
            StandardOpenOption.CREATE,
            StandardOpenOption.APPEND
        );
    }

    // READ FORM DATA
    static Map<String, String> readForm(HttpExchange e)
            throws IOException {

        String body = new String(
            e.getRequestBody().readAllBytes(),
            StandardCharsets.UTF_8
        );

        Map<String, String> data = new HashMap<>();

        for (String item : body.split("&")) {
            String[] pair = item.split("=", 2);

            if (pair.length == 2) {
                data.put(
                    URLDecoder.decode(pair[0], StandardCharsets.UTF_8),
                    URLDecoder.decode(pair[1], StandardCharsets.UTF_8)
                );
            }
        }

        return data;
    }

    static boolean valid(Map<String, String> d, String... fields) {
        for (String field : fields) {
            if (d.getOrDefault(field, "").isBlank()) {
                return false;
            }
        }
        return true;
    }

    // DISPLAY TABLE
    static String table(String file, String headings) throws IOException {

        StringBuilder html = new StringBuilder("<table><tr>");

        for (String h : headings.split(",")) {
            html.append("<th>").append(escape(h)).append("</th>");
        }

        html.append("</tr>");

        Path path = Paths.get(file);

        if (Files.exists(path)) {
            for (String line : Files.readAllLines(path)) {
                html.append("<tr>");

                for (String value : line.split("\\|", -1)) {
                    html.append("<td>")
                        .append(escape(value))
                        .append("</td>");
                }

                html.append("</tr>");
            }
        }

        html.append("</table>");
        return html.toString();
    }

    static long count(String file) throws IOException {
        Path path = Paths.get(file);
        return Files.exists(path) ? Files.lines(path).count() : 0;
    }

    static String card(String name, long value) {
        return "<div class='card'><h3>" + escape(name) +
            "</h3><h2>" + value + "</h2></div>";
    }

    // COMPLETE HTML PAGE
    static void page(HttpExchange e, String title, String body)
            throws IOException {

        String html =
            "<!DOCTYPE html><html><head><meta charset='UTF-8'>" +
            "<title>" + escape(title) + "</title>" +
            "<style>" +
            "body{font-family:Arial;background:#edf3f8;margin:0;color:#263445;}" +
            "header{background:#087e8b;color:white;padding:20px;text-align:center;}" +
            "main{max-width:1100px;margin:25px auto;padding:20px;}" +
            "h1,h2{text-align:center;color:#087e8b;}" +
            "form,.card{background:white;padding:20px;margin:15px auto;" +
            "border-radius:10px;box-shadow:0 2px 8px #ccd5dd;}" +
            "form{max-width:500px;}" +
            "input{box-sizing:border-box;width:100%;padding:12px;" +
            "margin:8px 0;border:1px solid #ccc;border-radius:5px;}" +
            "button{background:#087e8b;color:white;border:0;padding:12px 20px;" +
            "border-radius:5px;cursor:pointer;width:100%;}" +
            "table{border-collapse:collapse;width:100%;background:white;margin:15px 0;}" +
            "th,td{border:1px solid #ddd;padding:12px;text-align:left;}" +
            "th{background:#087e8b;color:white;}" +
            ".grid{display:grid;grid-template-columns:repeat(auto-fit,minmax(200px,1fr));gap:15px;}" +
            ".card{text-align:center;text-decoration:none;color:#087e8b;}" +
            "a{color:#087e8b;}" +
            "</style></head><body>" +
            "<header><h2 style='color:white'>HOSPITAL MANAGEMENT SYSTEM</h2></header>" +
            "<main>" + body + "</main></body></html>";

        byte[] bytes = html.getBytes(StandardCharsets.UTF_8);

        e.getResponseHeaders().set(
            "Content-Type", "text/html; charset=UTF-8"
        );

        e.sendResponseHeaders(200, bytes.length);
        e.getResponseBody().write(bytes);
        e.close();
    }

    static void message(HttpExchange e, String msg) throws IOException {
        page(e, "Hospital Management", "<h1>" + escape(msg) +
            "</h1><p style='text-align:center'><a href='javascript:history.back()'>Go Back</a> | " +
            "<a href='/'>Home</a></p>");
    }

    static String escape(String value) {
        return value.replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&#39;");
    }
}
