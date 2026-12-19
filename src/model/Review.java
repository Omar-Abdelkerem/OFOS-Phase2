package model;

public class Review {
    private int id;
    private Customer customer;
    private Restaurant restaurant;
    private Order order;
    private int rating;
    private String comment;
    private String createdAt;

    public Review(int id, Customer customer, Restaurant restaurant, Order order, int rating, String comment, String createdAt) {
        this.id = id;
        this.customer = customer;
        this.restaurant = restaurant;
        this.order = order;
        this.rating = rating;
        this.comment = comment;
        this.createdAt = createdAt;
    }

    public int getId() {
        return id;
    }

    public Customer getCustomer() {
        return customer;
    }

    public Restaurant getRestaurant() {
        return restaurant;
    }

    public Order getOrder() {
        return order;
    }

    public int getRating() {
        return rating;
    }

    public String getComment() {
        return comment;
    }

    public String getCreatedAt() {
        return createdAt;
    }
}
