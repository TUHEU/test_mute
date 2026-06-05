package dao;

import model.DoctorSchedule;
import util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DoctorScheduleDAO {

    private Connection getConn() {
        return DatabaseConnection.getInstance().getConnection();
    }

    // Save a new schedule slot - returns new id
    public int insert(DoctorSchedule s) {
        String sql = "INSERT INTO doctor_schedules (doctor_id, day_of_week, start_time, end_time, is_available) " +
                     "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = getConn().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, s.getDoctorId());
            ps.setString(2, s.getDayOfWeek());
            ps.setString(3, s.getStartTime());
            ps.setString(4, s.getEndTime());
            ps.setBoolean(5, s.isAvailable());
            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            System.out.println("DoctorScheduleDAO.insert error: " + e.getMessage());
        }
        return -1;
    }

    // Update an existing schedule slot
    public boolean update(DoctorSchedule s) {
        String sql = "UPDATE doctor_schedules SET day_of_week=?, start_time=?, end_time=?, is_available=? WHERE id=?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, s.getDayOfWeek());
            ps.setString(2, s.getStartTime());
            ps.setString(3, s.getEndTime());
            ps.setBoolean(4, s.isAvailable());
            ps.setInt(5, s.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("DoctorScheduleDAO.update error: " + e.getMessage());
            return false;
        }
    }

    // Delete a schedule slot
    public boolean delete(int id) {
        String sql = "DELETE FROM doctor_schedules WHERE id=?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("DoctorScheduleDAO.delete error: " + e.getMessage());
            return false;
        }
    }

    // Get all schedule slots for one doctor
    public List<DoctorSchedule> findByDoctor(int doctorId) {
        List<DoctorSchedule> list = new ArrayList<>();
        String sql = "SELECT ds.*, CONCAT('Dr. ', d.first_name, ' ', d.last_name) AS doctor_name " +
                     "FROM doctor_schedules ds " +
                     "JOIN doctors d ON ds.doctor_id = d.id " +
                     "WHERE ds.doctor_id = ? " +
                     "ORDER BY FIELD(ds.day_of_week, 'MONDAY','TUESDAY','WEDNESDAY','THURSDAY','FRIDAY','SATURDAY','SUNDAY')";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, doctorId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapSchedule(rs));
        } catch (SQLException e) {
            System.out.println("DoctorScheduleDAO.findByDoctor error: " + e.getMessage());
        }
        return list;
    }

    // Get all schedule slots for all doctors
    public List<DoctorSchedule> findAll() {
        List<DoctorSchedule> list = new ArrayList<>();
        String sql = "SELECT ds.*, CONCAT('Dr. ', d.first_name, ' ', d.last_name) AS doctor_name " +
                     "FROM doctor_schedules ds " +
                     "JOIN doctors d ON ds.doctor_id = d.id " +
                     "ORDER BY d.last_name";
        try (Statement st = getConn().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapSchedule(rs));
        } catch (SQLException e) {
            System.out.println("DoctorScheduleDAO.findAll error: " + e.getMessage());
        }
        return list;
    }

    // Convert one database row into a DoctorSchedule object
    private DoctorSchedule mapSchedule(ResultSet rs) throws SQLException {
        DoctorSchedule s = new DoctorSchedule();
        s.setId(rs.getInt("id"));
        s.setDoctorId(rs.getInt("doctor_id"));
        s.setDoctorName(rs.getString("doctor_name"));
        s.setDayOfWeek(rs.getString("day_of_week"));
        // TIME comes back as HH:mm:ss — we only want HH:mm
        String start = rs.getString("start_time");
        String end   = rs.getString("end_time");
        s.setStartTime(start != null && start.length() >= 5 ? start.substring(0, 5) : start);
        s.setEndTime(end   != null && end.length()   >= 5 ? end.substring(0, 5)   : end);
        s.setAvailable(rs.getBoolean("is_available"));
        return s;
    }
}
