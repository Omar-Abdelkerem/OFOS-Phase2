package model;

// Stores a snapshot of the menu item name and price at the time the order is placed.
public class OrderItem {
    private String itemNameSnapshot;
    private int qty;
    private double unitPrice;

    public OrderItem(String itemNameSnapshot, int qty, double unitPrice) {
        this.itemNameSnapshot = itemNameSnapshot;
        this.qty = qty;
        this.unitPrice = unitPrice;
    }

    public String getItemNameSnapshot() {
        return itemNameSnapshot;
    }

    public int getQty() {
        return qty;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public double getLineTotal() {
        return unitPrice * qty;
    }
}
