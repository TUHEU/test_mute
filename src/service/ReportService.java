package service;

import dao.AppointmentDAO;
import dao.DoctorDAO;
import dao.HealthRecordDAO;
import dao.PatientDAO;
import model.Appointment;
import model.Doctor;
import model.HealthRecord;
import model.Patient;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * ReportService generates plain-text (.txt) reports that can be
 * opened in any text editor or printed.
 *
 * Three report types:
 *   1. Patient Report — full patient details + health history
 *   2. Appointments Report — list of all appointments with status
 *   3. Doctor Report — doctor roster with specialization + contact
 *
 * Why plain text? It works with zero external libraries and is
 * easy to read and explain. Swap the writer for iText if you need PDF.
 */
public class ReportService {

    private final PatientDAO     patientDAO     = new PatientDAO();
    private final DoctorDAO      doctorDAO      = new DoctorDAO();
    private final AppointmentDAO appointmentDAO = new AppointmentDAO();
    private final HealthRecordDAO recordDAO     = new HealthRecordDAO();

    private static final DateTimeFormatter DT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final DateTimeFormatter D  = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final String LINE          = "=".repeat(70);
    private static final String DASH          = "-".repeat(70);

    // ─────────────────────────────────────────────────────────────────────────
    // 1. PATIENT REPORT
    // ─────────────────────────────────────────────────────────────────────────
    /**
     * Writes a full report for one patient:
     * personal info + all their health records.
     *
     * @param patientId  the patient's DB id
     * @param outputPath  full file path, e.g. "C:/Reports/patient_1.txt"
     * @return true if the file was written successfully
     */
    public boolean generatePatientReport(int patientId, String outputPath) {
        Patient p = patientDAO.findById(patientId);
        if (p == null) return false;

        List<HealthRecord> records = recordDAO.findByPatient(patientId);

        try (PrintWriter pw = new PrintWriter(new FileWriter(outputPath))) {

            pw.println(LINE);
            pw.println("       HEALTH ASSISTANCE SYSTEM — PATIENT REPORT");
            pw.println("       Generated: " + LocalDateTime.now().format(DT));
            pw.println(LINE);
            pw.println();

            pw.println("PATIENT INFORMATION");
            pw.println(DASH);
            pw.printf("%-20s %s%n",  "Full Name:",      p.getFullName());
            pw.printf("%-20s %s%n",  "Date of Birth:",  p.getDateOfBirth() != null ? p.getDateOfBirth().format(D) : "N/A");
            pw.printf("%-20s %s%n",  "Age:",            p.getAge() + " years");
            pw.printf("%-20s %s%n",  "Gender:",         nvl(p.getGender()));
            pw.printf("%-20s %s%n",  "Blood Type:",     nvl(p.getBloodType()));
            pw.printf("%-20s %s%n",  "Phone:",          nvl(p.getPhone()));
            pw.printf("%-20s %s%n",  "Email:",          nvl(p.getEmail()));
            pw.printf("%-20s %s%n",  "Address:",        nvl(p.getAddress()));
            pw.printf("%-20s %s%n",  "Insurance No.:",  nvl(p.getInsuranceNumber()));
            pw.printf("%-20s %s%n",  "Emergency Contact:", nvl(p.getEmergencyContact()));
            pw.printf("%-20s %s%n",  "Emergency Phone:",   nvl(p.getEmergencyPhone()));
            pw.println();

            pw.println("HEALTH RECORDS  (" + records.size() + " record(s))");
            pw.println(DASH);

            if (records.isEmpty()) {
                pw.println("  No health records on file.");
            } else {
                for (HealthRecord r : records) {
                    pw.println();
                    pw.println("  Date       : " + r.getRecordDate().format(D));
                    pw.println("  Doctor     : " + nvl(r.getDoctorName()));
                    pw.println("  Diagnosis  : " + nvl(r.getDiagnosis()));
                    pw.println("  Symptoms   : " + nvl(r.getSymptoms()));
                    pw.println("  Treatment  : " + nvl(r.getTreatment()));
                    pw.println("  Prescription: " + nvl(r.getPrescription()));
                    pw.println("  Vitals     : BP=" + nvl(r.getBloodPressure()) +
                                              "  HR=" + (r.getHeartRate()   != null ? r.getHeartRate() + " bpm" : "N/A") +
                                              "  Temp=" + (r.getTemperature() != null ? r.getTemperature() + "°C"  : "N/A") +
                                              "  Wt=" + (r.getWeight()      != null ? r.getWeight() + " kg"    : "N/A"));
                    pw.println("  " + DASH.substring(0, 50));
                }
            }

            pw.println();
            pw.println(LINE);
            pw.println("  END OF REPORT — Health Assistance System");
            pw.println(LINE);

            return true;

        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // 2. APPOINTMENTS REPORT
    // ─────────────────────────────────────────────────────────────────────────
    /**
     * Writes a summary of all appointments grouped by status.
     */
    public boolean generateAppointmentsReport(String outputPath) {
        List<Appointment> all = appointmentDAO.findAll();

        try (PrintWriter pw = new PrintWriter(new FileWriter(outputPath))) {

            pw.println(LINE);
            pw.println("       HEALTH ASSISTANCE SYSTEM — APPOINTMENTS REPORT");
            pw.println("       Generated: " + LocalDateTime.now().format(DT));
            pw.println(LINE);
            pw.println();

            long scheduled = all.stream().filter(a -> "SCHEDULED".equals(a.getStatus())).count();
            long completed = all.stream().filter(a -> "COMPLETED".equals(a.getStatus())).count();
            long cancelled = all.stream().filter(a -> "CANCELLED".equals(a.getStatus())).count();
            long noShow    = all.stream().filter(a -> "NO_SHOW".equals(a.getStatus())).count();

            pw.println("SUMMARY");
            pw.println(DASH);
            pw.printf("  Total Appointments : %d%n", all.size());
            pw.printf("  Scheduled          : %d%n", scheduled);
            pw.printf("  Completed          : %d%n", completed);
            pw.printf("  Cancelled          : %d%n", cancelled);
            pw.printf("  No Show            : %d%n", noShow);
            pw.println();

            pw.println("APPOINTMENT DETAILS");
            pw.println(DASH);
            pw.printf("%-5s %-22s %-22s %-12s %-8s %-12s%n",
                      "#", "Patient", "Doctor", "Date", "Time", "Status");
            pw.println(DASH);

            int i = 1;
            for (Appointment a : all) {
                pw.printf("%-5d %-22s %-22s %-12s %-8s %-12s%n",
                    i++,
                    truncate(a.getPatientName(), 21),
                    truncate(a.getDoctorName(),  21),
                    a.getAppointmentDate().format(D),
                    a.getAppointmentTime().toString().substring(0, 5),
                    a.getStatus());
            }

            pw.println();
            pw.println(LINE);
            pw.println("  END OF REPORT — Health Assistance System");
            pw.println(LINE);

            return true;

        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // 3. DOCTOR ROSTER REPORT
    // ─────────────────────────────────────────────────────────────────────────
    public boolean generateDoctorReport(String outputPath) {
        List<Doctor> doctors = doctorDAO.findAll();

        try (PrintWriter pw = new PrintWriter(new FileWriter(outputPath))) {

            pw.println(LINE);
            pw.println("       HEALTH ASSISTANCE SYSTEM — DOCTOR ROSTER");
            pw.println("       Generated: " + LocalDateTime.now().format(DT));
            pw.println(LINE);
            pw.println();
            pw.printf("  Total Doctors: %d%n%n", doctors.size());
            pw.println(DASH);

            for (Doctor d : doctors) {
                pw.println("  " + d.getFullName());
                pw.println("    Specialization : " + nvl(d.getSpecializationName()));
                pw.println("    License #      : " + nvl(d.getLicenseNumber()));
                pw.println("    Experience     : " + d.getYearsExperience() + " years");
                pw.printf ("    Fee            : $%.2f per consultation%n", d.getConsultationFee());
                pw.println("    Email          : " + nvl(d.getEmail()));
                pw.println("    Phone          : " + nvl(d.getPhone()));
                pw.println();
            }

            pw.println(LINE);
            pw.println("  END OF REPORT — Health Assistance System");
            pw.println(LINE);

            return true;

        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Helpers
    // ─────────────────────────────────────────────────────────────────────────
    private String nvl(String s) { return (s == null || s.isBlank()) ? "N/A" : s; }

    private String truncate(String s, int max) {
        if (s == null) return "";
        return s.length() <= max ? s : s.substring(0, max - 1) + "…";
    }
}
