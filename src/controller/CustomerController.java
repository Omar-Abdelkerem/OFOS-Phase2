package controller;

import java.util.ArrayList;
import model.Address;
import model.Cart;
import model.CartItem;
import model.Customer;
import model.Database;
import model.MenuItem;
import model.Order;
import model.OrderItem;
import model.OrderStatus;
import model.Payment;
import model.PaymentMethod;
import model.PaymentStatus;
import model.Report;
import model.Restaurant;
import model.RestaurantStaff;
import model.Review;
import model.User;

public class CustomerController {
    public static final double DELIVERY_FEE = 20.0;

    private AuthController authController;
    private Order lastCreatedOrder;

    public CustomerController(AuthController authController) {
        this.authController = authController;
        this.lastCreatedOrder = null;
    }

    private Customer getLoggedInCustomer() {
        User user = authController.getCurrentUser();
        if (user instanceof Customer && user.isActive()) {
            return (Customer) user;
        }
        return null;
    }

    public Order getLastCreatedOrder() {
        return lastCreatedOrder;
    }

    // FR-04: Manage Customer Profile
    public String updateProfile(String fullName, String phone) {
        Customer customer = getLoggedInCustomer();
        if (customer == null) {
            return "Access denied. Please log in as a customer.";
        }
        if (fullName == null || fullName.trim().isEmpty()) {
            return "Full name cannot be empty.";
        }
        if (phone == null || phone.trim().isEmpty()) {
            return "Phone number cannot be empty.";
        }
        customer.setFullName(fullName.trim());
        customer.setPhone(phone.trim());
        Database.addActivity("Customer updated profile: " + customer.getEmail());
        return "OK";
    }

    // FR-05: Manage Delivery Addresses
    public String addAddress(String label, String street, String area, String city, String instructions, boolean isDefault) {
        Customer customer = getLoggedInCustomer();
        if (customer == null) {
            return "Access denied. Please log in as a customer.";
        }
        String check = validateAddressFields(label, street, area, city);
        if (!check.equals("OK")) {
            return check;
        }
        Address address = new Address(
            Database.nextAddressId(),
            label.trim(),
            street.trim(),
            area.trim(),
            city.trim(),
            instructions == null ? "" : instructions.trim(),
            isDefault
        );
        customer.addAddress(address);
        Database.addActivity("Customer " + customer.getEmail() + " added address: " + address.getLabel());
        return "OK";
    }

    public String editAddress(int addressId, String label, String street, String area, String city, String instructions, boolean isDefault) {
        Customer customer = getLoggedInCustomer();
        if (customer == null) {
            return "Access denied. Please log in as a customer.";
        }
        Address address = customer.findAddressById(addressId);
        if (address == null) {
            return "Address not found.";
        }
        String check = validateAddressFields(label, street, area, city);
        if (!check.equals("OK")) {
            return check;
        }
        address.setLabel(label.trim());
        address.setStreet(street.trim());
        address.setArea(area.trim());
        address.setCity(city.trim());
        address.setInstructions(instructions == null ? "" : instructions.trim());
        if (isDefault) {
            setDefaultAddress(addressId);
        }
        Database.addActivity("Customer " + customer.getEmail() + " updated address #" + addressId);
        return "OK";
    }

    public String deleteAddress(int addressId) {
        Customer customer = getLoggedInCustomer();
        if (customer == null) {
            return "Access denied. Please log in as a customer.";
        }
        Address address = customer.findAddressById(addressId);
        if (address == null) {
            return "Address not found.";
        }
        // An address used by an active order cannot be deleted.
        ArrayList<Order> orders = customer.getOrders();
        for (int i = 0; i < orders.size(); i++) {
            Order order = orders.get(i);
            if (order.isActive() && order.getDeliveryAddress() == address) {
                return "Cannot delete an address used by an active order (Order #" + order.getId() + ").";
            }
        }
        customer.removeAddress(addressId);
        Database.addActivity("Customer " + customer.getEmail() + " deleted address #" + addressId);
        return "OK";
    }

    public String setDefaultAddress(int addressId) {
        Customer customer = getLoggedInCustomer();
        if (customer == null) {
            return "Access denied. Please log in as a customer.";
        }
        Address target = customer.findAddressById(addressId);
        if (target == null) {
            return "Address not found.";
        }
        ArrayList<Address> list = customer.getAddresses();
        for (int i = 0; i < list.size(); i++) {
            list.get(i).setDefault(list.get(i).getId() == addressId);
        }
        return "OK";
    }

    private String validateAddressFields(String label, String street, String area, String city) {
        if (label == null || label.trim().isEmpty()) {
            return "Address label is required.";
        }
        if (street == null || street.trim().isEmpty()) {
            return "Street is required.";
        }
        if (area == null || area.trim().isEmpty()) {
            return "Area is required.";
        }
        if (city == null || city.trim().isEmpty()) {
            return "City is required.";
        }
        return "OK";
    }

    // FR-06: Browse Restaurants (available to guests and customers)
    public ArrayList<Restaurant> getApprovedRestaurants() {
        ArrayList<Restaurant> approved = new ArrayList<Restaurant>();
        for (int i = 0; i < Database.restaurants.size(); i++) {
            Restaurant r = Database.restaurants.get(i);
            if ("APPROVED".equals(r.getApprovalStatus())) {
                approved.add(r);
            }
        }
        return approved;
    }

    // FR-07: Search and Filter Restaurants
    public ArrayList<Restaurant> searchRestaurants(String text, String cuisine, boolean onlyOpen) {
        return searchRestaurants(text, cuisine, onlyOpen, 0.0);
    }

    // Overloaded search method supporting minimum rating filter.
    public ArrayList<Restaurant> searchRestaurants(String text, String cuisine, boolean onlyOpen, double minRating) {
        ArrayList<Restaurant> approved = getApprovedRestaurants();
        ArrayList<Restaurant> matches = new ArrayList<Restaurant>();
        String query = text == null ? "" : text.trim().toLowerCase();
        String cuisineFilter = cuisine == null ? "" : cuisine.trim().toLowerCase();

        for (int i = 0; i < approved.size(); i++) {
            Restaurant r = approved.get(i);
            boolean textOk = query.isEmpty()
                || r.getName().toLowerCase().contains(query)
                || r.getCuisineType().toLowerCase().contains(query);
            boolean cuisineOk = cuisineFilter.isEmpty()
                || cuisineFilter.equals("all")
                || r.getCuisineType().toLowerCase().equals(cuisineFilter);
            boolean openOk = !onlyOpen || r.isOpen();
            boolean ratingOk = minRating <= 0.0 || r.getAverageRating() >= minRating;

            if (textOk && cuisineOk && openOk && ratingOk) {
                matches.add(r);
            }
        }
        return matches;
    }

    // FR-10: Manage Cart
    public String addToCart(Restaurant restaurant, MenuItem menuItem, int qty) {
        Customer customer = getLoggedInCustomer();
        if (customer == null) {
            return "Please log in as a customer to add items to the cart.";
        }
        if (restaurant == null || menuItem == null) {
            return "Please select a valid restaurant and menu item.";
        }
        if (!"APPROVED".equals(restaurant.getApprovalStatus()) || !restaurant.isOpen()) {
            return "This restaurant is currently unavailable for ordering.";
        }
        if (!menuItem.isAvailable()) {
            return "This menu item is currently unavailable.";
        }
        if (qty <= 0) {
            return "Quantity must be greater than zero.";
        }
        Cart cart = customer.getCart();
        if (!cart.isEmpty() && cart.getRestaurant() != restaurant) {
            return "Your cart has items from " + cart.getRestaurant().getName() + ". Please clear the cart first.";
        }
        cart.setRestaurant(restaurant);
        cart.addItem(menuItem, qty);
        return "OK";
    }

    public String changeCartQty(int menuItemId, int newQty) {
        Customer customer = getLoggedInCustomer();
        if (customer == null) {
            return "Access denied. Please log in as a customer.";
        }
        if (!customer.getCart().changeQty(menuItemId, newQty)) {
            return "Item not found in cart.";
        }
        return "OK";
    }

    public String removeFromCart(int menuItemId) {
        Customer customer = getLoggedInCustomer();
        if (customer == null) {
            return "Access denied. Please log in as a customer.";
        }
        if (!customer.getCart().removeItem(menuItemId)) {
            return "Item not found in cart.";
        }
        return "OK";
    }

    public String clearCart() {
        Customer customer = getLoggedInCustomer();
        if (customer == null) {
            return "Access denied. Please log in as a customer.";
        }
        customer.getCart().clear();
        return "OK";
    }

    // FR-11: Validate Cart before checkout
    public String validateCart(Customer customer) {
        if (customer == null) {
            return "Invalid customer.";
        }
        Cart cart = customer.getCart();
        if (cart.isEmpty() || cart.getRestaurant() == null) {
            return "Your cart is empty.";
        }
        Restaurant restaurant = cart.getRestaurant();
        if (!"APPROVED".equals(restaurant.getApprovalStatus())) {
            return "The restaurant is not approved to accept orders.";
        }
        if (!restaurant.isOpen()) {
            return "The restaurant is currently closed.";
        }
        ArrayList<CartItem> items = cart.getItems();
        for (int i = 0; i < items.size(); i++) {
            CartItem ci = items.get(i);
            MenuItem liveItem = restaurant.findMenuItem(ci.getMenuItem().getId());
            if (liveItem == null || !liveItem.isAvailable()) {
                return "Item '" + ci.getMenuItem().getName() + "' is no longer available. Please review your cart.";
            }
            if (ci.getQty() <= 0 || liveItem.getPrice() <= 0) {
                return "Invalid item quantity or price in cart.";
            }
        }
        return "OK";
    }

    // FR-13: Calculate Order Total
    public double calculateTotal(Cart cart) {
        if (cart == null || cart.isEmpty()) {
            return 0.0;
        }
        return cart.getSubtotal() + DELIVERY_FEE;
    }

    // FR-12, FR-14, FR-15: Place Order and Make Payment
    public String placeOrder(Address address, PaymentMethod paymentMethod, String instructions) {
        Customer customer = getLoggedInCustomer();
        if (customer == null) {
            return "Access denied. Please log in as a customer.";
        }
        if (address == null || customer.findAddressById(address.getId()) == null) {
            return "Please select a valid delivery address.";
        }
        if (paymentMethod == null) {
            return "Please select a payment method.";
        }

        String validMsg = validateCart(customer);
        if (!validMsg.equals("OK")) {
            return validMsg;
        }

        Cart cart = customer.getCart();
        Restaurant restaurant = cart.getRestaurant();
        double subtotal = cart.getSubtotal();
        double total = calculateTotal(cart);

        // Polymorphic payment call (CashOnDelivery or SimulatedCardPayment)
        PaymentStatus paymentResult = paymentMethod.pay(total);
        if (paymentResult == PaymentStatus.FAILED) {
            Database.addActivity("Payment FAILED for customer " + customer.getEmail() + " (" + paymentMethod.getName() + ")");
            return "Payment failed (" + paymentMethod.getName() + "). Order was not placed.";
        }

        String now = Database.now();
        String paidAt = paymentResult == PaymentStatus.PAID ? now : "";
        Payment payment = new Payment(
            Database.nextPaymentId(),
            paymentMethod.getName(),
            total,
            paymentResult,
            paidAt
        );

        // Create OrderItem snapshots so future menu edits do not alter past orders.
        ArrayList<OrderItem> orderItems = new ArrayList<OrderItem>();
        ArrayList<CartItem> cartItems = cart.getItems();
        for (int i = 0; i < cartItems.size(); i++) {
            CartItem ci = cartItems.get(i);
            MenuItem mi = ci.getMenuItem();
            orderItems.add(new OrderItem(mi.getName(), ci.getQty(), mi.getPrice()));
        }

        // Clear cart immediately before adding order to guard against double submission (NFR-04).
        cart.clear();

        Order order = new Order(
            Database.nextOrderId(),
            now,
            customer,
            restaurant,
            address,
            orderItems,
            subtotal,
            DELIVERY_FEE,
            total,
            instructions == null ? "" : instructions.trim(),
            payment
        );

        customer.getOrders().add(order);
        Database.orders.add(order);
        lastCreatedOrder = order;

        customer.addNotification("Order #" + order.getId() + " placed at " + restaurant.getName() + " (Total: " + total + " EGP).");
        notifyRestaurantStaff(restaurant, "New incoming order #" + order.getId() + " from " + customer.getFullName() + ".");
        Database.addActivity("Order #" + order.getId() + " placed by " + customer.getEmail() + " at " + restaurant.getName());
        return "OK";
    }

    // FR-16: View Order History
    public ArrayList<Order> getOrderHistory() {
        Customer customer = getLoggedInCustomer();
        if (customer == null) {
            return new ArrayList<Order>();
        }
        return customer.getOrders();
    }

    // FR-17: Track Order
    public String trackOrder(int orderId) {
        Customer customer = getLoggedInCustomer();
        if (customer == null) {
            return "Access denied. Please log in as a customer.";
        }
        Order order = Database.findOrderById(orderId);
        if (order == null || order.getCustomer() != customer) {
            return "Order not found or access denied.";
        }
        String text = "Order #" + order.getId() + " (" + order.getRestaurant().getName() + ")\n";
        text = text + "Current Status: " + order.getStatus().name() + "\n";
        text = text + "Payment: " + order.getPayment().getMethodName() + " (" + order.getPayment().getStatus().name() + ")\n";
        if (!order.getRejectReason().isEmpty()) {
            text = text + "Rejection Reason: " + order.getRejectReason() + "\n";
        }
        if (order.getDelivery() != null && order.getDelivery().getDriver() != null) {
            text = text + "Driver: " + order.getDelivery().getDriver().getFullName() + "\n";
        }
        text = text + "\nTimeline:\n";
        ArrayList<String> history = order.getStatusHistory();
        for (int i = 0; i < history.size(); i++) {
            text = text + "  - " + history.get(i) + "\n";
        }
        return text;
    }

    // FR-18: Cancel Order
    public String cancelOrder(int orderId) {
        Customer customer = getLoggedInCustomer();
        if (customer == null) {
            return "Access denied. Please log in as a customer.";
        }
        Order order = Database.findOrderById(orderId);
        if (order == null || order.getCustomer() != customer) {
            return "Order not found or access denied.";
        }
        if (!order.canBeCancelled()) {
            return "Cannot cancel order #" + orderId + " because its status is " + order.getStatus().name() + ".";
        }
        order.changeStatus(OrderStatus.CANCELLED);
        customer.addNotification("Order #" + order.getId() + " has been cancelled.");
        notifyRestaurantStaff(order.getRestaurant(), "Order #" + order.getId() + " was cancelled by the customer.");
        Database.addActivity("Order #" + order.getId() + " cancelled by " + customer.getEmail());
        return "OK";
    }

    // FR-24: Submit Restaurant Review
    public String submitReview(int orderId, int rating, String comment) {
        Customer customer = getLoggedInCustomer();
        if (customer == null) {
            return "Access denied. Please log in as a customer.";
        }
        Order order = Database.findOrderById(orderId);
        if (order == null || order.getCustomer() != customer) {
            return "Order not found or access denied.";
        }
        if (order.getStatus() != OrderStatus.DELIVERED) {
            return "You can only review an order after it has been delivered.";
        }
        if (rating < 1 || rating > 5) {
            return "Rating must be between 1 and 5.";
        }
        Restaurant restaurant = order.getRestaurant();
        ArrayList<Review> existing = restaurant.getReviews();
        for (int i = 0; i < existing.size(); i++) {
            if (existing.get(i).getOrder() == order) {
                return "You have already submitted a review for this order.";
            }
        }
        Review review = new Review(
            Database.nextReviewId(),
            customer,
            restaurant,
            order,
            rating,
            comment == null ? "" : comment.trim(),
            Database.now()
        );
        restaurant.getReviews().add(review);
        Database.addActivity("Review (" + rating + "/5) submitted for " + restaurant.getName() + " on Order #" + orderId);
        return "OK";
    }

    // FR-26: Report a Problem
    public String reportProblem(Order order, Restaurant restaurant, String reason, String description) {
        Customer customer = getLoggedInCustomer();
        if (customer == null) {
            return "Access denied. Please log in as a customer.";
        }
        if (order != null && order.getCustomer() != customer) {
            return "You can only report your own orders.";
        }
        if (reason == null || reason.trim().isEmpty()) {
            return "Please provide a reason for the report.";
        }
        Restaurant targetRestaurant = restaurant;
        if (targetRestaurant == null && order != null) {
            targetRestaurant = order.getRestaurant();
        }
        Report report = new Report(
            Database.nextReportId(),
            customer,
            order,
            targetRestaurant,
            reason.trim(),
            description == null ? "" : description.trim(),
            Database.now()
        );
        Database.reports.add(report);
        Database.addActivity("Problem report #" + report.getId() + " filed by " + customer.getEmail());
        return "OK";
    }

    private void notifyRestaurantStaff(Restaurant restaurant, String message) {
        ArrayList<RestaurantStaff> staffList = Database.findStaffForRestaurant(restaurant);
        for (int i = 0; i < staffList.size(); i++) {
            staffList.get(i).addNotification(message);
        }
    }
}
