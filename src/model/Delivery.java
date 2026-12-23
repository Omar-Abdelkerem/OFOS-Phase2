package model;

public class Delivery {
    private int id;
    private Order order;
    private DeliveryDriver driver;
    private DeliveryStatus status;
    private String assignedAt;
    private String pickedUpAt;
    private String deliveredAt;

    public Delivery(int id, Order order, DeliveryDriver driver, String assignedAt) {
        this.id = id;
        this.order = order;
        this.driver = driver;
        this.status = DeliveryStatus.ASSIGNED;
        this.assignedAt = assignedAt;
        this.pickedUpAt = "";
        this.deliveredAt = "";
    }

    public int getId() {
        return id;
    }

    public Order getOrder() {
        return order;
    }

    public DeliveryDriver getDriver() {
        return driver;
    }

    public void setDriver(DeliveryDriver driver) {
        this.driver = driver;
    }

    public DeliveryStatus getStatus() {
        return status;
    }

    public void setStatus(DeliveryStatus status) {
        this.status = status;
    }

    public String getAssignedAt() {
        return assignedAt;
    }

    public String getPickedUpAt() {
        return pickedUpAt;
    }

    public void setPickedUpAt(String pickedUpAt) {
        this.pickedUpAt = pickedUpAt;
    }

    public String getDeliveredAt() {
        return deliveredAt;
    }

    public void setDeliveredAt(String deliveredAt) {
        this.deliveredAt = deliveredAt;
    }
}
