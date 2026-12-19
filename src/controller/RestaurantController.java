package controller;

import java.util.ArrayList;
import model.Database;
import model.Delivery;
import model.DeliveryDriver;
import model.MenuItem;
import model.Order;
import model.OrderStatus;
import model.Restaurant;
import model.RestaurantStaff;
import model.User;

public class RestaurantController {
    private AuthController authController;

    public RestaurantController(AuthController authController) {
        this.authController = authController;
    }

    private RestaurantStaff getLoggedInStaff() {
        User user = authController.getCurrentUser();
        if (user instanceof RestaurantStaff && user.isActive()) {
            return (RestaurantStaff) user;
        }
        return null;
    }

    public Restaurant getMyRestaurant() {
        RestaurantStaff staff = getLoggedInStaff();
        if (staff == null) {
            return null;
        }
        return staff.getRestaurant();
    }

    // Update Restaurant Profile
    public String updateRestaurantInfo(String name, String description, String cuisineType, String address, String phone, boolean open) {
        RestaurantStaff staff = getLoggedInStaff();
        if (staff == null) {
            return "Access denied. Please log in as restaurant staff.";
        }
        if (name == null || name.trim().isEmpty()) {
            return "Restaurant name is required.";
        }
        if (cuisineType == null || cuisineType.trim().isEmpty()) {
            return "Cuisine type is required.";
        }
        if (address == null || address.trim().isEmpty()) {
            return "Restaurant address is required.";
        }
        Restaurant r = staff.getRestaurant();
        r.setName(name.trim());
        r.setDescription(description == null ? "" : description.trim());
        r.setCuisineType(cuisineType.trim());
        r.setAddress(address.trim());
        r.setPhone(phone == null ? "" : phone.trim());
        r.setOpen(open);
        Database.addActivity("Restaurant info updated: " + r.getName());
        return "OK";
    }

    // FR-09: Manage Menu
    public String addMenuItem(String name, String description, String category, double price, boolean available) {
        RestaurantStaff staff = getLoggedInStaff();
        if (staff == null) {
            return "Access denied. Please log in as restaurant staff.";
        }
        String check = validateMenuItem(name, category, price);
        if (!check.equals("OK")) {
            return check;
        }
        MenuItem item = new MenuItem(
            Database.nextMenuItemId(),
            name.trim(),
            description == null ? "" : description.trim(),
            category.trim(),
            price,
            available
        );
        staff.getRestaurant().getMenuItems().add(item);
        Database.addActivity("Menu item added to " + staff.getRestaurant().getName() + ": " + item.getName());
        return "OK";
    }

    public String editMenuItem(int itemId, String name, String description, String category, double price, boolean available) {
        RestaurantStaff staff = getLoggedInStaff();
        if (staff == null) {
            return "Access denied. Please log in as restaurant staff.";
        }
        MenuItem item = staff.getRestaurant().findMenuItem(itemId);
        if (item == null) {
            return "Menu item not found.";
        }
        String check = validateMenuItem(name, category, price);
        if (!check.equals("OK")) {
            return check;
        }
        item.setName(name.trim());
        item.setDescription(description == null ? "" : description.trim());
        item.setCategory(category.trim());
        item.setPrice(price);
        item.setAvailable(available);
        Database.addActivity("Menu item edited in " + staff.getRestaurant().getName() + ": " + item.getName());
        return "OK";
    }

    public String removeMenuItem(int itemId) {
        RestaurantStaff staff = getLoggedInStaff();
        if (staff == null) {
            return "Access denied. Please log in as restaurant staff.";
        }
        Restaurant r = staff.getRestaurant();
        MenuItem item = r.findMenuItem(itemId);
        if (item == null) {
            return "Menu item not found.";
        }
        r.getMenuItems().remove(item);
        Database.addActivity("Menu item removed from " + r.getName() + ": " + item.getName());
        return "OK";
    }

    private String validateMenuItem(String name, String category, double price) {
        if (name == null || name.trim().isEmpty()) {
            return "Item name cannot be empty.";
        }
        if (category == null || category.trim().isEmpty()) {
            return "Item category cannot be empty.";
        }
        if (price <= 0) {
            return "Item price must be greater than zero.";
        }
        return "OK";
    }

    // FR-19: Receive and Review Orders (only this staff's restaurant)
    public ArrayList<Order> getIncomingOrders() {
        ArrayList<Order> result = new ArrayList<Order>();
        RestaurantStaff staff = getLoggedInStaff();
        if (staff == null) {
            return result;
        }
        Restaurant myRestaurant = staff.getRestaurant();
        for (int i = 0; i < Database.orders.size(); i++) {
            Order o = Database.orders.get(i);
            if (o.getRestaurant() == myRestaurant) {
                result.add(o);
            }
        }
        return result;
    }

    // FR-20: Accept Order
    public String acceptOrder(int orderId) {
        RestaurantStaff staff = getLoggedInStaff();
        if (staff == null) {
            return "Access denied. Please log in as restaurant staff.";
        }
        Order order = Database.findOrderById(orderId);
        if (order == null || order.getRestaurant() != staff.getRestaurant()) {
            return "Order not found for your restaurant.";
        }
        if (!order.changeStatus(OrderStatus.ACCEPTED)) {
            return "Cannot accept order #" + orderId + " from status " + order.getStatus().name() + ".";
        }
        order.getCustomer().addNotification("Order #" + order.getId() + " was accepted by " + order.getRestaurant().getName() + ".");
        Database.addActivity("Order #" + order.getId() + " accepted by " + staff.getEmail());
        return "OK";
    }

    // FR-20: Reject Order with reason
    public String rejectOrder(int orderId, String reason) {
        RestaurantStaff staff = getLoggedInStaff();
        if (staff == null) {
            return "Access denied. Please log in as restaurant staff.";
        }
        if (reason == null || reason.trim().isEmpty()) {
            return "A rejection reason is required.";
        }
        Order order = Database.findOrderById(orderId);
        if (order == null || order.getRestaurant() != staff.getRestaurant()) {
            return "Order not found for your restaurant.";
        }
        if (!order.changeStatus(OrderStatus.REJECTED)) {
            return "Cannot reject order #" + orderId + " from status " + order.getStatus().name() + ".";
        }
        order.setRejectReason(reason.trim());
        order.getCustomer().addNotification("Order #" + order.getId() + " was rejected. Reason: " + reason.trim());
        Database.addActivity("Order #" + order.getId() + " rejected by " + staff.getEmail() + ": " + reason.trim());
        return "OK";
    }

    // FR-21: Update Preparation Status (PREPARING -> READY_FOR_PICKUP + auto assign driver)
    public String updatePreparation(int orderId, OrderStatus nextStatus) {
        RestaurantStaff staff = getLoggedInStaff();
        if (staff == null) {
            return "Access denied. Please log in as restaurant staff.";
        }
        if (nextStatus != OrderStatus.PREPARING && nextStatus != OrderStatus.READY_FOR_PICKUP) {
            return "Invalid preparation status.";
        }
        Order order = Database.findOrderById(orderId);
        if (order == null || order.getRestaurant() != staff.getRestaurant()) {
            return "Order not found for your restaurant.";
        }

        // Before marking READY_FOR_PICKUP, ensure an active delivery driver exists.
        DeliveryDriver assignedDriver = null;
        if (nextStatus == OrderStatus.READY_FOR_PICKUP) {
            assignedDriver = Database.findFirstActiveDriver();
            if (assignedDriver == null) {
                return "No active delivery driver is available right now.";
            }
        }

        if (!order.changeStatus(nextStatus)) {
            return "Invalid status transition from " + order.getStatus().name() + " to " + nextStatus.name() + ".";
        }

        if (nextStatus == OrderStatus.PREPARING) {
            order.getCustomer().addNotification("Order #" + order.getId() + " is now being prepared.");
            Database.addActivity("Order #" + order.getId() + " marked PREPARING.");
        } else {
            Delivery delivery = new Delivery(Database.nextDeliveryId(), order, assignedDriver, Database.now());
            order.setDelivery(delivery);
            Database.deliveries.add(delivery);
            assignedDriver.addNotification("New delivery #" + delivery.getId() + " assigned for Order #" + order.getId() + " (" + order.getRestaurant().getName() + ").");
            order.getCustomer().addNotification("Order #" + order.getId() + " is ready for pickup. Driver " + assignedDriver.getFullName() + " has been assigned.");
            Database.addActivity("Order #" + order.getId() + " marked READY_FOR_PICKUP; Delivery #" + delivery.getId() + " assigned to " + assignedDriver.getEmail());
        }
        return "OK";
    }
}
