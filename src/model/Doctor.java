package model;

public class Doctor {

    private int id;
    private int userId;
    private String firstName;
    private String lastName;
    private int specializationId;
    private String specializationName;
    private String licenseNumber;
    private int yearsExperience;
    private double consultationFee;
    private String bio;
    private String email;
    private String phone;

    public Doctor() {}

    // Getters
    public int getId()                   { return id; }
    public int getUserId()               { return userId; }
    public String getFirstName()         { return firstName; }
    public String getLastName()          { return lastName; }
    public int getSpecializationId()     { return specializationId; }
    public String getSpecializationName(){ return specializationName; }
    public String getLicenseNumber()     { return licenseNumber; }
    public int getYearsExperience()      { return yearsExperience; }
    public double getConsultationFee()   { return consultationFee; }
    public String getBio()               { return bio; }
    public String getEmail()             { return email; }
    public String getPhone()             { return phone; }

    // Setters
    public void setId(int id)                           { this.id = id; }
    public void setUserId(int userId)                   { this.userId = userId; }
    public void setFirstName(String firstName)          { this.firstName = firstName; }
    public void setLastName(String lastName)            { this.lastName = lastName; }
    public void setSpecializationId(int sid)            { this.specializationId = sid; }
    public void setSpecializationName(String sn)        { this.specializationName = sn; }
    public void setLicenseNumber(String ln)             { this.licenseNumber = ln; }
    public void setYearsExperience(int ye)              { this.yearsExperience = ye; }
    public void setConsultationFee(double cf)           { this.consultationFee = cf; }
    public void setBio(String bio)                      { this.bio = bio; }
    public void setEmail(String email)                  { this.email = email; }
    public void setPhone(String phone)                  { this.phone = phone; }

    public String getFullName() { return "Dr. " + firstName + " " + lastName; }

    @Override
    public String toString() { return getFullName() + " - " + specializationName; }
}
