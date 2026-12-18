package model;

import java.util.ArrayList;

public class Cart {
    private Restaurant restaurant;
    private ArrayList<CartItem> items;

    public Cart() {
        this.restaurant = null;
        this.items = new ArrayList<CartItem>();
    }

    public Restaurant getRestaurant() {
        return restaurant;
    }

    public void setRestaurant(Restaurant restaurant) {
        this.restaurant = restaurant;
    }

    public ArrayList<CartItem> getItems() {
        return items;
    }

    public void addItem(MenuItem menuItem, int qty) {
        CartItem existingItem = findCartItem(menuItem.getId());
        if (existingItem != null) {
            existingItem.setQty(existingItem.getQty() + qty);
        } else {
            items.add(new CartItem(menuItem, qty));
        }
    }

    public boolean changeQty(int menuItemId, int newQty) {
        CartItem existingItem = findCartItem(menuItemId);
        if (existingItem == null) {
            return false;
        }
        if (newQty <= 0) {
            items.remove(existingItem);
            if (items.isEmpty()) {
                restaurant = null;
            }
        } else {
            existingItem.setQty(newQty);
        }
        return true;
    }

    public boolean removeItem(int menuItemId) {
        CartItem existingItem = findCartItem(menuItemId);
        if (existingItem == null) {
            return false;
        }
        items.remove(existingItem);
        if (items.isEmpty()) {
            restaurant = null;
        }
        return true;
    }

    public double getSubtotal() {
        double subtotal = 0.0;
        for (int i = 0; i < items.size(); i++) {
            subtotal = subtotal + items.get(i).getLineTotal();
        }
        return subtotal;
    }

    public void clear() {
        items.clear();
        restaurant = null;
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    private CartItem findCartItem(int menuItemId) {
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).getMenuItem().getId() == menuItemId) {
                return items.get(i);
            }
        }
        return null;
    }
}
