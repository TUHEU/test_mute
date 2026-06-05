package model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class Appointment {

    private int id;
    private int patientId;
    private int doctorId;
    private String patientName;
    private String doctorName;
    private LocalDate appointmentDate;
    private LocalTime appointmentTime;
    private int durationMinutes;
    private String status;   // SCHEDULED, COMPLETED, CANCELLED, NO_SHOW
    private String reason;
    private String notes;
    private LocalDateTime createdAt;

    public Appointment() {}

    // Getters
    public int getId()                      { return id; }
    public int getPatientId()               { return patientId; }
    public int getDoctorId()                { return doctorId; }
    public String getPatientName()          { return patientName; }
    public String getDoctorName()           { return doctorName; }
    public LocalDate getAppointmentDate()   { return appointmentDate; }
    public LocalTime getAppointmentTime()   { return appointmentTime; }
    public int getDurationMinutes()         { return durationMinutes; }
    public String getStatus()               { return status; }
    public String getReason()               { return reason; }
    public String getNotes()                { return notes; }
    public LocalDateTime getCreatedAt()     { return createdAt; }

    // Setters
    public void setId(int id)                               { this.id = id; }
    public void setPatientId(int patientId)                 { this.patientId = patientId; }
    public void setDoctorId(int doctorId)                   { this.doctorId = doctorId; }
    public void setPatientName(String patientName)          { this.patientName = patientName; }
    public void setDoctorName(String doctorName)            { this.doctorName = doctorName; }
    public void setAppointmentDate(LocalDate date)          { this.appointmentDate = date; }
    public void setAppointmentTime(LocalTime time)          { this.appointmentTime = time; }
    public void setDurationMinutes(int durationMinutes)     { this.durationMinutes = durationMinutes; }
    public void setStatus(String status)                    { this.status = status; }
    public void setReason(String reason)                    { this.reason = reason; }
    public void setNotes(String notes)                      { this.notes = notes; }
    public void setCreatedAt(LocalDateTime createdAt)       { this.createdAt = createdAt; }

    @Override
    public String toString() {
        return patientName + " -> " + doctorName + " on " + appointmentDate;
    }
}
