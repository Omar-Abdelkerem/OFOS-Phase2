package model;

import java.util.ArrayList;

public class Order {
    private int id;
    private String orderDate;
    private Customer customer;
    private Restaurant restaurant;
    private Address deliveryAddress;
    private ArrayList<OrderItem> items;
    private OrderStatus status;
    private double subtotal;
    private double deliveryFee;
    private double total;
    private String specialInstructions;
    private String rejectReason;
    private Payment payment;
    private Delivery delivery;
    private ArrayList<String> statusHistory;

    public Order(int id, String orderDate, Customer customer, Restaurant restaurant, Address deliveryAddress,
                 ArrayList<OrderItem> items, double subtotal, double deliveryFee, double total,
                 String specialInstructions, Payment payment) {
        this.id = id;
        this.orderDate = orderDate;
        this.customer = customer;
        this.restaurant = restaurant;
        this.deliveryAddress = deliveryAddress;
        this.items = items;
        this.status = OrderStatus.PENDING;
        this.subtotal = subtotal;
        this.deliveryFee = deliveryFee;
        this.total = total;
        this.specialInstructions = specialInstructions;
        this.rejectReason = "";
        this.payment = payment;
        this.delivery = null;
        this.statusHistory = new ArrayList<String>();
        this.statusHistory.add(orderDate + " - PENDING");
    }

    // Enforces the allowed transitions from the Order state diagram.
    public boolean changeStatus(OrderStatus newStatus) {
        if (!isTransitionAllowed(status, newStatus)) {
            return false;
        }
        status = newStatus;
        statusHistory.add(Database.now() + " - " + newStatus.name());
        return true;
    }

    private boolean isTransitionAllowed(OrderStatus current, OrderStatus next) {
        if (current == OrderStatus.PENDING) {
            return next == OrderStatus.ACCEPTED
                || next == OrderStatus.REJECTED
                || next == OrderStatus.CANCELLED;
        }
        if (current == OrderStatus.ACCEPTED) {
            return next == OrderStatus.PREPARING || next == OrderStatus.CANCELLED;
        }
        if (current == OrderStatus.PREPARING) {
            return next == OrderStatus.READY_FOR_PICKUP;
        }
        if (current == OrderStatus.READY_FOR_PICKUP) {
            return next == OrderStatus.PICKED_UP;
        }
        if (current == OrderStatus.PICKED_UP) {
            return next == OrderStatus.DELIVERED;
        }
        return false;
    }

    public boolean canBeCancelled() {
        return status == OrderStatus.PENDING || status == OrderStatus.ACCEPTED;
    }

    public boolean isActive() {
        return status != OrderStatus.DELIVERED
            && status != OrderStatus.CANCELLED
            && status != OrderStatus.REJECTED;
    }

    public int getId() {
        return id;
    }

    public String getOrderDate() {
        return orderDate;
    }

    public Customer getCustomer() {
        return customer;
    }

    public Restaurant getRestaurant() {
        return restaurant;
    }

    public Address getDeliveryAddress() {
        return deliveryAddress;
    }

    public ArrayList<OrderItem> getItems() {
        return items;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public double getSubtotal() {
        return subtotal;
    }

    public double getDeliveryFee() {
        return deliveryFee;
    }

    public double getTotal() {
        return total;
    }

    public String getSpecialInstructions() {
        return specialInstructions;
    }

    public String getRejectReason() {
        return rejectReason;
    }

    public void setRejectReason(String rejectReason) {
        this.rejectReason = rejectReason;
    }

    public Payment getPayment() {
        return payment;
    }

    public void setPayment(Payment payment) {
        this.payment = payment;
    }

    public Delivery getDelivery() {
        return delivery;
    }

    public void setDelivery(Delivery delivery) {
        this.delivery = delivery;
    }

    public ArrayList<String> getStatusHistory() {
        return statusHistory;
    }
}
