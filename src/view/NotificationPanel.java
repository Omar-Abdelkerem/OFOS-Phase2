package view;

import controller.AuthController;
import controller.NotificationController;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import model.Notification;
import model.User;

public class NotificationPanel extends JPanel {
    private AuthController authController;
    private NotificationController notificationController;
    private DefaultTableModel tableModel;
    private JTable table;

    public NotificationPanel(AuthController authController, NotificationController notificationController) {
        this.authController = authController;
        this.notificationController = notificationController;
        setLayout(new BorderLayout(8, 8));
        buildUI();
        refresh();
    }

    private void buildUI() {
        String[] cols = {"ID", "Status", "Time", "Message"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        table = new JTable(tableModel);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton markReadBtn = new JButton("Mark Selected as Read");
        JButton markAllBtn = new JButton("Mark All as Read");
        JButton refreshBtn = new JButton("Refresh");

        markReadBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                handleMarkRead();
            }
        });
        markAllBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                handleMarkAllRead();
            }
        });
        refreshBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                refresh();
            }
        });

        btnPanel.add(markReadBtn);
        btnPanel.add(markAllBtn);
        btnPanel.add(refreshBtn);
        add(btnPanel, BorderLayout.SOUTH);
    }

    public void refresh() {
        tableModel.setRowCount(0);
        User user = authController.getCurrentUser();
        ArrayList<Notification> list = notificationController.getNotifications(user);
        for (int i = 0; i < list.size(); i++) {
            Notification n = list.get(i);
            tableModel.addRow(new Object[]{
                n.getId(),
                n.isRead() ? "Read" : "UNREAD",
                n.getCreatedAt(),
                n.getMessage()
            });
        }
    }

    private void handleMarkRead() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a notification first.");
            return;
        }
        int id = ((Integer) tableModel.getValueAt(row, 0)).intValue();
        String result = notificationController.markAsRead(authController.getCurrentUser(), id);
        if (!result.equals("OK")) {
            JOptionPane.showMessageDialog(this, result, "Error", JOptionPane.ERROR_MESSAGE);
        }
        refresh();
    }

    private void handleMarkAllRead() {
        String result = notificationController.markAllAsRead(authController.getCurrentUser());
        if (!result.equals("OK")) {
            JOptionPane.showMessageDialog(this, result, "Error", JOptionPane.ERROR_MESSAGE);
        }
        refresh();
    }
}
