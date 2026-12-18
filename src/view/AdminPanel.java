package view;

import controller.AdminController;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import model.Report;
import model.Restaurant;
import model.User;

public class AdminPanel {
    private AdminController adminController;

    private DefaultTableModel usersModel;
    private JTable usersTable;

    private DefaultTableModel restaurantsModel;
    private JTable restaurantsTable;

    private DefaultTableModel reportsModel;
    private JTable reportsTable;

    private DefaultTableModel activityModel;
    private JTextField activityFilterField;

    public AdminPanel(AdminController adminController) {
        this.adminController = adminController;
    }

    public void addTabsTo(JTabbedPane tabs) {
        tabs.addTab("Users", buildUsersTab());
        tabs.addTab("Restaurants", buildRestaurantsTab());
        tabs.addTab("Reports", buildReportsTab());
        tabs.addTab("Activity", buildActivityTab());
        refreshAll();
    }

    private JPanel buildUsersTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        String[] cols = {"ID", "Full Name", "Email", "Role", "Phone", "Status"};
        usersModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        usersTable = new JTable(usersModel);
        panel.add(new JScrollPane(usersTable), BorderLayout.CENTER);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton suspendBtn = new JButton("Suspend Account");
        JButton reactivateBtn = new JButton("Reactivate Account");
        JButton refreshBtn = new JButton("Refresh");

        suspendBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { handleUserStatus(false); }
        });
        reactivateBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { handleUserStatus(true); }
        });
        refreshBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { refreshAll(); }
        });

        btns.add(suspendBtn);
        btns.add(reactivateBtn);
        btns.add(refreshBtn);
        panel.add(btns, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildRestaurantsTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        String[] cols = {"ID", "Name", "Cuisine", "Address", "Open", "Approval Status"};
        restaurantsModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        restaurantsTable = new JTable(restaurantsModel);
        panel.add(new JScrollPane(restaurantsTable), BorderLayout.CENTER);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton approveBtn = new JButton("Approve");
        JButton rejectBtn = new JButton("Reject");
        JButton suspendBtn = new JButton("Suspend");
        JButton refreshBtn = new JButton("Refresh");

        approveBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { handleRestaurantStatus("APPROVED"); }
        });
        rejectBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { handleRestaurantStatus("REJECTED"); }
        });
        suspendBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { handleRestaurantStatus("SUSPENDED"); }
        });
        refreshBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { refreshAll(); }
        });

        btns.add(approveBtn);
        btns.add(rejectBtn);
        btns.add(suspendBtn);
        btns.add(refreshBtn);
        panel.add(btns, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildReportsTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        String[] cols = {"ID", "Customer", "Order #", "Restaurant", "Reason", "Details", "Status", "Reviewed By"};
        reportsModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        reportsTable = new JTable(reportsModel);
        panel.add(new JScrollPane(reportsTable), BorderLayout.CENTER);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton resolveBtn = new JButton("Resolve");
        JButton dismissBtn = new JButton("Dismiss");
        JButton refreshBtn = new JButton("Refresh");

        resolveBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { handleReport(true); }
        });
        dismissBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { handleReport(false); }
        });
        refreshBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { refreshAll(); }
        });

        btns.add(resolveBtn);
        btns.add(dismissBtn);
        btns.add(refreshBtn);
        panel.add(btns, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildActivityTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        activityFilterField = new JTextField(20);
        JButton filterBtn = new JButton("Filter");
        JButton refreshBtn = new JButton("Refresh");

        filterBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { refreshActivity(); }
        });
        refreshBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                activityFilterField.setText("");
                refreshActivity();
            }
        });
        filterPanel.add(new JLabel("Filter by keyword / date:"));
        filterPanel.add(activityFilterField);
        filterPanel.add(filterBtn);
        filterPanel.add(refreshBtn);
        panel.add(filterPanel, BorderLayout.NORTH);

        String[] cols = {"Activity Record"};
        activityModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable activityTable = new JTable(activityModel);
        panel.add(new JScrollPane(activityTable), BorderLayout.CENTER);
        return panel;
    }

    public void refreshAll() {
        refreshUsers();
        refreshRestaurants();
        refreshReports();
        refreshActivity();
    }

    private void refreshUsers() {
        usersModel.setRowCount(0);
        ArrayList<User> users = adminController.getAllUsers();
        for (int i = 0; i < users.size(); i++) {
            User u = users.get(i);
            usersModel.addRow(new Object[]{
                u.getId(), u.getFullName(), u.getEmail(), u.getRoleName(), u.getPhone(),
                u.isActive() ? "Active" : "Suspended"
            });
        }
    }

    private void refreshRestaurants() {
        restaurantsModel.setRowCount(0);
        ArrayList<Restaurant> list = adminController.getAllRestaurants();
        for (int i = 0; i < list.size(); i++) {
            Restaurant r = list.get(i);
            restaurantsModel.addRow(new Object[]{
                r.getId(), r.getName(), r.getCuisineType(), r.getAddress(),
                r.isOpen() ? "Open" : "Closed", r.getApprovalStatus()
            });
        }
    }

    private void refreshReports() {
        reportsModel.setRowCount(0);
        ArrayList<Report> list = adminController.getReports();
        for (int i = 0; i < list.size(); i++) {
            Report rep = list.get(i);
            reportsModel.addRow(new Object[]{
                rep.getId(),
                rep.getCustomer().getFullName(),
                rep.getOrder() == null ? "-" : String.valueOf(rep.getOrder().getId()),
                rep.getRestaurant() == null ? "-" : rep.getRestaurant().getName(),
                rep.getReason(),
                rep.getDescription(),
                rep.getStatus(),
                rep.getReviewedBy() == null ? "-" : rep.getReviewedBy().getFullName()
            });
        }
    }

    private void refreshActivity() {
        activityModel.setRowCount(0);
        ArrayList<String> logs = adminController.getActivityLog(activityFilterField.getText());
        for (int i = logs.size() - 1; i >= 0; i--) {
            activityModel.addRow(new Object[]{logs.get(i)});
        }
    }

    private void handleUserStatus(boolean activate) {
        int row = usersTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(null, "Please select a user first.");
            return;
        }
        int userId = ((Integer) usersModel.getValueAt(row, 0)).intValue();
        String result = activate ? adminController.reactivateUser(userId) : adminController.suspendUser(userId);
        if (result.equals("OK")) {
            refreshAll();
        } else {
            JOptionPane.showMessageDialog(null, result, "Action Refused", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleRestaurantStatus(String action) {
        int row = restaurantsTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(null, "Please select a restaurant first.");
            return;
        }
        int id = ((Integer) restaurantsModel.getValueAt(row, 0)).intValue();
        String result;
        if (action.equals("APPROVED")) {
            result = adminController.approveRestaurant(id);
        } else if (action.equals("REJECTED")) {
            result = adminController.rejectRestaurant(id);
        } else {
            result = adminController.suspendRestaurant(id);
        }
        if (result.equals("OK")) {
            refreshAll();
        } else {
            JOptionPane.showMessageDialog(null, result, "Action Refused", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleReport(boolean resolve) {
        int row = reportsTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(null, "Please select a report first.");
            return;
        }
        int id = ((Integer) reportsModel.getValueAt(row, 0)).intValue();
        String result = resolve ? adminController.resolveReport(id) : adminController.dismissReport(id);
        if (result.equals("OK")) {
            refreshAll();
        } else {
            JOptionPane.showMessageDialog(null, result, "Action Refused", JOptionPane.ERROR_MESSAGE);
        }
    }
}
