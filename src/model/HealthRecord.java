package model;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class HealthRecord {

    private int id;
    private int patientId;
    private int doctorId;
    private Integer appointmentId;
    private String patientName;
    private String doctorName;
    private LocalDate recordDate;
    private String diagnosis;
    private String symptoms;
    private String treatment;
    private String prescription;
    private String bloodPressure;
    private Integer heartRate;
    private Double temperature;
    private Double weight;
    private Double height;
    private String notes;
    private LocalDateTime createdAt;

    public HealthRecord() {}

    // Getters
    public int getId()                  { return id; }
    public int getPatientId()           { return patientId; }
    public int getDoctorId()            { return doctorId; }
    public Integer getAppointmentId()   { return appointmentId; }
    public String getPatientName()      { return patientName; }
    public String getDoctorName()       { return doctorName; }
    public LocalDate getRecordDate()    { return recordDate; }
    public String getDiagnosis()        { return diagnosis; }
    public String getSymptoms()         { return symptoms; }
    public String getTreatment()        { return treatment; }
    public String getPrescription()     { return prescription; }
    public String getBloodPressure()    { return bloodPressure; }
    public Integer getHeartRate()       { return heartRate; }
    public Double getTemperature()      { return temperature; }
    public Double getWeight()           { return weight; }
    public Double getHeight()           { return height; }
    public String getNotes()            { return notes; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    // Setters
    public void setId(int id)                           { this.id = id; }
    public void setPatientId(int patientId)             { this.patientId = patientId; }
    public void setDoctorId(int doctorId)               { this.doctorId = doctorId; }
    public void setAppointmentId(Integer appointmentId) { this.appointmentId = appointmentId; }
    public void setPatientName(String patientName)      { this.patientName = patientName; }
    public void setDoctorName(String doctorName)        { this.doctorName = doctorName; }
    public void setRecordDate(LocalDate recordDate)     { this.recordDate = recordDate; }
    public void setDiagnosis(String diagnosis)          { this.diagnosis = diagnosis; }
    public void setSymptoms(String symptoms)            { this.symptoms = symptoms; }
    public void setTreatment(String treatment)          { this.treatment = treatment; }
    public void setPrescription(String prescription)    { this.prescription = prescription; }
    public void setBloodPressure(String bloodPressure)  { this.bloodPressure = bloodPressure; }
    public void setHeartRate(Integer heartRate)         { this.heartRate = heartRate; }
    public void setTemperature(Double temperature)      { this.temperature = temperature; }
    public void setWeight(Double weight)                { this.weight = weight; }
    public void setHeight(Double height)                { this.height = height; }
    public void setNotes(String notes)                  { this.notes = notes; }
    public void setCreatedAt(LocalDateTime createdAt)   { this.createdAt = createdAt; }
}
