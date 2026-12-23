package model;

public class DeliveryDriver extends User {
    public DeliveryDriver(int id, String fullName, String email, String password, String phone) {
        super(id, fullName, email, password, phone);
    }

    public String getRoleName() {
        return "Delivery Driver";
    }
}
