package view;

import controller.RestaurantController;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import model.MenuItem;
import model.Order;
import model.OrderItem;
import model.OrderStatus;
import model.Restaurant;

public class RestaurantPanel {
    private RestaurantController restaurantController;

    private DefaultTableModel menuModel;
    private JTable menuTable;
    private JLabel restaurantHeaderLabel;

    private DefaultTableModel ordersModel;
    private JTable ordersTable;

    public RestaurantPanel(RestaurantController restaurantController) {
        this.restaurantController = restaurantController;
    }

    public void addTabsTo(JTabbedPane tabs) {
        tabs.addTab("Menu", buildMenuTab());
        tabs.addTab("Incoming Orders", buildOrdersTab());
        refreshMenu();
        refreshOrders();
    }

    private JPanel buildMenuTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));

        JPanel top = new JPanel(new BorderLayout());
        restaurantHeaderLabel = new JLabel();
        JButton editInfoBtn = new JButton("Edit Restaurant Info");
        editInfoBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { handleEditRestaurantInfo(); }
        });
        top.add(restaurantHeaderLabel, BorderLayout.WEST);
        top.add(editInfoBtn, BorderLayout.EAST);
        panel.add(top, BorderLayout.NORTH);

        String[] cols = {"ID", "Name", "Category", "Description", "Price (EGP)", "Available"};
        menuModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        menuTable = new JTable(menuModel);
        panel.add(new JScrollPane(menuTable), BorderLayout.CENTER);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addBtn = new JButton("Add Item");
        JButton editBtn = new JButton("Edit Selected");
        JButton removeBtn = new JButton("Remove Selected");
        JButton refreshBtn = new JButton("Refresh");

        addBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { openMenuItemDialog(null); }
        });
        editBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { handleEditMenuItem(); }
        });
        removeBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { handleRemoveMenuItem(); }
        });
        refreshBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { refreshMenu(); }
        });

        btns.add(addBtn);
        btns.add(editBtn);
        btns.add(removeBtn);
        btns.add(refreshBtn);
        panel.add(btns, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildOrdersTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        String[] cols = {"Order ID", "Customer", "Items", "Address", "Notes", "Total", "Payment", "Status"};
        ordersModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        ordersTable = new JTable(ordersModel);
        panel.add(new JScrollPane(ordersTable), BorderLayout.CENTER);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton acceptBtn = new JButton("Accept");
        JButton rejectBtn = new JButton("Reject");
        JButton prepBtn = new JButton("Mark Preparing");
        JButton readyBtn = new JButton("Mark Ready for Pickup");
        JButton refreshBtn = new JButton("Refresh");

        acceptBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { handleAccept(); }
        });
        rejectBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { handleReject(); }
        });
        prepBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { handlePrep(OrderStatus.PREPARING); }
        });
        readyBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { handlePrep(OrderStatus.READY_FOR_PICKUP); }
        });
        refreshBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { refreshOrders(); }
        });

        btns.add(acceptBtn);
        btns.add(rejectBtn);
        btns.add(prepBtn);
        btns.add(readyBtn);
        btns.add(refreshBtn);
        panel.add(btns, BorderLayout.SOUTH);
        return panel;
    }

    public void refreshMenu() {
        Restaurant r = restaurantController.getMyRestaurant();
        if (r == null) {
            return;
        }
        restaurantHeaderLabel.setText(
            r.getName() + " (" + r.getCuisineType() + ") | Approval: " + r.getApprovalStatus()
            + " | " + (r.isOpen() ? "Open" : "Closed")
        );
        menuModel.setRowCount(0);
        ArrayList<MenuItem> items = r.getMenuItems();
        for (int i = 0; i < items.size(); i++) {
            MenuItem item = items.get(i);
            menuModel.addRow(new Object[]{
                item.getId(), item.getName(), item.getCategory(), item.getDescription(),
                item.getPrice(), item.isAvailable() ? "Yes" : "No"
            });
        }
    }

    public void refreshOrders() {
        ordersModel.setRowCount(0);
        ArrayList<Order> orders = restaurantController.getIncomingOrders();
        for (int i = 0; i < orders.size(); i++) {
            Order o = orders.get(i);
            ordersModel.addRow(new Object[]{
                o.getId(),
                o.getCustomer().getFullName(),
                summarizeItems(o.getItems()),
                o.getDeliveryAddress().getArea() + ", " + o.getDeliveryAddress().getCity(),
                o.getSpecialInstructions(),
                o.getTotal() + " EGP",
                o.getPayment().getStatus().name(),
                o.getStatus().name()
            });
        }
    }

    private String summarizeItems(ArrayList<OrderItem> items) {
        String text = "";
        for (int i = 0; i < items.size(); i++) {
            if (i > 0) {
                text = text + ", ";
            }
            text = text + items.get(i).getQty() + "x " + items.get(i).getItemNameSnapshot();
        }
        return text;
    }

    private void handleEditRestaurantInfo() {
        Restaurant r = restaurantController.getMyRestaurant();
        JTextField nameF = new JTextField(r.getName());
        JTextField descF = new JTextField(r.getDescription());
        JTextField cuisineF = new JTextField(r.getCuisineType());
        JTextField addrF = new JTextField(r.getAddress());
        JTextField phoneF = new JTextField(r.getPhone());
        JCheckBox openCheck = new JCheckBox("Currently Open", r.isOpen());

        JPanel panel = new JPanel(new GridLayout(6, 2, 6, 6));
        panel.add(new JLabel("Name:")); panel.add(nameF);
        panel.add(new JLabel("Description:")); panel.add(descF);
        panel.add(new JLabel("Cuisine:")); panel.add(cuisineF);
        panel.add(new JLabel("Address:")); panel.add(addrF);
        panel.add(new JLabel("Phone:")); panel.add(phoneF);
        panel.add(new JLabel("")); panel.add(openCheck);

        int option = JOptionPane.showConfirmDialog(null, panel, "Edit Restaurant Info", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            String result = restaurantController.updateRestaurantInfo(
                nameF.getText(), descF.getText(), cuisineF.getText(), addrF.getText(), phoneF.getText(), openCheck.isSelected()
            );
            if (result.equals("OK")) {
                refreshMenu();
            } else {
                JOptionPane.showMessageDialog(null, result, "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void handleEditMenuItem() {
        int row = menuTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(null, "Please select a menu item to edit.");
            return;
        }
        int itemId = ((Integer) menuModel.getValueAt(row, 0)).intValue();
        MenuItem item = restaurantController.getMyRestaurant().findMenuItem(itemId);
        openMenuItemDialog(item);
    }

    private void openMenuItemDialog(MenuItem existing) {
        JTextField nameF = new JTextField(existing == null ? "" : existing.getName());
        JTextField descF = new JTextField(existing == null ? "" : existing.getDescription());
        JTextField catF = new JTextField(existing == null ? "" : existing.getCategory());
        JTextField priceF = new JTextField(existing == null ? "" : String.valueOf(existing.getPrice()));
        JCheckBox availCheck = new JCheckBox("Available", existing == null || existing.isAvailable());

        JPanel panel = new JPanel(new GridLayout(5, 2, 6, 6));
        panel.add(new JLabel("Item Name:")); panel.add(nameF);
        panel.add(new JLabel("Description:")); panel.add(descF);
        panel.add(new JLabel("Category:")); panel.add(catF);
        panel.add(new JLabel("Price (EGP):")); panel.add(priceF);
        panel.add(new JLabel("")); panel.add(availCheck);

        String title = existing == null ? "Add Menu Item" : "Edit Menu Item";
        int option = JOptionPane.showConfirmDialog(null, panel, title, JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            double price;
            try {
                price = Double.parseDouble(priceF.getText().trim());
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(null, "Please enter a valid numeric price.", "Invalid Price", JOptionPane.ERROR_MESSAGE);
                return;
            }
            String result;
            if (existing == null) {
                result = restaurantController.addMenuItem(nameF.getText(), descF.getText(), catF.getText(), price, availCheck.isSelected());
            } else {
                result = restaurantController.editMenuItem(existing.getId(), nameF.getText(), descF.getText(), catF.getText(), price, availCheck.isSelected());
            }
            if (result.equals("OK")) {
                refreshMenu();
            } else {
                JOptionPane.showMessageDialog(null, result, "Menu Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void handleRemoveMenuItem() {
        int row = menuTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(null, "Please select a menu item to remove.");
            return;
        }
        int itemId = ((Integer) menuModel.getValueAt(row, 0)).intValue();
        String result = restaurantController.removeMenuItem(itemId);
        if (result.equals("OK")) {
            refreshMenu();
        } else {
            JOptionPane.showMessageDialog(null, result, "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private Integer getSelectedOrderId() {
        int row = ordersTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(null, "Please select an order first.");
            return null;
        }
        return (Integer) ordersModel.getValueAt(row, 0);
    }

    private void handleAccept() {
        Integer id = getSelectedOrderId();
        if (id == null) { return; }
        String result = restaurantController.acceptOrder(id.intValue());
        showResultAndRefresh(result, "Order accepted.");
    }

    private void handleReject() {
        Integer id = getSelectedOrderId();
        if (id == null) { return; }
        String reason = JOptionPane.showInputDialog(null, "Enter rejection reason:");
        if (reason == null) { return; }
        String result = restaurantController.rejectOrder(id.intValue(), reason);
        showResultAndRefresh(result, "Order rejected.");
    }

    private void handlePrep(OrderStatus nextStatus) {
        Integer id = getSelectedOrderId();
        if (id == null) { return; }
        String result = restaurantController.updatePreparation(id.intValue(), nextStatus);
        showResultAndRefresh(result, "Order updated to " + nextStatus.name() + ".");
    }

    private void showResultAndRefresh(String result, String okMessage) {
        if (result.equals("OK")) {
            JOptionPane.showMessageDialog(null, okMessage);
            refreshOrders();
        } else {
            JOptionPane.showMessageDialog(null, result, "Action Refused", JOptionPane.ERROR_MESSAGE);
        }
    }
}
