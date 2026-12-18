package model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

// In-memory data store for the prototype. Holds all lists, id counters, and seed data.
public class Database {
    public static ArrayList<User> users = new ArrayList<User>();
    public static ArrayList<Restaurant> restaurants = new ArrayList<Restaurant>();
    public static ArrayList<Order> orders = new ArrayList<Order>();
    public static ArrayList<Delivery> deliveries = new ArrayList<Delivery>();
    public static ArrayList<Report> reports = new ArrayList<Report>();
    public static ArrayList<String> activityLog = new ArrayList<String>();

    private static int userIdCounter = 1;
    private static int addressIdCounter = 1;
    private static int restaurantIdCounter = 1;
    private static int menuItemIdCounter = 1;
    private static int orderIdCounter = 1;
    private static int paymentIdCounter = 1;
    private static int deliveryIdCounter = 1;
    private static int reviewIdCounter = 1;
    private static int notificationIdCounter = 1;
    private static int reportIdCounter = 1;

    private static DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static String now() {
        return LocalDateTime.now().format(formatter);
    }

    public static int nextUserId() { return userIdCounter++; }
    public static int nextAddressId() { return addressIdCounter++; }
    public static int nextRestaurantId() { return restaurantIdCounter++; }
    public static int nextMenuItemId() { return menuItemIdCounter++; }
    public static int nextOrderId() { return orderIdCounter++; }
    public static int nextPaymentId() { return paymentIdCounter++; }
    public static int nextDeliveryId() { return deliveryIdCounter++; }
    public static int nextReviewId() { return reviewIdCounter++; }
    public static int nextNotificationId() { return notificationIdCounter++; }
    public static int nextReportId() { return reportIdCounter++; }

    public static void addActivity(String text) {
        activityLog.add(now() + " | " + text);
    }

    public static void reset() {
        users.clear();
        restaurants.clear();
        orders.clear();
        deliveries.clear();
        reports.clear();
        activityLog.clear();
        userIdCounter = 1;
        addressIdCounter = 1;
        restaurantIdCounter = 1;
        menuItemIdCounter = 1;
        orderIdCounter = 1;
        paymentIdCounter = 1;
        deliveryIdCounter = 1;
        reviewIdCounter = 1;
        notificationIdCounter = 1;
        reportIdCounter = 1;
    }

    public static void loadSeedData() {
        reset();

        // Administrator
        Administrator admin = new Administrator(nextUserId(), "System Admin", "admin@ofos.com", "admin123", "01000000001");
        users.add(admin);

        // Customer with one default address
        Customer customer = new Customer(nextUserId(), "Omar Ahmed", "customer@ofos.com", "1234", "01012345678");
        Address defaultAddress = new Address(
            nextAddressId(), "Home", "15 El-Tahrir St", "6th of October", "Giza", "Near Gate 2", true
        );
        customer.addAddress(defaultAddress);
        users.add(customer);

        // Restaurants (2 APPROVED, 1 PENDING)
        Restaurant pizzaPlace = new Restaurant(
            nextRestaurantId(), "Pizza Corner", "Fresh stone-baked pizzas and garlic bread",
            "Italian", "12 Central Axis, 6th of October", "01111111111", true, "APPROVED"
        );
        pizzaPlace.getMenuItems().add(new MenuItem(nextMenuItemId(), "Margherita Pizza", "Tomato sauce and mozzarella", "Pizza", 95.0, true));
        pizzaPlace.getMenuItems().add(new MenuItem(nextMenuItemId(), "Pepperoni Pizza", "Classic beef pepperoni", "Pizza", 130.0, true));
        pizzaPlace.getMenuItems().add(new MenuItem(nextMenuItemId(), "BBQ Chicken Pizza", "Grilled chicken with BBQ sauce", "Pizza", 145.0, true));
        pizzaPlace.getMenuItems().add(new MenuItem(nextMenuItemId(), "Garlic Bread", "Toasted bread with garlic butter", "Sides", 45.0, true));
        pizzaPlace.getMenuItems().add(new MenuItem(nextMenuItemId(), "Truffle Mushroom Pizza", "Seasonal truffle special", "Pizza", 150.0, false));
        restaurants.add(pizzaPlace);

        Restaurant burgerPlace = new Restaurant(
            nextRestaurantId(), "Burger House", "Chargrilled beef burgers and crispy fries",
            "American", "8 Mall Road, Sheikh Zayed", "01122222222", true, "APPROVED"
        );
        burgerPlace.getMenuItems().add(new MenuItem(nextMenuItemId(), "Classic Beef Burger", "Beef patty, cheddar, lettuce, sauce", "Burgers", 110.0, true));
        burgerPlace.getMenuItems().add(new MenuItem(nextMenuItemId(), "Double Cheese Burger", "Two patties with double cheddar", "Burgers", 140.0, true));
        burgerPlace.getMenuItems().add(new MenuItem(nextMenuItemId(), "Crispy Chicken Burger", "Fried chicken breast with coleslaw", "Burgers", 100.0, true));
        burgerPlace.getMenuItems().add(new MenuItem(nextMenuItemId(), "French Fries", "Golden salted fries", "Sides", 40.0, true));
        restaurants.add(burgerPlace);

        Restaurant pendingPlace = new Restaurant(
            nextRestaurantId(), "Sushi Zen", "Fresh sushi rolls and Japanese bowls",
            "Japanese", "25 Nile Corniche, Maadi", "01133333333", true, "PENDING"
        );
        pendingPlace.getMenuItems().add(new MenuItem(nextMenuItemId(), "California Roll", "Crab, avocado, cucumber (8 pcs)", "Sushi", 120.0, true));
        pendingPlace.getMenuItems().add(new MenuItem(nextMenuItemId(), "Salmon Nigiri", "Fresh salmon over rice (4 pcs)", "Sushi", 135.0, true));
        pendingPlace.getMenuItems().add(new MenuItem(nextMenuItemId(), "Chicken Teriyaki Bowl", "Rice bowl with glazed chicken", "Bowls", 115.0, true));
        pendingPlace.getMenuItems().add(new MenuItem(nextMenuItemId(), "Miso Soup", "Traditional warm miso soup", "Soup", 55.0, true));
        restaurants.add(pendingPlace);

        // One RestaurantStaff per restaurant
        users.add(new RestaurantStaff(nextUserId(), "Marco Staff", "pizza@ofos.com", "1234", "01211111111", pizzaPlace));
        users.add(new RestaurantStaff(nextUserId(), "Karim Staff", "burger@ofos.com", "1234", "01222222222", burgerPlace));
        users.add(new RestaurantStaff(nextUserId(), "Kenji Staff", "pending@ofos.com", "1234", "01233333333", pendingPlace));

        // Two DeliveryDrivers
        users.add(new DeliveryDriver(nextUserId(), "Hassan Driver", "driver1@ofos.com", "1234", "01511111111"));
        users.add(new DeliveryDriver(nextUserId(), "Tarek Driver", "driver2@ofos.com", "1234", "01522222222"));

        addActivity("System initialized with seed data.");
    }

    public static User findUserByEmail(String email) {
        if (email == null) {
            return null;
        }
        for (int i = 0; i < users.size(); i++) {
            if (users.get(i).getEmail().equalsIgnoreCase(email.trim())) {
                return users.get(i);
            }
        }
        return null;
    }

    public static User findUserById(int id) {
        for (int i = 0; i < users.size(); i++) {
            if (users.get(i).getId() == id) {
                return users.get(i);
            }
        }
        return null;
    }

    public static Restaurant findRestaurantById(int id) {
        for (int i = 0; i < restaurants.size(); i++) {
            if (restaurants.get(i).getId() == id) {
                return restaurants.get(i);
            }
        }
        return null;
    }

    public static Order findOrderById(int id) {
        for (int i = 0; i < orders.size(); i++) {
            if (orders.get(i).getId() == id) {
                return orders.get(i);
            }
        }
        return null;
    }

    public static Delivery findDeliveryById(int id) {
        for (int i = 0; i < deliveries.size(); i++) {
            if (deliveries.get(i).getId() == id) {
                return deliveries.get(i);
            }
        }
        return null;
    }

    public static Report findReportById(int id) {
        for (int i = 0; i < reports.size(); i++) {
            if (reports.get(i).getId() == id) {
                return reports.get(i);
            }
        }
        return null;
    }

    public static DeliveryDriver findFirstActiveDriver() {
        for (int i = 0; i < users.size(); i++) {
            User u = users.get(i);
            if (u instanceof DeliveryDriver && u.isActive()) {
                return (DeliveryDriver) u;
            }
        }
        return null;
    }

    public static ArrayList<RestaurantStaff> findStaffForRestaurant(Restaurant restaurant) {
        ArrayList<RestaurantStaff> result = new ArrayList<RestaurantStaff>();
        for (int i = 0; i < users.size(); i++) {
            User u = users.get(i);
            if (u instanceof RestaurantStaff) {
                RestaurantStaff staff = (RestaurantStaff) u;
                if (staff.getRestaurant() == restaurant) {
                    result.add(staff);
                }
            }
        }
        return result;
    }
}
