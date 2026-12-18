package controller;

import java.util.ArrayList;
import model.Administrator;
import model.Database;
import model.Report;
import model.Restaurant;
import model.RestaurantStaff;
import model.User;

public class AdminController {
    private AuthController authController;

    public AdminController(AuthController authController) {
        this.authController = authController;
    }

    private Administrator getLoggedInAdmin() {
        User user = authController.getCurrentUser();
        if (user instanceof Administrator && user.isActive()) {
            return (Administrator) user;
        }
        return null;
    }

    // FR-28: Manage User Accounts
    public ArrayList<User> getAllUsers() {
        if (getLoggedInAdmin() == null) {
            return new ArrayList<User>();
        }
        return Database.users;
    }

    public String suspendUser(int userId) {
        Administrator admin = getLoggedInAdmin();
        if (admin == null) {
            return "Access denied. Administrator role required.";
        }
        User target = Database.findUserById(userId);
        if (target == null) {
            return "User not found.";
        }
        if (target == admin) {
            return "You cannot suspend your own administrator account.";
        }
        if (!target.isActive()) {
            return "User is already suspended.";
        }
        target.setActive(false);
        Database.addActivity("Admin " + admin.getEmail() + " suspended user " + target.getEmail());
        return "OK";
    }

    public String reactivateUser(int userId) {
        Administrator admin = getLoggedInAdmin();
        if (admin == null) {
            return "Access denied. Administrator role required.";
        }
        User target = Database.findUserById(userId);
        if (target == null) {
            return "User not found.";
        }
        if (target.isActive()) {
            return "User is already active.";
        }
        target.setActive(true);
        Database.addActivity("Admin " + admin.getEmail() + " reactivated user " + target.getEmail());
        return "OK";
    }

    // FR-29: Approve and Manage Restaurants
    public ArrayList<Restaurant> getAllRestaurants() {
        if (getLoggedInAdmin() == null) {
            return new ArrayList<Restaurant>();
        }
        return Database.restaurants;
    }

    public ArrayList<Restaurant> getPendingRestaurants() {
        ArrayList<Restaurant> pending = new ArrayList<Restaurant>();
        if (getLoggedInAdmin() == null) {
            return pending;
        }
        for (int i = 0; i < Database.restaurants.size(); i++) {
            Restaurant r = Database.restaurants.get(i);
            if ("PENDING".equals(r.getApprovalStatus())) {
                pending.add(r);
            }
        }
        return pending;
    }

    public String approveRestaurant(int restaurantId) {
        return updateRestaurantApproval(restaurantId, "APPROVED");
    }

    public String rejectRestaurant(int restaurantId) {
        return updateRestaurantApproval(restaurantId, "REJECTED");
    }

    public String suspendRestaurant(int restaurantId) {
        return updateRestaurantApproval(restaurantId, "SUSPENDED");
    }

    private String updateRestaurantApproval(int restaurantId, String newStatus) {
        Administrator admin = getLoggedInAdmin();
        if (admin == null) {
            return "Access denied. Administrator role required.";
        }
        Restaurant restaurant = Database.findRestaurantById(restaurantId);
        if (restaurant == null) {
            return "Restaurant not found.";
        }
        restaurant.setApprovalStatus(newStatus);
        ArrayList<RestaurantStaff> staffList = Database.findStaffForRestaurant(restaurant);
        for (int i = 0; i < staffList.size(); i++) {
            staffList.get(i).addNotification("Restaurant '" + restaurant.getName() + "' status changed to " + newStatus + ".");
        }
        Database.addActivity("Admin " + admin.getEmail() + " set restaurant '" + restaurant.getName() + "' to " + newStatus);
        return "OK";
    }

    // FR-27: Review and Resolve Reports
    public ArrayList<Report> getReports() {
        if (getLoggedInAdmin() == null) {
            return new ArrayList<Report>();
        }
        return Database.reports;
    }

    public String resolveReport(int reportId) {
        return handleReport(reportId, "RESOLVED");
    }

    public String dismissReport(int reportId) {
        return handleReport(reportId, "DISMISSED");
    }

    private String handleReport(int reportId, String newStatus) {
        Administrator admin = getLoggedInAdmin();
        if (admin == null) {
            return "Access denied. Administrator role required.";
        }
        Report report = Database.findReportById(reportId);
        if (report == null) {
            return "Report not found.";
        }
        if (!"OPEN".equals(report.getStatus())) {
            return "Report #" + reportId + " is already " + report.getStatus() + ".";
        }
        report.setStatus(newStatus);
        report.setResolvedAt(Database.now());
        report.setReviewedBy(admin);
        report.getCustomer().addNotification("Your problem report #" + report.getId() + " has been marked as " + newStatus + ".");
        Database.addActivity("Admin " + admin.getEmail() + " marked report #" + report.getId() + " as " + newStatus);
        return "OK";
    }

    // FR-30: View System Activity
    public ArrayList<String> getActivityLog() {
        if (getLoggedInAdmin() == null) {
            return new ArrayList<String>();
        }
        return Database.activityLog;
    }

    public ArrayList<String> getActivityLog(String filter) {
        ArrayList<String> filtered = new ArrayList<String>();
        if (getLoggedInAdmin() == null) {
            return filtered;
        }
        String keyword = filter == null ? "" : filter.trim().toLowerCase();
        for (int i = 0; i < Database.activityLog.size(); i++) {
            String entry = Database.activityLog.get(i);
            if (keyword.isEmpty() || entry.toLowerCase().contains(keyword)) {
                filtered.add(entry);
            }
        }
        return filtered;
    }
}
