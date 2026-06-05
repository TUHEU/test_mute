package dao;

import model.Appointment;
import util.DatabaseConnection;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class AppointmentDAO {

    private Connection getConn() {
        return DatabaseConnection.getInstance().getConnection();
    }

    // Base SQL - joins patients and doctors so we get names
    private static final String BASE_SQL =
        "SELECT a.*, " +
        "CONCAT(p.first_name,' ',p.last_name) AS patient_name, " +
        "CONCAT('Dr. ',d.first_name,' ',d.last_name) AS doctor_name " +
        "FROM appointments a " +
        "JOIN patients p ON a.patient_id = p.id " +
        "JOIN doctors  d ON a.doctor_id  = d.id ";

    // Save a new appointment
    public int insert(Appointment a) {
        String sql = "INSERT INTO appointments (patient_id, doctor_id, appointment_date, " +
                     "appointment_time, duration_minutes, status, reason, notes) VALUES (?,?,?,?,?,?,?,?)";
        try (PreparedStatement ps = getConn().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, a.getPatientId());
            ps.setInt(2, a.getDoctorId());
            ps.setDate(3, Date.valueOf(a.getAppointmentDate()));
            ps.setTime(4, Time.valueOf(a.getAppointmentTime()));
            ps.setInt(5, a.getDurationMinutes());
            ps.setString(6, a.getStatus() == null ? "SCHEDULED" : a.getStatus());
            ps.setString(7, a.getReason());
            ps.setString(8, a.getNotes());
            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            System.out.println("AppointmentDAO.insert error: " + e.getMessage());
        }
        return -1;
    }

    // Change appointment status (SCHEDULED → COMPLETED / CANCELLED / NO_SHOW)
    public boolean updateStatus(int id, String status) {
        String sql = "UPDATE appointments SET status=? WHERE id=?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("AppointmentDAO.updateStatus error: " + e.getMessage());
            return false;
        }
    }

    // Get all appointments
    public List<Appointment> findAll() {
        List<Appointment> list = new ArrayList<>();
        String sql = BASE_SQL + "ORDER BY a.appointment_date DESC, a.appointment_time DESC";
        try (Statement st = getConn().createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapAppointment(rs));
        } catch (SQLException e) {
            System.out.println("AppointmentDAO.findAll error: " + e.getMessage());
        }
        return list;
    }

    // Get appointments for one patient
    public List<Appointment> findByPatient(int patientId) {
        List<Appointment> list = new ArrayList<>();
        String sql = BASE_SQL + "WHERE a.patient_id=? ORDER BY a.appointment_date DESC";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, patientId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapAppointment(rs));
        } catch (SQLException e) {
            System.out.println("AppointmentDAO.findByPatient error: " + e.getMessage());
        }
        return list;
    }

    // Get appointments for one doctor
    public List<Appointment> findByDoctor(int doctorId) {
        List<Appointment> list = new ArrayList<>();
        String sql = BASE_SQL + "WHERE a.doctor_id=? ORDER BY a.appointment_date DESC";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, doctorId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapAppointment(rs));
        } catch (SQLException e) {
            System.out.println("AppointmentDAO.findByDoctor error: " + e.getMessage());
        }
        return list;
    }

    // Get future scheduled appointments (for dashboard)
    public List<Appointment> findUpcoming() {
        List<Appointment> list = new ArrayList<>();
        String sql = BASE_SQL + "WHERE a.status='SCHEDULED' AND a.appointment_date >= ? " +
                     "ORDER BY a.appointment_date ASC, a.appointment_time ASC";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(LocalDate.now()));
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapAppointment(rs));
        } catch (SQLException e) {
            System.out.println("AppointmentDAO.findUpcoming error: " + e.getMessage());
        }
        return list;
    }

    // Get a doctor's appointments on a specific date (used for conflict detection)
    public List<Appointment> findByDoctorAndDate(int doctorId, LocalDate date) {
        List<Appointment> list = new ArrayList<>();
        String sql = BASE_SQL + "WHERE a.doctor_id=? AND a.appointment_date=? AND a.status='SCHEDULED'";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, doctorId);
            ps.setDate(2, Date.valueOf(date));
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapAppointment(rs));
        } catch (SQLException e) {
            System.out.println("AppointmentDAO.findByDoctorAndDate error: " + e.getMessage());
        }
        return list;
    }

    // Get appointments starting within the next N minutes (used by reminder thread)
    public List<Appointment> findReminderCandidates(int minutesAhead) {
        List<Appointment> list = new ArrayList<>();
        String sql = "SELECT a.*, CONCAT(p.first_name,' ',p.last_name) AS patient_name, " +
                     "CONCAT('Dr. ',d.first_name,' ',d.last_name) AS doctor_name " +
                     "FROM appointments a JOIN patients p ON a.patient_id=p.id JOIN doctors d ON a.doctor_id=d.id " +
                     "WHERE a.status='SCHEDULED' AND a.appointment_date=CURDATE() " +
                     "AND a.appointment_time BETWEEN CURTIME() AND ADDTIME(CURTIME(), ?)";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, String.format("00:%02d:00", minutesAhead));
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapAppointment(rs));
        } catch (SQLException e) {
            System.out.println("AppointmentDAO.findReminderCandidates error: " + e.getMessage());
        }
        return list;
    }

    // Count all appointments (for dashboard)
    public int count() {
        try (Statement st = getConn().createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM appointments")) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            System.out.println("AppointmentDAO.count error: " + e.getMessage());
        }
        return 0;
    }

    // Count appointments by status (for dashboard)
    public int countByStatus(String status) {
        String sql = "SELECT COUNT(*) FROM appointments WHERE status=?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, status);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            System.out.println("AppointmentDAO.countByStatus error: " + e.getMessage());
        }
        return 0;
    }

    // Convert one database row into an Appointment object
    private Appointment mapAppointment(ResultSet rs) throws SQLException {
        Appointment a = new Appointment();
        a.setId(rs.getInt("id"));
        a.setPatientId(rs.getInt("patient_id"));
        a.setDoctorId(rs.getInt("doctor_id"));
        a.setPatientName(rs.getString("patient_name"));
        a.setDoctorName(rs.getString("doctor_name"));
        a.setAppointmentDate(rs.getDate("appointment_date").toLocalDate());
        a.setAppointmentTime(rs.getTime("appointment_time").toLocalTime());
        a.setDurationMinutes(rs.getInt("duration_minutes"));
        a.setStatus(rs.getString("status"));
        a.setReason(rs.getString("reason"));
        a.setNotes(rs.getString("notes"));
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) a.setCreatedAt(ts.toLocalDateTime());
        return a;
    }
}
