package controller;

import java.util.ArrayList;
import model.Notification;
import model.User;

public class NotificationController {
    private AuthController authController;

    public NotificationController(AuthController authController) {
        this.authController = authController;
    }

    // Returns notifications with unread items first.
    public ArrayList<Notification> getNotifications(User user) {
        ArrayList<Notification> ordered = new ArrayList<Notification>();
        if (user == null || authController.getCurrentUser() != user) {
            return ordered;
        }
        ArrayList<Notification> all = user.getNotifications();
        for (int i = all.size() - 1; i >= 0; i--) {
            if (!all.get(i).isRead()) {
                ordered.add(all.get(i));
            }
        }
        for (int i = all.size() - 1; i >= 0; i--) {
            if (all.get(i).isRead()) {
                ordered.add(all.get(i));
            }
        }
        return ordered;
    }

    public String markAsRead(User user, int notificationId) {
        if (user == null || authController.getCurrentUser() != user) {
            return "Access denied.";
        }
        ArrayList<Notification> list = user.getNotifications();
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getId() == notificationId) {
                list.get(i).setRead(true);
                return "OK";
            }
        }
        return "Notification not found.";
    }

    public String markAllAsRead(User user) {
        if (user == null || authController.getCurrentUser() != user) {
            return "Access denied.";
        }
        ArrayList<Notification> list = user.getNotifications();
        for (int i = 0; i < list.size(); i++) {
            list.get(i).setRead(true);
        }
        return "OK";
    }
}
