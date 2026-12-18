package model;

import java.util.ArrayList;

// Abstract base class for all registered users in the system.
public abstract class User {
    private int id;
    private String fullName;
    private String email;
    private String password;
    private String phone;
    private boolean active;
    private ArrayList<Notification> notifications;

    public User(int id, String fullName, String email, String password, String phone) {
        this.id = id;
        this.fullName = fullName;
        this.email = email;
        this.password = password;
        this.phone = phone;
        this.active = true;
        this.notifications = new ArrayList<Notification>();
    }

    public abstract String getRoleName();

    public void addNotification(String message) {
        Notification notification = new Notification(
            Database.nextNotificationId(),
            message,
            Database.now()
        );
        notifications.add(notification);
    }

    public int getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public ArrayList<Notification> getNotifications() {
        return notifications;
    }
}
