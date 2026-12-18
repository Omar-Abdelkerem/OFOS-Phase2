package controller;

import model.Customer;
import model.Database;
import model.User;

public class AuthController {
    private User currentUser;

    public AuthController() {
        this.currentUser = null;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public String register(String name, String email, String phone, String password) {
        if (name == null || name.trim().isEmpty()) {
            return "Full name is required.";
        }
        if (email == null || !isValidEmail(email.trim())) {
            return "Please enter a valid email address.";
        }
        if (phone == null || phone.trim().isEmpty()) {
            return "Phone number is required.";
        }
        if (password == null || password.trim().length() < 4) {
            return "Password must be at least 4 characters.";
        }
        if (Database.findUserByEmail(email.trim()) != null) {
            return "An account with this email already exists.";
        }

        Customer newCustomer = new Customer(
            Database.nextUserId(),
            name.trim(),
            email.trim(),
            password,
            phone.trim()
        );
        Database.users.add(newCustomer);
        Database.addActivity("New customer registered: " + newCustomer.getEmail());
        return "OK";
    }

    public String login(String email, String password) {
        if (email == null || email.trim().isEmpty() || password == null || password.isEmpty()) {
            return "Email and password are required.";
        }
        User user = Database.findUserByEmail(email.trim());
        if (user == null || !user.getPassword().equals(password)) {
            return "Invalid email or password.";
        }
        if (!user.isActive()) {
            return "This account is suspended. Please contact an administrator.";
        }
        currentUser = user;
        Database.addActivity("User logged in: " + user.getEmail() + " (" + user.getRoleName() + ")");
        return "OK";
    }

    public void logout() {
        if (currentUser != null) {
            Database.addActivity("User logged out: " + currentUser.getEmail());
            currentUser = null;
        }
    }

    private boolean isValidEmail(String email) {
        int atIndex = email.indexOf('@');
        int dotIndex = email.lastIndexOf('.');
        return atIndex > 0 && dotIndex > atIndex + 1 && dotIndex < email.length() - 1;
    }
}
