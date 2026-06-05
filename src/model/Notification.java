package model;

import java.time.LocalDateTime;

public class Notification {

    private int id;
    private int userId;
    private String title;
    private String message;
    private boolean read;
    private String type;
    private LocalDateTime createdAt;

    public Notification() {}

    public Notification(int userId, String title, String message, String type) {
        this.userId  = userId;
        this.title   = title;
        this.message = message;
        this.type    = type;
    }

    // Getters
    public int getId()               { return id; }
    public int getUserId()           { return userId; }
    public String getTitle()         { return title; }
    public String getMessage()       { return message; }
    public boolean isRead()          { return read; }
    public String getType()          { return type; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    // Setters
    public void setId(int id)                       { this.id = id; }
    public void setUserId(int userId)               { this.userId = userId; }
    public void setTitle(String title)              { this.title = title; }
    public void setMessage(String message)          { this.message = message; }
    public void setRead(boolean read)               { this.read = read; }
    public void setType(String type)                { this.type = type; }
    public void setCreatedAt(LocalDateTime ca)      { this.createdAt = ca; }
}
