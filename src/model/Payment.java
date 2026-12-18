package model;

public class Payment {
    private int id;
    private String methodName;
    private double amount;
    private PaymentStatus status;
    private String paidAt;

    public Payment(int id, String methodName, double amount, PaymentStatus status, String paidAt) {
        this.id = id;
        this.methodName = methodName;
        this.amount = amount;
        this.status = status;
        this.paidAt = paidAt;
    }

    public int getId() {
        return id;
    }

    public String getMethodName() {
        return methodName;
    }

    public double getAmount() {
        return amount;
    }

    public PaymentStatus getStatus() {
        return status;
    }

    public void setStatus(PaymentStatus status) {
        this.status = status;
    }

    public String getPaidAt() {
        return paidAt;
    }

    public void setPaidAt(String paidAt) {
        this.paidAt = paidAt;
    }
}
