package model;

import java.time.LocalDateTime;

public class User {

    private int id;
    private String username;
    private String password;
    private String role;      // PATIENT, DOCTOR, ADMIN
    private String email;
    private String phone;
    private boolean active;
    private LocalDateTime createdAt;

    public User() {}

    // Getters
    public int getId()               { return id; }
    public String getUsername()      { return username; }
    public String getPassword()      { return password; }
    public String getRole()          { return role; }
    public String getEmail()         { return email; }
    public String getPhone()         { return phone; }
    public boolean isActive()        { return active; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    // Setters
    public void setId(int id)                    { this.id = id; }
    public void setUsername(String username)     { this.username = username; }
    public void setPassword(String password)     { this.password = password; }
    public void setRole(String role)             { this.role = role; }
    public void setEmail(String email)           { this.email = email; }
    public void setPhone(String phone)           { this.phone = phone; }
    public void setActive(boolean active)        { this.active = active; }
    public void setCreatedAt(LocalDateTime t)    { this.createdAt = t; }

    // Role checks
    public boolean isAdmin()   { return "ADMIN".equals(role); }
    public boolean isDoctor()  { return "DOCTOR".equals(role); }
    public boolean isPatient() { return "PATIENT".equals(role); }

    @Override
    public String toString() { return username + " (" + role + ")"; }
}
