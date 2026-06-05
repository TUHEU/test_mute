package model;

public class DoctorSchedule {

    private int     id;
    private int     doctorId;
    private String  doctorName;
    private String  dayOfWeek;
    private String  startTime;
    private String  endTime;
    private boolean available;

    public DoctorSchedule() {}

    // Getters
    public int     getId()           { return id; }
    public int     getDoctorId()     { return doctorId; }
    public String  getDoctorName()   { return doctorName; }
    public String  getDayOfWeek()    { return dayOfWeek; }
    public String  getStartTime()    { return startTime; }
    public String  getEndTime()      { return endTime; }
    public boolean isAvailable()     { return available; }

    // Setters
    public void setId(int id)                    { this.id = id; }
    public void setDoctorId(int doctorId)        { this.doctorId = doctorId; }
    public void setDoctorName(String doctorName) { this.doctorName = doctorName; }
    public void setDayOfWeek(String dayOfWeek)   { this.dayOfWeek = dayOfWeek; }
    public void setStartTime(String startTime)   { this.startTime = startTime; }
    public void setEndTime(String endTime)       { this.endTime = endTime; }
    public void setAvailable(boolean available)  { this.available = available; }

    @Override
    public String toString() {
        return dayOfWeek + "  " + startTime + " - " + endTime;
    }
}
