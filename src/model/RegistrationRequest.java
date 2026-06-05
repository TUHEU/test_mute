package model;

import java.time.LocalDateTime;

public class RegistrationRequest {

    private int    id;
    private String username;
    private String password;
    private String role;          // PATIENT or DOCTOR
    private String email;
    private String phone;
    private String firstName;
    private String lastName;
    private String extraInfo;     // JSON-like string with role-specific fields
    private String status;        // PENDING, APPROVED, REJECTED
    private int    reviewedBy;
    private LocalDateTime reviewedAt;
    private LocalDateTime createdAt;

    public RegistrationRequest() {}

    public int    getId()           { return id; }
    public String getUsername()     { return username; }
    public String getPassword()     { return password; }
    public String getRole()         { return role; }
    public String getEmail()        { return email; }
    public String getPhone()        { return phone; }
    public String getFirstName()    { return firstName; }
    public String getLastName()     { return lastName; }
    public String getExtraInfo()    { return extraInfo; }
    public String getStatus()       { return status; }
    public int    getReviewedBy()   { return reviewedBy; }
    public LocalDateTime getReviewedAt() { return reviewedAt; }
    public LocalDateTime getCreatedAt()  { return createdAt; }

    public void setId(int id)                       { this.id = id; }
    public void setUsername(String v)               { this.username = v; }
    public void setPassword(String v)               { this.password = v; }
    public void setRole(String v)                   { this.role = v; }
    public void setEmail(String v)                  { this.email = v; }
    public void setPhone(String v)                  { this.phone = v; }
    public void setFirstName(String v)              { this.firstName = v; }
    public void setLastName(String v)               { this.lastName = v; }
    public void setExtraInfo(String v)              { this.extraInfo = v; }
    public void setStatus(String v)                 { this.status = v; }
    public void setReviewedBy(int v)                { this.reviewedBy = v; }
    public void setReviewedAt(LocalDateTime v)      { this.reviewedAt = v; }
    public void setCreatedAt(LocalDateTime v)       { this.createdAt = v; }

    public String getFullName() { return firstName + " " + lastName; }

    @Override
    public String toString() { return username + " (" + role + ") - " + status; }
}
