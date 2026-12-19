package model;

public class RestaurantStaff extends User {
    private Restaurant restaurant;

    public RestaurantStaff(int id, String fullName, String email, String password, String phone, Restaurant restaurant) {
        super(id, fullName, email, password, phone);
        this.restaurant = restaurant;
    }

    public String getRoleName() {
        return "Restaurant Staff";
    }

    public Restaurant getRestaurant() {
        return restaurant;
    }

    public void setRestaurant(Restaurant restaurant) {
        this.restaurant = restaurant;
    }
}
