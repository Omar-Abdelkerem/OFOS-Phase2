package model;

import java.util.ArrayList;

public class Restaurant {
    private int id;
    private String name;
    private String description;
    private String cuisineType;
    private String address;
    private String phone;
    private boolean open;
    private String approvalStatus;
    private ArrayList<MenuItem> menuItems;
    private ArrayList<Review> reviews;

    public Restaurant(int id, String name, String description, String cuisineType, String address, String phone,
                      boolean open, String approvalStatus) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.cuisineType = cuisineType;
        this.address = address;
        this.phone = phone;
        this.open = open;
        this.approvalStatus = approvalStatus;
        this.menuItems = new ArrayList<MenuItem>();
        this.reviews = new ArrayList<Review>();
    }

    public MenuItem findMenuItem(int id) {
        for (int i = 0; i < menuItems.size(); i++) {
            if (menuItems.get(i).getId() == id) {
                return menuItems.get(i);
            }
        }
        return null;
    }

    public double getAverageRating() {
        if (reviews.isEmpty()) {
            return 0.0;
        }
        int sum = 0;
        for (int i = 0; i < reviews.size(); i++) {
            sum = sum + reviews.get(i).getRating();
        }
        return (double) sum / reviews.size();
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCuisineType() {
        return cuisineType;
    }

    public void setCuisineType(String cuisineType) {
        this.cuisineType = cuisineType;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public boolean isOpen() {
        return open;
    }

    public void setOpen(boolean open) {
        this.open = open;
    }

    public String getApprovalStatus() {
        return approvalStatus;
    }

    public void setApprovalStatus(String approvalStatus) {
        this.approvalStatus = approvalStatus;
    }

    public ArrayList<MenuItem> getMenuItems() {
        return menuItems;
    }

    public ArrayList<Review> getReviews() {
        return reviews;
    }

    public String toString() {
        return name;
    }
}
