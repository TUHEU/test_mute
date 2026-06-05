package dao;

import model.HealthRecord;
import util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class HealthRecordDAO {

    private Connection getConn() {
        return DatabaseConnection.getInstance().getConnection();
    }

    private static final String BASE_SQL =
        "SELECT hr.*, " +
        "CONCAT(p.first_name,' ',p.last_name) AS patient_name, " +
        "CONCAT('Dr. ',d.first_name,' ',d.last_name) AS doctor_name " +
        "FROM health_records hr " +
        "JOIN patients p ON hr.patient_id = p.id " +
        "JOIN doctors  d ON hr.doctor_id  = d.id ";

    // Save a new health record
    public int insert(HealthRecord r) {
        String sql = "INSERT INTO health_records (patient_id, doctor_id, appointment_id, record_date, " +
                     "diagnosis, symptoms, treatment, prescription, blood_pressure, heart_rate, " +
                     "temperature, weight, height, notes) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
        try (PreparedStatement ps = getConn().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, r.getPatientId());
            ps.setInt(2, r.getDoctorId());
            if (r.getAppointmentId() != null) ps.setInt(3, r.getAppointmentId());
            else ps.setNull(3, Types.INTEGER);
            ps.setDate(4, Date.valueOf(r.getRecordDate()));
            ps.setString(5, r.getDiagnosis());
            ps.setString(6, r.getSymptoms());
            ps.setString(7, r.getTreatment());
            ps.setString(8, r.getPrescription());
            ps.setString(9, r.getBloodPressure());
            if (r.getHeartRate()    != null) ps.setInt(10, r.getHeartRate());    else ps.setNull(10, Types.INTEGER);
            if (r.getTemperature()  != null) ps.setDouble(11, r.getTemperature()); else ps.setNull(11, Types.DOUBLE);
            if (r.getWeight()       != null) ps.setDouble(12, r.getWeight());    else ps.setNull(12, Types.DOUBLE);
            if (r.getHeight()       != null) ps.setDouble(13, r.getHeight());    else ps.setNull(13, Types.DOUBLE);
            ps.setString(14, r.getNotes());
            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            System.out.println("HealthRecordDAO.insert error: " + e.getMessage());
        }
        return -1;
    }

    // Get all records for one patient
    public List<HealthRecord> findByPatient(int patientId) {
        List<HealthRecord> list = new ArrayList<>();
        String sql = BASE_SQL + "WHERE hr.patient_id=? ORDER BY hr.record_date DESC";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, patientId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRecord(rs));
        } catch (SQLException e) {
            System.out.println("HealthRecordDAO.findByPatient error: " + e.getMessage());
        }
        return list;
    }

    // Get all health records
    public List<HealthRecord> findAll() {
        List<HealthRecord> list = new ArrayList<>();
        String sql = BASE_SQL + "ORDER BY hr.record_date DESC";
        try (Statement st = getConn().createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRecord(rs));
        } catch (SQLException e) {
            System.out.println("HealthRecordDAO.findAll error: " + e.getMessage());
        }
        return list;
    }

    // Convert one database row into a HealthRecord object
    private HealthRecord mapRecord(ResultSet rs) throws SQLException {
        HealthRecord r = new HealthRecord();
        r.setId(rs.getInt("id"));
        r.setPatientId(rs.getInt("patient_id"));
        r.setDoctorId(rs.getInt("doctor_id"));
        int apptId = rs.getInt("appointment_id");
        if (!rs.wasNull()) r.setAppointmentId(apptId);
        r.setPatientName(rs.getString("patient_name"));
        r.setDoctorName(rs.getString("doctor_name"));
        r.setRecordDate(rs.getDate("record_date").toLocalDate());
        r.setDiagnosis(rs.getString("diagnosis"));
        r.setSymptoms(rs.getString("symptoms"));
        r.setTreatment(rs.getString("treatment"));
        r.setPrescription(rs.getString("prescription"));
        r.setBloodPressure(rs.getString("blood_pressure"));
        int hr = rs.getInt("heart_rate");       if (!rs.wasNull()) r.setHeartRate(hr);
        double t = rs.getDouble("temperature"); if (!rs.wasNull()) r.setTemperature(t);
        double w = rs.getDouble("weight");      if (!rs.wasNull()) r.setWeight(w);
        double h = rs.getDouble("height");      if (!rs.wasNull()) r.setHeight(h);
        r.setNotes(rs.getString("notes"));
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) r.setCreatedAt(ts.toLocalDateTime());
        return r;
    }
}
