package dao;

import model.Patient;
import util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PatientDAO {

    private Connection getConn() {
        return DatabaseConnection.getInstance().getConnection();
    }

    // Save a new patient - returns the new id
    public int insert(Patient p) {
        String sql = "INSERT INTO patients (user_id, first_name, last_name, date_of_birth, gender, " +
                     "blood_type, address, emergency_contact, emergency_phone, insurance_number) " +
                     "VALUES (?,?,?,?,?,?,?,?,?,?)";
        try (PreparedStatement ps = getConn().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, p.getUserId());
            ps.setString(2, p.getFirstName());
            ps.setString(3, p.getLastName());
            ps.setObject(4, p.getDateOfBirth());
            ps.setString(5, p.getGender());
            ps.setString(6, p.getBloodType());
            ps.setString(7, p.getAddress());
            ps.setString(8, p.getEmergencyContact());
            ps.setString(9, p.getEmergencyPhone());
            ps.setString(10, p.getInsuranceNumber());
            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            System.out.println("PatientDAO.insert error: " + e.getMessage());
        }
        return -1;
    }

    // Update an existing patient's info
    public boolean update(Patient p) {
        String sql = "UPDATE patients SET first_name=?, last_name=?, date_of_birth=?, gender=?, " +
                     "blood_type=?, address=?, emergency_contact=?, emergency_phone=?, insurance_number=? " +
                     "WHERE id=?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, p.getFirstName());
            ps.setString(2, p.getLastName());
            ps.setObject(3, p.getDateOfBirth());
            ps.setString(4, p.getGender());
            ps.setString(5, p.getBloodType());
            ps.setString(6, p.getAddress());
            ps.setString(7, p.getEmergencyContact());
            ps.setString(8, p.getEmergencyPhone());
            ps.setString(9, p.getInsuranceNumber());
            ps.setInt(10, p.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("PatientDAO.update error: " + e.getMessage());
            return false;
        }
    }

    // Find one patient by their id
    public Patient findById(int id) {
        String sql = "SELECT p.*, u.email, u.phone FROM patients p " +
                     "JOIN users u ON p.user_id = u.id WHERE p.id=?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapPatient(rs);
        } catch (SQLException e) {
            System.out.println("PatientDAO.findById error: " + e.getMessage());
        }
        return null;
    }

    // Find patient linked to a specific user account
    public Patient findByUserId(int userId) {
        String sql = "SELECT p.*, u.email, u.phone FROM patients p " +
                     "JOIN users u ON p.user_id = u.id WHERE p.user_id=?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapPatient(rs);
        } catch (SQLException e) {
            System.out.println("PatientDAO.findByUserId error: " + e.getMessage());
        }
        return null;
    }

    // Get all patients
    public List<Patient> findAll() {
        List<Patient> list = new ArrayList<>();
        String sql = "SELECT p.*, u.email, u.phone FROM patients p " +
                     "JOIN users u ON p.user_id = u.id ORDER BY p.last_name";
        try (Statement st = getConn().createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapPatient(rs));
        } catch (SQLException e) {
            System.out.println("PatientDAO.findAll error: " + e.getMessage());
        }
        return list;
    }

    // Search patients by name or email
    public List<Patient> search(String query) {
        List<Patient> list = new ArrayList<>();
        String sql = "SELECT p.*, u.email, u.phone FROM patients p JOIN users u ON p.user_id = u.id " +
                     "WHERE p.first_name LIKE ? OR p.last_name LIKE ? OR u.email LIKE ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            String q = "%" + query + "%";
            ps.setString(1, q);
            ps.setString(2, q);
            ps.setString(3, q);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapPatient(rs));
        } catch (SQLException e) {
            System.out.println("PatientDAO.search error: " + e.getMessage());
        }
        return list;
    }

    // Delete a patient
    public boolean delete(int id) {
        String sql = "DELETE FROM patients WHERE id=?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("PatientDAO.delete error: " + e.getMessage());
            return false;
        }
    }

    // Count total patients (for dashboard)
    public int count() {
        try (Statement st = getConn().createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM patients")) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            System.out.println("PatientDAO.count error: " + e.getMessage());
        }
        return 0;
    }

    // Convert one database row into a Patient object
    private Patient mapPatient(ResultSet rs) throws SQLException {
        Patient p = new Patient();
        p.setId(rs.getInt("id"));
        p.setUserId(rs.getInt("user_id"));
        p.setFirstName(rs.getString("first_name"));
        p.setLastName(rs.getString("last_name"));
        Date dob = rs.getDate("date_of_birth");
        if (dob != null) p.setDateOfBirth(dob.toLocalDate());
        p.setGender(rs.getString("gender"));
        p.setBloodType(rs.getString("blood_type"));
        p.setAddress(rs.getString("address"));
        p.setEmergencyContact(rs.getString("emergency_contact"));
        p.setEmergencyPhone(rs.getString("emergency_phone"));
        p.setInsuranceNumber(rs.getString("insurance_number"));
        p.setEmail(rs.getString("email"));
        p.setPhone(rs.getString("phone"));
        return p;
    }
}
