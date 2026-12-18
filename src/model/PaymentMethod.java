package model;

public interface PaymentMethod {
    PaymentStatus pay(double amount);
    String getName();
}
