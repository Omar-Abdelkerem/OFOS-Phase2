package model;

public class Report {
    private int id;
    private Customer customer;
    private Order order;
    private Restaurant restaurant;
    private String reason;
    private String description;
    private String status;
    private String createdAt;
    private String resolvedAt;
    private Administrator reviewedBy;

    public Report(int id, Customer customer, Order order, Restaurant restaurant, String reason, String description, String createdAt) {
        this.id = id;
        this.customer = customer;
        this.order = order;
        this.restaurant = restaurant;
        this.reason = reason;
        this.description = description;
        this.status = "OPEN";
        this.createdAt = createdAt;
        this.resolvedAt = "";
        this.reviewedBy = null;
    }

    public int getId() {
        return id;
    }

    public Customer getCustomer() {
        return customer;
    }

    public Order getOrder() {
        return order;
    }

    public Restaurant getRestaurant() {
        return restaurant;
    }

    public String getReason() {
        return reason;
    }

    public String getDescription() {
        return description;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public String getResolvedAt() {
        return resolvedAt;
    }

    public void setResolvedAt(String resolvedAt) {
        this.resolvedAt = resolvedAt;
    }

    public Administrator getReviewedBy() {
        return reviewedBy;
    }

    public void setReviewedBy(Administrator reviewedBy) {
        this.reviewedBy = reviewedBy;
    }
}
