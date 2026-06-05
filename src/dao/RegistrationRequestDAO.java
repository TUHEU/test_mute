package dao;

import model.Doctor;
import model.Patient;
import model.RegistrationRequest;
import model.User;
import util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RegistrationRequestDAO {

    private Connection getConn() {
        return DatabaseConnection.getInstance().getConnection();
    }

    // Save a new registration request
    public int insert(RegistrationRequest r) {
        String sql = "INSERT INTO registration_requests " +
                     "(username, password, role, email, phone, first_name, last_name, extra_info) " +
                     "VALUES (?,?,?,?,?,?,?,?)";
        try (PreparedStatement ps = getConn().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, r.getUsername());
            ps.setString(2, r.getPassword());
            ps.setString(3, r.getRole());
            ps.setString(4, r.getEmail());
            ps.setString(5, r.getPhone());
            ps.setString(6, r.getFirstName());
            ps.setString(7, r.getLastName());
            ps.setString(8, r.getExtraInfo());
            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            System.out.println("RegistrationRequestDAO.insert error: " + e.getMessage());
        }
        return -1;
    }

    // Get all pending requests (Admin sees all; Doctor sees only PATIENT requests)
    public List<RegistrationRequest> findPending(boolean doctorOnly) {
        List<RegistrationRequest> list = new ArrayList<>();
        String sql = "SELECT * FROM registration_requests WHERE status='PENDING'" +
                     (doctorOnly ? " AND role='PATIENT'" : "") +
                     " ORDER BY created_at ASC";
        try (Statement st = getConn().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            System.out.println("RegistrationRequestDAO.findPending error: " + e.getMessage());
        }
        return list;
    }

    public int countPending(boolean doctorOnly) {
        String sql = "SELECT COUNT(*) FROM registration_requests WHERE status='PENDING'" +
                     (doctorOnly ? " AND role='PATIENT'" : "");
        try (Statement st = getConn().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            System.out.println("RegistrationRequestDAO.countPending error: " + e.getMessage());
        }
        return 0;
    }

    // Approve: create user + patient/doctor record, mark request approved
    public boolean approve(RegistrationRequest req, int reviewerId) {
        Connection conn = getConn();
        try {
            conn.setAutoCommit(false);

            // 1. Create user account
            UserDAO userDAO = new UserDAO();
            User u = new User();
            u.setUsername(req.getUsername());
            u.setPassword(req.getPassword());
            u.setRole(req.getRole());
            u.setEmail(req.getEmail());
            u.setPhone(req.getPhone());
            int userId = userDAO.insert(u);
            if (userId < 0) { conn.rollback(); return false; }

            // 2. Create patient or doctor profile from extra_info
            if ("PATIENT".equals(req.getRole())) {
                Patient p = new Patient();
                p.setUserId(userId);
                p.setFirstName(req.getFirstName());
                p.setLastName(req.getLastName());
                p.setGender(extractField(req.getExtraInfo(), "gender"));
                p.setBloodType(extractField(req.getExtraInfo(), "bloodType"));
                p.setAddress(extractField(req.getExtraInfo(), "address"));
                p.setPhone(req.getPhone());
                p.setEmail(req.getEmail());
                new PatientDAO().insert(p);
            } else if ("DOCTOR".equals(req.getRole())) {
                Doctor d = new Doctor();
                d.setUserId(userId);
                d.setFirstName(req.getFirstName());
                d.setLastName(req.getLastName());
                d.setLicenseNumber(extractField(req.getExtraInfo(), "license"));
                d.setBio(extractField(req.getExtraInfo(), "bio"));
                String specIdStr = extractField(req.getExtraInfo(), "specId");
                d.setSpecializationId(specIdStr.isEmpty() ? 1 : Integer.parseInt(specIdStr));
                String expStr = extractField(req.getExtraInfo(), "experience");
                d.setYearsExperience(expStr.isEmpty() ? 0 : Integer.parseInt(expStr));
                new DoctorDAO().insert(d);
            }

            // 3. Mark approved
            String sql = "UPDATE registration_requests SET status='APPROVED', reviewed_by=?, reviewed_at=NOW() WHERE id=?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, reviewerId);
                ps.setInt(2, req.getId());
                ps.executeUpdate();
            }

            conn.commit();
            return true;
        } catch (Exception e) {
            try { conn.rollback(); } catch (Exception ignored) {}
            System.out.println("RegistrationRequestDAO.approve error: " + e.getMessage());
            return false;
        } finally {
            try { conn.setAutoCommit(true); } catch (Exception ignored) {}
        }
    }

    // Reject: just mark as rejected
    public boolean reject(int requestId, int reviewerId) {
        String sql = "UPDATE registration_requests SET status='REJECTED', reviewed_by=?, reviewed_at=NOW() WHERE id=?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, reviewerId);
            ps.setInt(2, requestId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("RegistrationRequestDAO.reject error: " + e.getMessage());
            return false;
        }
    }

    // Check if username or email already taken in requests or users
    public boolean usernameExists(String username) {
        String sql = "SELECT COUNT(*) FROM registration_requests WHERE username=? AND status='PENDING'";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();
            if (rs.next() && rs.getInt(1) > 0) return true;
        } catch (SQLException e) { /* ignore */ }
        return false;
    }

    // Simple key=value extractor for extra_info string: "key1=val1;key2=val2"
    public static String extractField(String extraInfo, String key) {
        if (extraInfo == null || extraInfo.isEmpty()) return "";
        for (String part : extraInfo.split(";")) {
            String[] kv = part.split("=", 2);
            if (kv.length == 2 && kv[0].trim().equals(key)) return kv[1].trim();
        }
        return "";
    }

    private RegistrationRequest mapRow(ResultSet rs) throws SQLException {
        RegistrationRequest r = new RegistrationRequest();
        r.setId(rs.getInt("id"));
        r.setUsername(rs.getString("username"));
        r.setPassword(rs.getString("password"));
        r.setRole(rs.getString("role"));
        r.setEmail(rs.getString("email"));
        r.setPhone(rs.getString("phone"));
        r.setFirstName(rs.getString("first_name"));
        r.setLastName(rs.getString("last_name"));
        r.setExtraInfo(rs.getString("extra_info"));
        r.setStatus(rs.getString("status"));
        r.setReviewedBy(rs.getInt("reviewed_by"));
        Timestamp ra = rs.getTimestamp("reviewed_at");
        if (ra != null) r.setReviewedAt(ra.toLocalDateTime());
        Timestamp ca = rs.getTimestamp("created_at");
        if (ca != null) r.setCreatedAt(ca.toLocalDateTime());
        return r;
    }
}
