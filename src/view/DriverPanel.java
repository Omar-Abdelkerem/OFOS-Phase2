package view;

import controller.DriverController;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import model.Delivery;
import model.Order;

public class DriverPanel {
    private DriverController driverController;
    private DefaultTableModel tableModel;
    private JTable table;

    public DriverPanel(DriverController driverController) {
        this.driverController = driverController;
    }

    public void addTabsTo(JTabbedPane tabs) {
        tabs.addTab("My Deliveries", buildDeliveriesTab());
        refresh();
    }

    private JPanel buildDeliveriesTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        String[] cols = {
            "Delivery ID", "Order ID", "Restaurant", "Pickup Address",
            "Customer", "Delivery Address", "Payment", "Status", "Assigned At"
        };
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton pickUpBtn = new JButton("Mark Picked Up");
        JButton deliverBtn = new JButton("Mark Delivered");
        JButton refreshBtn = new JButton("Refresh");

        pickUpBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { handlePickedUp(); }
        });
        deliverBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { handleDelivered(); }
        });
        refreshBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { refresh(); }
        });

        btns.add(pickUpBtn);
        btns.add(deliverBtn);
        btns.add(refreshBtn);
        panel.add(btns, BorderLayout.SOUTH);
        return panel;
    }

    public void refresh() {
        tableModel.setRowCount(0);
        ArrayList<Delivery> list = driverController.getAssignedDeliveries();
        for (int i = 0; i < list.size(); i++) {
            Delivery d = list.get(i);
            Order o = d.getOrder();
            tableModel.addRow(new Object[]{
                d.getId(),
                o.getId(),
                o.getRestaurant().getName(),
                o.getRestaurant().getAddress(),
                o.getCustomer().getFullName(),
                o.getDeliveryAddress().toString(),
                o.getPayment().getMethodName() + " (" + o.getPayment().getStatus().name() + ")",
                d.getStatus().name(),
                d.getAssignedAt()
            });
        }
    }

    private void handlePickedUp() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(null, "Please select a delivery first.");
            return;
        }
        int id = ((Integer) tableModel.getValueAt(row, 0)).intValue();
        String result = driverController.markPickedUp(id);
        if (result.equals("OK")) {
            JOptionPane.showMessageDialog(null, "Delivery #" + id + " marked as Picked Up.");
            refresh();
        } else {
            JOptionPane.showMessageDialog(null, result, "Action Refused", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleDelivered() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(null, "Please select a delivery first.");
            return;
        }
        int id = ((Integer) tableModel.getValueAt(row, 0)).intValue();
        String result = driverController.markDelivered(id);
        if (result.equals("OK")) {
            JOptionPane.showMessageDialog(null, "Delivery #" + id + " marked as Delivered.");
            refresh();
        } else {
            JOptionPane.showMessageDialog(null, result, "Action Refused", JOptionPane.ERROR_MESSAGE);
        }
    }
}
