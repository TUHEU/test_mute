package model;

import java.time.LocalDate;

public class Patient {

    private int id;
    private int userId;
    private String firstName;
    private String lastName;
    private LocalDate dateOfBirth;
    private String gender;
    private String bloodType;
    private String address;
    private String emergencyContact;
    private String emergencyPhone;
    private String insuranceNumber;
    private String email;
    private String phone;

    public Patient() {}

    // Getters
    public int getId()                   { return id; }
    public int getUserId()               { return userId; }
    public String getFirstName()         { return firstName; }
    public String getLastName()          { return lastName; }
    public LocalDate getDateOfBirth()    { return dateOfBirth; }
    public String getGender()            { return gender; }
    public String getBloodType()         { return bloodType; }
    public String getAddress()           { return address; }
    public String getEmergencyContact()  { return emergencyContact; }
    public String getEmergencyPhone()    { return emergencyPhone; }
    public String getInsuranceNumber()   { return insuranceNumber; }
    public String getEmail()             { return email; }
    public String getPhone()             { return phone; }

    // Setters
    public void setId(int id)                           { this.id = id; }
    public void setUserId(int userId)                   { this.userId = userId; }
    public void setFirstName(String firstName)          { this.firstName = firstName; }
    public void setLastName(String lastName)            { this.lastName = lastName; }
    public void setDateOfBirth(LocalDate dateOfBirth)   { this.dateOfBirth = dateOfBirth; }
    public void setGender(String gender)                { this.gender = gender; }
    public void setBloodType(String bloodType)          { this.bloodType = bloodType; }
    public void setAddress(String address)              { this.address = address; }
    public void setEmergencyContact(String ec)          { this.emergencyContact = ec; }
    public void setEmergencyPhone(String ep)            { this.emergencyPhone = ep; }
    public void setInsuranceNumber(String in)           { this.insuranceNumber = in; }
    public void setEmail(String email)                  { this.email = email; }
    public void setPhone(String phone)                  { this.phone = phone; }

    // Helper methods
    public String getFullName() { return firstName + " " + lastName; }

    public int getAge() {
        if (dateOfBirth == null) return 0;
        return LocalDate.now().getYear() - dateOfBirth.getYear();
    }

    @Override
    public String toString() { return getFullName(); }
}
