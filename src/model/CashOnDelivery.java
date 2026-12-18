package model;

public class CashOnDelivery implements PaymentMethod {
    public PaymentStatus pay(double amount) {
        // Paid later when the delivery driver marks the order as delivered.
        return PaymentStatus.PENDING;
    }

    public String getName() {
        return "Cash on Delivery";
    }
}
