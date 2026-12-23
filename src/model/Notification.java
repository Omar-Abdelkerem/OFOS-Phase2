package model;

public class Notification {
    private int id;
    private String message;
    private String createdAt;
    private boolean read;

    public Notification(int id, String message, String createdAt) {
        this.id = id;
        this.message = message;
        this.createdAt = createdAt;
        this.read = false;
    }

    public int getId() {
        return id;
    }

    public String getMessage() {
        return message;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public boolean isRead() {
        return read;
    }

    public void setRead(boolean read) {
        this.read = read;
    }
}
