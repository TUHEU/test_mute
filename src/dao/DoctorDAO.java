package dao;

import model.Doctor;
import util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DoctorDAO {

    private Connection getConn() {
        return DatabaseConnection.getInstance().getConnection();
    }

    // Base SQL reused in multiple methods
    private static final String BASE_SQL =
        "SELECT d.*, s.name AS spec_name, u.email, u.phone " +
        "FROM doctors d " +
        "LEFT JOIN specializations s ON d.specialization_id = s.id " +
        "JOIN users u ON d.user_id = u.id ";

    // Save a new doctor
    public int insert(Doctor doc) {
        String sql = "INSERT INTO doctors (user_id, first_name, last_name, specialization_id, " +
                     "license_number, years_experience, consultation_fee, bio) VALUES (?,?,?,?,?,?,?,?)";
        try (PreparedStatement ps = getConn().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, doc.getUserId());
            ps.setString(2, doc.getFirstName());
            ps.setString(3, doc.getLastName());
            ps.setInt(4, doc.getSpecializationId());
            ps.setString(5, doc.getLicenseNumber());
            ps.setInt(6, doc.getYearsExperience());
            ps.setDouble(7, doc.getConsultationFee());
            ps.setString(8, doc.getBio());
            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            System.out.println("DoctorDAO.insert error: " + e.getMessage());
        }
        return -1;
    }

    // Update an existing doctor
    public boolean update(Doctor doc) {
        String sql = "UPDATE doctors SET first_name=?, last_name=?, specialization_id=?, " +
                     "license_number=?, years_experience=?, consultation_fee=?, bio=? WHERE id=?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, doc.getFirstName());
            ps.setString(2, doc.getLastName());
            ps.setInt(3, doc.getSpecializationId());
            ps.setString(4, doc.getLicenseNumber());
            ps.setInt(5, doc.getYearsExperience());
            ps.setDouble(6, doc.getConsultationFee());
            ps.setString(7, doc.getBio());
            ps.setInt(8, doc.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("DoctorDAO.update error: " + e.getMessage());
            return false;
        }
    }

    // Find doctor by id
    public Doctor findById(int id) {
        try (PreparedStatement ps = getConn().prepareStatement(BASE_SQL + "WHERE d.id=?")) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapDoctor(rs);
        } catch (SQLException e) {
            System.out.println("DoctorDAO.findById error: " + e.getMessage());
        }
        return null;
    }

    // Find doctor linked to a specific user account
    public Doctor findByUserId(int userId) {
        try (PreparedStatement ps = getConn().prepareStatement(BASE_SQL + "WHERE d.user_id=?")) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapDoctor(rs);
        } catch (SQLException e) {
            System.out.println("DoctorDAO.findByUserId error: " + e.getMessage());
        }
        return null;
    }

    // Get all doctors
    public List<Doctor> findAll() {
        List<Doctor> list = new ArrayList<>();
        try (Statement st = getConn().createStatement();
             ResultSet rs = st.executeQuery(BASE_SQL + "ORDER BY d.last_name")) {
            while (rs.next()) list.add(mapDoctor(rs));
        } catch (SQLException e) {
            System.out.println("DoctorDAO.findAll error: " + e.getMessage());
        }
        return list;
    }

    // Search doctors by name or specialization
    public List<Doctor> search(String query) {
        List<Doctor> list = new ArrayList<>();
        String sql = BASE_SQL + "WHERE d.first_name LIKE ? OR d.last_name LIKE ? OR s.name LIKE ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            String q = "%" + query + "%";
            ps.setString(1, q); ps.setString(2, q); ps.setString(3, q);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapDoctor(rs));
        } catch (SQLException e) {
            System.out.println("DoctorDAO.search error: " + e.getMessage());
        }
        return list;
    }

    // Get all specializations (used in dropdown)
    public List<String[]> getSpecializations() {
        List<String[]> list = new ArrayList<>();
        String sql = "SELECT id, name FROM specializations ORDER BY name";
        try (Statement st = getConn().createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(new String[]{rs.getString("id"), rs.getString("name")});
        } catch (SQLException e) {
            System.out.println("DoctorDAO.getSpecializations error: " + e.getMessage());
        }
        return list;
    }

    // Delete a doctor
    public boolean delete(int id) {
        String sql = "DELETE FROM doctors WHERE id=?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("DoctorDAO.delete error: " + e.getMessage());
            return false;
        }
    }

    // Count total doctors (for dashboard)
    public int count() {
        try (Statement st = getConn().createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM doctors")) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            System.out.println("DoctorDAO.count error: " + e.getMessage());
        }
        return 0;
    }

    // Convert one database row into a Doctor object
    private Doctor mapDoctor(ResultSet rs) throws SQLException {
        Doctor d = new Doctor();
        d.setId(rs.getInt("id"));
        d.setUserId(rs.getInt("user_id"));
        d.setFirstName(rs.getString("first_name"));
        d.setLastName(rs.getString("last_name"));
        d.setSpecializationId(rs.getInt("specialization_id"));
        d.setSpecializationName(rs.getString("spec_name"));
        d.setLicenseNumber(rs.getString("license_number"));
        d.setYearsExperience(rs.getInt("years_experience"));
        d.setConsultationFee(rs.getDouble("consultation_fee"));
        d.setBio(rs.getString("bio"));
        d.setEmail(rs.getString("email"));
        d.setPhone(rs.getString("phone"));
        return d;
    }
}
