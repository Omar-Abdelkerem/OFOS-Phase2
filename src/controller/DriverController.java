package controller;

import java.util.ArrayList;
import model.Database;
import model.Delivery;
import model.DeliveryDriver;
import model.DeliveryStatus;
import model.Order;
import model.OrderStatus;
import model.Payment;
import model.PaymentStatus;
import model.User;

public class DriverController {
    private AuthController authController;

    public DriverController(AuthController authController) {
        this.authController = authController;
    }

    private DeliveryDriver getLoggedInDriver() {
        User user = authController.getCurrentUser();
        if (user instanceof DeliveryDriver && user.isActive()) {
            return (DeliveryDriver) user;
        }
        return null;
    }

    // FR-22: View Assigned Deliveries (only this driver's)
    public ArrayList<Delivery> getAssignedDeliveries() {
        ArrayList<Delivery> result = new ArrayList<Delivery>();
        DeliveryDriver driver = getLoggedInDriver();
        if (driver == null) {
            return result;
        }
        for (int i = 0; i < Database.deliveries.size(); i++) {
            Delivery d = Database.deliveries.get(i);
            if (d.getDriver() == driver) {
                result.add(d);
            }
        }
        return result;
    }

    // FR-23: Mark Delivery Picked Up
    public String markPickedUp(int deliveryId) {
        DeliveryDriver driver = getLoggedInDriver();
        if (driver == null) {
            return "Access denied. Please log in as a delivery driver.";
        }
        Delivery delivery = Database.findDeliveryById(deliveryId);
        if (delivery == null || delivery.getDriver() != driver) {
            return "Delivery not found or not assigned to you.";
        }
        if (delivery.getStatus() != DeliveryStatus.ASSIGNED) {
            return "Cannot mark picked up from status " + delivery.getStatus().name() + ".";
        }
        Order order = delivery.getOrder();
        if (!order.changeStatus(OrderStatus.PICKED_UP)) {
            return "Order #" + order.getId() + " cannot move to PICKED_UP from " + order.getStatus().name() + ".";
        }
        delivery.setStatus(DeliveryStatus.PICKED_UP);
        delivery.setPickedUpAt(Database.now());
        order.getCustomer().addNotification("Order #" + order.getId() + " has been picked up by " + driver.getFullName() + ".");
        Database.addActivity("Delivery #" + delivery.getId() + " (Order #" + order.getId() + ") picked up by " + driver.getEmail());
        return "OK";
    }

    // FR-23: Mark Delivery Delivered (and mark Cash on Delivery payment as PAID)
    public String markDelivered(int deliveryId) {
        DeliveryDriver driver = getLoggedInDriver();
        if (driver == null) {
            return "Access denied. Please log in as a delivery driver.";
        }
        Delivery delivery = Database.findDeliveryById(deliveryId);
        if (delivery == null || delivery.getDriver() != driver) {
            return "Delivery not found or not assigned to you.";
        }
        if (delivery.getStatus() != DeliveryStatus.PICKED_UP) {
            return "Cannot mark delivered before picking up the order.";
        }
        Order order = delivery.getOrder();
        if (!order.changeStatus(OrderStatus.DELIVERED)) {
            return "Order #" + order.getId() + " cannot move to DELIVERED from " + order.getStatus().name() + ".";
        }
        String now = Database.now();
        delivery.setStatus(DeliveryStatus.DELIVERED);
        delivery.setDeliveredAt(now);

        Payment payment = order.getPayment();
        if (payment != null && payment.getStatus() == PaymentStatus.PENDING) {
            payment.setStatus(PaymentStatus.PAID);
            payment.setPaidAt(now);
        }

        order.getCustomer().addNotification("Order #" + order.getId() + " has been delivered. Enjoy your meal!");
        Database.addActivity("Delivery #" + delivery.getId() + " (Order #" + order.getId() + ") delivered by " + driver.getEmail());
        return "OK";
    }
}
