package model;

import java.util.ArrayList;

public class Customer extends User {
    private ArrayList<Address> addresses;
    private Cart cart;
    private ArrayList<Order> orders;

    public Customer(int id, String fullName, String email, String password, String phone) {
        super(id, fullName, email, password, phone);
        this.addresses = new ArrayList<Address>();
        this.cart = new Cart();
        this.orders = new ArrayList<Order>();
    }

    public String getRoleName() {
        return "Customer";
    }

    public void addAddress(Address address) {
        if (addresses.isEmpty()) {
            address.setDefault(true);
        } else if (address.isDefault()) {
            for (int i = 0; i < addresses.size(); i++) {
                addresses.get(i).setDefault(false);
            }
        }
        addresses.add(address);
    }

    public boolean removeAddress(int addressId) {
        for (int i = 0; i < addresses.size(); i++) {
            if (addresses.get(i).getId() == addressId) {
                boolean wasDefault = addresses.get(i).isDefault();
                addresses.remove(i);
                if (wasDefault && !addresses.isEmpty()) {
                    addresses.get(0).setDefault(true);
                }
                return true;
            }
        }
        return false;
    }

    public Address getDefaultAddress() {
        for (int i = 0; i < addresses.size(); i++) {
            if (addresses.get(i).isDefault()) {
                return addresses.get(i);
            }
        }
        if (!addresses.isEmpty()) {
            return addresses.get(0);
        }
        return null;
    }

    public Address findAddressById(int addressId) {
        for (int i = 0; i < addresses.size(); i++) {
            if (addresses.get(i).getId() == addressId) {
                return addresses.get(i);
            }
        }
        return null;
    }

    public ArrayList<Address> getAddresses() {
        return addresses;
    }

    public Cart getCart() {
        return cart;
    }

    public ArrayList<Order> getOrders() {
        return orders;
    }
}
