package model;

public class Administrator extends User {
    public Administrator(int id, String fullName, String email, String password, String phone) {
        super(id, fullName, email, password, phone);
    }

    public String getRoleName() {
        return "Administrator";
    }
}
