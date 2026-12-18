package model;

public class SimulatedCardPayment implements PaymentMethod {
    private boolean simulateFailure;

    public SimulatedCardPayment(boolean simulateFailure) {
        this.simulateFailure = simulateFailure;
    }

    public boolean isSimulateFailure() {
        return simulateFailure;
    }

    public void setSimulateFailure(boolean simulateFailure) {
        this.simulateFailure = simulateFailure;
    }

    public PaymentStatus pay(double amount) {
        if (simulateFailure) {
            return PaymentStatus.FAILED;
        }
        return PaymentStatus.PAID;
    }

    public String getName() {
        return "Simulated Card";
    }
}
