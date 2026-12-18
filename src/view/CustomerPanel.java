package view;

import controller.AuthController;
import controller.CustomerController;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;
import model.Address;
import model.Cart;
import model.CartItem;
import model.CashOnDelivery;
import model.Customer;
import model.MenuItem;
import model.Order;
import model.OrderItem;
import model.PaymentMethod;
import model.Restaurant;
import model.SimulatedCardPayment;

public class CustomerPanel {
    private AuthController authController;
    private CustomerController customerController;
    private NotificationPanel notificationPanel;

    // Restaurants tab components
    private JTextField searchField;
    private JComboBox<String> cuisineBox;
    private JCheckBox onlyOpenCheck;
    private JComboBox<String> minRatingBox;
    private DefaultTableModel restaurantModel;
    private JTable restaurantTable;
    private DefaultTableModel menuModel;
    private JTable menuTable;
    private JLabel restaurantInfoLabel;
    private ArrayList<Restaurant> currentRestaurants;

    // Cart tab components
    private DefaultTableModel cartModel;
    private JTable cartTable;
    private JLabel cartRestaurantLabel;
    private JLabel totalsLabel;
    private JComboBox<Address> addressCombo;
    private JComboBox<String> paymentCombo;
    private JCheckBox simulateFailureCheck;
    private JTextField instructionsField;

    // Orders tab components
    private DefaultTableModel ordersModel;
    private JTable ordersTable;

    // Profile & Addresses tab components
    private JTextField profileNameField;
    private JTextField profilePhoneField;
    private DefaultTableModel addressModel;
    private JTable addressTable;

    public CustomerPanel(AuthController authController, CustomerController customerController, NotificationPanel notificationPanel) {
        this.authController = authController;
        this.customerController = customerController;
        this.notificationPanel = notificationPanel;
        this.currentRestaurants = new ArrayList<Restaurant>();
    }

    public void addTabsTo(JTabbedPane tabs) {
        tabs.addTab("Restaurants", buildRestaurantsTab());
        tabs.addTab("Cart", buildCartTab());
        tabs.addTab("My Orders", buildOrdersTab());
        tabs.addTab("Profile & Addresses", buildProfileTab());
        refreshAll();
    }

    private Customer getCustomer() {
        return (Customer) authController.getCurrentUser();
    }

    private JPanel buildRestaurantsTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));

        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchField = new JTextField(12);
        cuisineBox = new JComboBox<String>(new String[]{"All", "Italian", "American", "Japanese"});
        onlyOpenCheck = new JCheckBox("Open Only");
        minRatingBox = new JComboBox<String>(new String[]{"Any Rating", "3+ Stars", "4+ Stars"});
        JButton searchBtn = new JButton("Search");
        searchBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                refreshRestaurants();
            }
        });
        searchBar.add(new JLabel("Search:"));
        searchBar.add(searchField);
        searchBar.add(new JLabel("Cuisine:"));
        searchBar.add(cuisineBox);
        searchBar.add(onlyOpenCheck);
        searchBar.add(minRatingBox);
        searchBar.add(searchBtn);
        panel.add(searchBar, BorderLayout.NORTH);

        JPanel center = new JPanel(new GridLayout(2, 1, 8, 8));
        String[] rCols = {"ID", "Name", "Cuisine", "Status", "Delivery Fee", "Rating"};
        restaurantModel = new DefaultTableModel(rCols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        restaurantTable = new JTable(restaurantModel);
        restaurantTable.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting()) {
                    refreshSelectedMenu();
                }
            }
        });
        center.add(new JScrollPane(restaurantTable));

        JPanel menuPanel = new JPanel(new BorderLayout(4, 4));
        restaurantInfoLabel = new JLabel("Select a restaurant to view its menu.");
        menuPanel.add(restaurantInfoLabel, BorderLayout.NORTH);

        String[] mCols = {"ID", "Item", "Category", "Description", "Price (EGP)", "Availability"};
        menuModel = new DefaultTableModel(mCols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        menuTable = new JTable(menuModel);
        menuPanel.add(new JScrollPane(menuTable), BorderLayout.CENTER);

        JPanel menuButtons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addToCartBtn = new JButton("Add Selected Item to Cart");
        JButton reportRestaurantBtn = new JButton("Report Restaurant");
        addToCartBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                handleAddToCart();
            }
        });
        reportRestaurantBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                handleReportRestaurant();
            }
        });
        menuButtons.add(addToCartBtn);
        menuButtons.add(reportRestaurantBtn);
        menuPanel.add(menuButtons, BorderLayout.SOUTH);

        center.add(menuPanel);
        panel.add(center, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildCartTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        cartRestaurantLabel = new JLabel("  Cart is empty.");
        panel.add(cartRestaurantLabel, BorderLayout.NORTH);

        String[] cols = {"Item ID", "Item", "Unit Price", "Qty", "Line Total"};
        cartModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        cartTable = new JTable(cartModel);
        panel.add(new JScrollPane(cartTable), BorderLayout.CENTER);

        JPanel south = new JPanel(new BorderLayout(8, 8));
        south.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));

        JPanel cartActions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton changeQtyBtn = new JButton("Change Qty");
        JButton removeBtn = new JButton("Remove Item");
        JButton clearBtn = new JButton("Clear Cart");
        totalsLabel = new JLabel("Subtotal: 0.0 EGP | Delivery: 0.0 EGP | Total: 0.0 EGP");

        changeQtyBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { handleChangeQty(); }
        });
        removeBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { handleRemoveCartItem(); }
        });
        clearBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                customerController.clearCart();
                refreshCart();
            }
        });
        cartActions.add(changeQtyBtn);
        cartActions.add(removeBtn);
        cartActions.add(clearBtn);
        cartActions.add(totalsLabel);
        south.add(cartActions, BorderLayout.NORTH);

        JPanel checkoutForm = new JPanel(new GridLayout(4, 2, 6, 6));
        addressCombo = new JComboBox<Address>();
        paymentCombo = new JComboBox<String>(new String[]{"Cash on Delivery", "Simulated Card"});
        simulateFailureCheck = new JCheckBox("Simulate Card Failure (for testing)");
        instructionsField = new JTextField();

        checkoutForm.add(new JLabel("Delivery Address:"));
        checkoutForm.add(addressCombo);
        checkoutForm.add(new JLabel("Payment Method:"));
        checkoutForm.add(paymentCombo);
        checkoutForm.add(new JLabel("Special Instructions:"));
        checkoutForm.add(instructionsField);
        checkoutForm.add(simulateFailureCheck);

        JButton placeOrderBtn = new JButton("Place Order");
        placeOrderBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { handlePlaceOrder(); }
        });
        checkoutForm.add(placeOrderBtn);

        south.add(checkoutForm, BorderLayout.CENTER);
        panel.add(south, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildOrdersTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        String[] cols = {"Order ID", "Date", "Restaurant", "Total (EGP)", "Status", "Payment"};
        ordersModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        ordersTable = new JTable(ordersModel);
        panel.add(new JScrollPane(ordersTable), BorderLayout.CENTER);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton trackBtn = new JButton("Track / Details");
        JButton cancelBtn = new JButton("Cancel Order");
        JButton reviewBtn = new JButton("Submit Review");
        JButton reportBtn = new JButton("Report a Problem");
        JButton refreshBtn = new JButton("Refresh");

        trackBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { handleTrackOrder(); }
        });
        cancelBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { handleCancelOrder(); }
        });
        reviewBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { handleSubmitReview(); }
        });
        reportBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { handleReportOrder(); }
        });
        refreshBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { refreshOrders(); }
        });

        btns.add(trackBtn);
        btns.add(cancelBtn);
        btns.add(reviewBtn);
        btns.add(reportBtn);
        btns.add(refreshBtn);
        panel.add(btns, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildProfileTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel profileForm = new JPanel(new FlowLayout(FlowLayout.LEFT));
        profileNameField = new JTextField(16);
        profilePhoneField = new JTextField(12);
        JButton saveProfileBtn = new JButton("Save Profile");
        saveProfileBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { handleSaveProfile(); }
        });
        profileForm.add(new JLabel("Full Name:"));
        profileForm.add(profileNameField);
        profileForm.add(new JLabel("Phone:"));
        profileForm.add(profilePhoneField);
        profileForm.add(saveProfileBtn);
        panel.add(profileForm, BorderLayout.NORTH);

        String[] cols = {"ID", "Label", "Street", "Area", "City", "Instructions", "Default"};
        addressModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        addressTable = new JTable(addressModel);
        panel.add(new JScrollPane(addressTable), BorderLayout.CENTER);

        JPanel addrBtns = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addAddrBtn = new JButton("Add Address");
        JButton editAddrBtn = new JButton("Edit Selected");
        JButton delAddrBtn = new JButton("Delete Selected");
        JButton defAddrBtn = new JButton("Set as Default");

        addAddrBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { handleAddOrEditAddress(null); }
        });
        editAddrBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { handleEditSelectedAddress(); }
        });
        delAddrBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { handleDeleteAddress(); }
        });
        defAddrBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { handleSetDefaultAddress(); }
        });

        addrBtns.add(addAddrBtn);
        addrBtns.add(editAddrBtn);
        addrBtns.add(delAddrBtn);
        addrBtns.add(defAddrBtn);
        panel.add(addrBtns, BorderLayout.SOUTH);
        return panel;
    }

    public void refreshAll() {
        refreshRestaurants();
        refreshProfileAndAddresses();
        refreshCart();
        refreshOrders();
        notificationPanel.refresh();
    }

    private void refreshRestaurants() {
        String text = searchField.getText();
        String cuisine = (String) cuisineBox.getSelectedItem();
        boolean onlyOpen = onlyOpenCheck.isSelected();
        double minRating = 0.0;
        if (minRatingBox.getSelectedIndex() == 1) {
            minRating = 3.0;
        } else if (minRatingBox.getSelectedIndex() == 2) {
            minRating = 4.0;
        }
        currentRestaurants = customerController.searchRestaurants(text, cuisine, onlyOpen, minRating);

        restaurantModel.setRowCount(0);
        menuModel.setRowCount(0);
        if (currentRestaurants.isEmpty()) {
            restaurantInfoLabel.setText("No matching restaurants found.");
            return;
        }
        for (int i = 0; i < currentRestaurants.size(); i++) {
            Restaurant r = currentRestaurants.get(i);
            String rating = r.getReviews().isEmpty() ? "No ratings" : String.format("%.1f / 5", r.getAverageRating());
            restaurantModel.addRow(new Object[]{
                r.getId(), r.getName(), r.getCuisineType(),
                r.isOpen() ? "Open" : "Closed",
                CustomerController.DELIVERY_FEE + " EGP",
                rating
            });
        }
        restaurantTable.setRowSelectionInterval(0, 0);
        refreshSelectedMenu();
    }

    private void refreshSelectedMenu() {
        menuModel.setRowCount(0);
        int row = restaurantTable.getSelectedRow();
        if (row < 0 || row >= currentRestaurants.size()) {
            return;
        }
        Restaurant r = currentRestaurants.get(row);
        restaurantInfoLabel.setText(r.getName() + " - " + r.getDescription() + " | Address: " + r.getAddress());
        ArrayList<MenuItem> items = r.getMenuItems();
        for (int i = 0; i < items.size(); i++) {
            MenuItem item = items.get(i);
            menuModel.addRow(new Object[]{
                item.getId(), item.getName(), item.getCategory(), item.getDescription(),
                item.getPrice(), item.isAvailable() ? "Available" : "Unavailable"
            });
        }
    }

    private void refreshCart() {
        cartModel.setRowCount(0);
        Cart cart = getCustomer().getCart();
        if (cart.isEmpty()) {
            cartRestaurantLabel.setText("  Cart is empty.");
            totalsLabel.setText("Subtotal: 0.0 EGP | Delivery: 0.0 EGP | Total: 0.0 EGP");
            return;
        }
        cartRestaurantLabel.setText("  Cart for: " + cart.getRestaurant().getName());
        ArrayList<CartItem> items = cart.getItems();
        for (int i = 0; i < items.size(); i++) {
            CartItem ci = items.get(i);
            cartModel.addRow(new Object[]{
                ci.getMenuItem().getId(),
                ci.getMenuItem().getName(),
                ci.getMenuItem().getPrice(),
                ci.getQty(),
                ci.getLineTotal()
            });
        }
        double sub = cart.getSubtotal();
        double total = customerController.calculateTotal(cart);
        totalsLabel.setText("Subtotal: " + sub + " EGP | Delivery: " + CustomerController.DELIVERY_FEE + " EGP | Total: " + total + " EGP");
    }

    private void refreshOrders() {
        ordersModel.setRowCount(0);
        ArrayList<Order> orders = customerController.getOrderHistory();
        for (int i = 0; i < orders.size(); i++) {
            Order o = orders.get(i);
            ordersModel.addRow(new Object[]{
                o.getId(),
                o.getOrderDate(),
                o.getRestaurant().getName(),
                o.getTotal(),
                o.getStatus().name(),
                o.getPayment().getMethodName() + " (" + o.getPayment().getStatus().name() + ")"
            });
        }
    }

    private void refreshProfileAndAddresses() {
        Customer c = getCustomer();
        profileNameField.setText(c.getFullName());
        profilePhoneField.setText(c.getPhone());

        addressModel.setRowCount(0);
        addressCombo.removeAllItems();
        ArrayList<Address> addresses = c.getAddresses();
        for (int i = 0; i < addresses.size(); i++) {
            Address a = addresses.get(i);
            addressModel.addRow(new Object[]{
                a.getId(), a.getLabel(), a.getStreet(), a.getArea(), a.getCity(),
                a.getInstructions(), a.isDefault() ? "Yes" : "No"
            });
            addressCombo.addItem(a);
            if (a.isDefault()) {
                addressCombo.setSelectedItem(a);
            }
        }
    }

    private void handleAddToCart() {
        int rRow = restaurantTable.getSelectedRow();
        int mRow = menuTable.getSelectedRow();
        if (rRow < 0 || mRow < 0) {
            JOptionPane.showMessageDialog(null, "Please select a restaurant and a menu item.");
            return;
        }
        Restaurant r = currentRestaurants.get(rRow);
        int itemId = ((Integer) menuModel.getValueAt(mRow, 0)).intValue();
        MenuItem item = r.findMenuItem(itemId);

        String qtyInput = JOptionPane.showInputDialog(null, "Enter quantity for " + item.getName() + ":", "1");
        if (qtyInput == null) {
            return;
        }
        int qty;
        try {
            qty = Integer.parseInt(qtyInput.trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(null, "Please enter a valid whole number.", "Invalid Input", JOptionPane.ERROR_MESSAGE);
            return;
        }
        String result = customerController.addToCart(r, item, qty);
        if (result.equals("OK")) {
            refreshCart();
            JOptionPane.showMessageDialog(null, "Added " + qty + " x " + item.getName() + " to your cart.");
        } else {
            JOptionPane.showMessageDialog(null, result, "Cannot Add to Cart", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleChangeQty() {
        int row = cartTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(null, "Please select an item in the cart.");
            return;
        }
        int itemId = ((Integer) cartModel.getValueAt(row, 0)).intValue();
        String qtyInput = JOptionPane.showInputDialog(null, "Enter new quantity (0 to remove):", cartModel.getValueAt(row, 3).toString());
        if (qtyInput == null) {
            return;
        }
        int qty;
        try {
            qty = Integer.parseInt(qtyInput.trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(null, "Please enter a valid whole number.", "Invalid Input", JOptionPane.ERROR_MESSAGE);
            return;
        }
        String result = customerController.changeCartQty(itemId, qty);
        if (!result.equals("OK")) {
            JOptionPane.showMessageDialog(null, result, "Error", JOptionPane.ERROR_MESSAGE);
        }
        refreshCart();
    }

    private void handleRemoveCartItem() {
        int row = cartTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(null, "Please select an item to remove.");
            return;
        }
        int itemId = ((Integer) cartModel.getValueAt(row, 0)).intValue();
        String result = customerController.removeFromCart(itemId);
        if (!result.equals("OK")) {
            JOptionPane.showMessageDialog(null, result, "Error", JOptionPane.ERROR_MESSAGE);
        }
        refreshCart();
    }

    private void handlePlaceOrder() {
        Address address = (Address) addressCombo.getSelectedItem();
        PaymentMethod method;
        if (paymentCombo.getSelectedIndex() == 0) {
            method = new CashOnDelivery();
        } else {
            method = new SimulatedCardPayment(simulateFailureCheck.isSelected());
        }
        String result = customerController.placeOrder(address, method, instructionsField.getText());
        if (!result.equals("OK")) {
            JOptionPane.showMessageDialog(null, result, "Order Not Placed", JOptionPane.ERROR_MESSAGE);
            return;
        }
        instructionsField.setText("");
        refreshCart();
        refreshOrders();
        notificationPanel.refresh();

        Order created = customerController.getLastCreatedOrder();
        showOrderConfirmation(created);
    }

    private void showOrderConfirmation(Order order) {
        String msg = "Order Confirmed!\n\n";
        msg = msg + "Order #: " + order.getId() + "\n";
        msg = msg + "Restaurant: " + order.getRestaurant().getName() + "\n";
        msg = msg + "Address: " + order.getDeliveryAddress().toString() + "\n";
        msg = msg + "Status: " + order.getStatus().name() + "\n";
        msg = msg + "Payment: " + order.getPayment().getMethodName() + " (" + order.getPayment().getStatus().name() + ")\n\n";
        msg = msg + "Items:\n";
        ArrayList<OrderItem> items = order.getItems();
        for (int i = 0; i < items.size(); i++) {
            OrderItem oi = items.get(i);
            msg = msg + "  - " + oi.getQty() + " x " + oi.getItemNameSnapshot() + " = " + oi.getLineTotal() + " EGP\n";
        }
        msg = msg + "\nTotal: " + order.getTotal() + " EGP";
        JOptionPane.showMessageDialog(null, msg, "Order Confirmation", JOptionPane.INFORMATION_MESSAGE);
    }

    private void handleTrackOrder() {
        int row = ordersTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(null, "Please select an order first.");
            return;
        }
        int orderId = ((Integer) ordersModel.getValueAt(row, 0)).intValue();
        String details = customerController.trackOrder(orderId);
        JOptionPane.showMessageDialog(null, details, "Order Tracking", JOptionPane.INFORMATION_MESSAGE);
    }

    private void handleCancelOrder() {
        int row = ordersTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(null, "Please select an order to cancel.");
            return;
        }
        int orderId = ((Integer) ordersModel.getValueAt(row, 0)).intValue();
        String result = customerController.cancelOrder(orderId);
        if (result.equals("OK")) {
            JOptionPane.showMessageDialog(null, "Order #" + orderId + " has been cancelled.");
            refreshOrders();
            notificationPanel.refresh();
        } else {
            JOptionPane.showMessageDialog(null, result, "Cancellation Refused", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleSubmitReview() {
        int row = ordersTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(null, "Please select a delivered order to review.");
            return;
        }
        int orderId = ((Integer) ordersModel.getValueAt(row, 0)).intValue();
        JComboBox<Integer> ratingBox = new JComboBox<Integer>(new Integer[]{5, 4, 3, 2, 1});
        JTextField commentField = new JTextField();
        JPanel panel = new JPanel(new GridLayout(2, 2, 6, 6));
        panel.add(new JLabel("Rating (1 to 5):"));
        panel.add(ratingBox);
        panel.add(new JLabel("Comment (optional):"));
        panel.add(commentField);

        int option = JOptionPane.showConfirmDialog(null, panel, "Submit Review", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            int rating = ((Integer) ratingBox.getSelectedItem()).intValue();
            String result = customerController.submitReview(orderId, rating, commentField.getText());
            if (result.equals("OK")) {
                JOptionPane.showMessageDialog(null, "Thank you! Your review has been saved.");
                refreshRestaurants();
            } else {
                JOptionPane.showMessageDialog(null, result, "Review Refused", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void handleReportOrder() {
        int row = ordersTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(null, "Please select an order to report.");
            return;
        }
        int orderId = ((Integer) ordersModel.getValueAt(row, 0)).intValue();
        Order selectedOrder = null;
        ArrayList<Order> orders = customerController.getOrderHistory();
        for (int i = 0; i < orders.size(); i++) {
            if (orders.get(i).getId() == orderId) {
                selectedOrder = orders.get(i);
            }
        }
        openReportDialog(selectedOrder, selectedOrder == null ? null : selectedOrder.getRestaurant());
    }

    private void handleReportRestaurant() {
        int row = restaurantTable.getSelectedRow();
        if (row < 0 || row >= currentRestaurants.size()) {
            JOptionPane.showMessageDialog(null, "Please select a restaurant to report.");
            return;
        }
        openReportDialog(null, currentRestaurants.get(row));
    }

    private void openReportDialog(Order order, Restaurant restaurant) {
        JComboBox<String> reasonBox = new JComboBox<String>(new String[]{
            "Late Delivery", "Wrong or Missing Items", "Food Quality Issue", "Other"
        });
        JTextField descField = new JTextField();
        JPanel panel = new JPanel(new GridLayout(2, 2, 6, 6));
        panel.add(new JLabel("Reason:"));
        panel.add(reasonBox);
        panel.add(new JLabel("Details (optional):"));
        panel.add(descField);

        int option = JOptionPane.showConfirmDialog(null, panel, "Report a Problem", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            String result = customerController.reportProblem(order, restaurant, (String) reasonBox.getSelectedItem(), descField.getText());
            if (result.equals("OK")) {
                JOptionPane.showMessageDialog(null, "Report submitted. An administrator will review it.");
            } else {
                JOptionPane.showMessageDialog(null, result, "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void handleSaveProfile() {
        String result = customerController.updateProfile(profileNameField.getText(), profilePhoneField.getText());
        if (result.equals("OK")) {
            JOptionPane.showMessageDialog(null, "Profile updated.");
        } else {
            JOptionPane.showMessageDialog(null, result, "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleEditSelectedAddress() {
        int row = addressTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(null, "Please select an address to edit.");
            return;
        }
        int id = ((Integer) addressModel.getValueAt(row, 0)).intValue();
        Address existing = getCustomer().findAddressById(id);
        handleAddOrEditAddress(existing);
    }

    private void handleAddOrEditAddress(Address existing) {
        JTextField labelF = new JTextField(existing == null ? "" : existing.getLabel());
        JTextField streetF = new JTextField(existing == null ? "" : existing.getStreet());
        JTextField areaF = new JTextField(existing == null ? "" : existing.getArea());
        JTextField cityF = new JTextField(existing == null ? "" : existing.getCity());
        JTextField instrF = new JTextField(existing == null ? "" : existing.getInstructions());
        JCheckBox defCheck = new JCheckBox("Set as default", existing != null && existing.isDefault());

        JPanel panel = new JPanel(new GridLayout(6, 2, 6, 6));
        panel.add(new JLabel("Label (e.g. Home, Work):")); panel.add(labelF);
        panel.add(new JLabel("Street:")); panel.add(streetF);
        panel.add(new JLabel("Area:")); panel.add(areaF);
        panel.add(new JLabel("City:")); panel.add(cityF);
        panel.add(new JLabel("Instructions:")); panel.add(instrF);
        panel.add(new JLabel("")); panel.add(defCheck);

        String title = existing == null ? "Add Delivery Address" : "Edit Delivery Address";
        int option = JOptionPane.showConfirmDialog(null, panel, title, JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            String result;
            if (existing == null) {
                result = customerController.addAddress(labelF.getText(), streetF.getText(), areaF.getText(), cityF.getText(), instrF.getText(), defCheck.isSelected());
            } else {
                result = customerController.editAddress(existing.getId(), labelF.getText(), streetF.getText(), areaF.getText(), cityF.getText(), instrF.getText(), defCheck.isSelected());
            }
            if (result.equals("OK")) {
                refreshProfileAndAddresses();
            } else {
                JOptionPane.showMessageDialog(null, result, "Address Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void handleDeleteAddress() {
        int row = addressTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(null, "Please select an address to delete.");
            return;
        }
        int id = ((Integer) addressModel.getValueAt(row, 0)).intValue();
        String result = customerController.deleteAddress(id);
        if (result.equals("OK")) {
            refreshProfileAndAddresses();
        } else {
            JOptionPane.showMessageDialog(null, result, "Cannot Delete", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleSetDefaultAddress() {
        int row = addressTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(null, "Please select an address.");
            return;
        }
        int id = ((Integer) addressModel.getValueAt(row, 0)).intValue();
        String result = customerController.setDefaultAddress(id);
        if (result.equals("OK")) {
            refreshProfileAndAddresses();
        } else {
            JOptionPane.showMessageDialog(null, result, "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
