package util;

import model.User;

public class SessionManager {

    private static SessionManager instance;
    private User currentUser;
    private Object currentProfile; // holds Patient or Doctor object

    private SessionManager() {}

    public static SessionManager getInstance() {
        if (instance == null) {
            instance = new SessionManager();
        }
        return instance;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public void setCurrentUser(User user) {
        this.currentUser = user;
    }

    public Object getCurrentProfile() {
        return currentProfile;
    }

    public void setCurrentProfile(Object profile) {
        this.currentProfile = profile;
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }

    public void logout() {
        currentUser = null;
        currentProfile = null;
    }
}
