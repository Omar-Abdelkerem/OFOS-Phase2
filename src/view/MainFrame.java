package view;

import controller.AdminController;
import controller.AuthController;
import controller.CustomerController;
import controller.DriverController;
import controller.NotificationController;
import controller.RestaurantController;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import model.Administrator;
import model.Customer;
import model.DeliveryDriver;
import model.RestaurantStaff;
import model.User;

public class MainFrame extends JFrame {
    private AuthController authController;
    private CustomerController customerController;
    private RestaurantController restaurantController;
    private DriverController driverController;
    private AdminController adminController;
    private NotificationController notificationController;
    private JTabbedPane tabbedPane;

    public MainFrame(AuthController authController) {
        this.authController = authController;
        this.customerController = new CustomerController(authController);
        this.restaurantController = new RestaurantController(authController);
        this.driverController = new DriverController(authController);
        this.adminController = new AdminController(authController);
        this.notificationController = new NotificationController(authController);

        setTitle("OFOS Dashboard");
        setSize(960, 640);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        buildUI();
    }

    private void buildUI() {
        setLayout(new BorderLayout(8, 8));
        User user = authController.getCurrentUser();

        // Top header with user identity and Logout / Back to Login button
        JPanel topPanel = new JPanel(new BorderLayout());
        String headerText = user == null
            ? "  Browsing as Guest (Read-Only)"
            : "  Logged in as: " + user.getFullName() + " [" + user.getRoleName() + "] (" + user.getEmail() + ")";
        topPanel.add(new JLabel(headerText), BorderLayout.WEST);

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton logoutBtn = new JButton(user == null ? "Back to Login" : "Logout");
        logoutBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                returnToLogin();
            }
        });
        rightPanel.add(logoutBtn);
        topPanel.add(rightPanel, BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);

        tabbedPane = new JTabbedPane();
        if (user == null) {
            tabbedPane.addTab("Restaurants", new GuestPanel(customerController, this));
        } else if (user instanceof Customer) {
            NotificationPanel notifPanel = new NotificationPanel(authController, notificationController);
            CustomerPanel customerPanel = new CustomerPanel(authController, customerController, notifPanel);
            customerPanel.addTabsTo(tabbedPane);
            tabbedPane.addTab("Notifications", notifPanel);
        } else if (user instanceof RestaurantStaff) {
            NotificationPanel notifPanel = new NotificationPanel(authController, notificationController);
            RestaurantPanel restaurantPanel = new RestaurantPanel(restaurantController);
            restaurantPanel.addTabsTo(tabbedPane);
            tabbedPane.addTab("Notifications", notifPanel);
        } else if (user instanceof DeliveryDriver) {
            NotificationPanel notifPanel = new NotificationPanel(authController, notificationController);
            DriverPanel driverPanel = new DriverPanel(driverController);
            driverPanel.addTabsTo(tabbedPane);
            tabbedPane.addTab("Notifications", notifPanel);
        } else if (user instanceof Administrator) {
            NotificationPanel notifPanel = new NotificationPanel(authController, notificationController);
            AdminPanel adminPanel = new AdminPanel(adminController);
            adminPanel.addTabsTo(tabbedPane);
            tabbedPane.addTab("Notifications", notifPanel);
        }
        add(tabbedPane, BorderLayout.CENTER);
    }

    public JTabbedPane getTabbedPane() {
        return tabbedPane;
    }

    public void returnToLogin() {
        authController.logout();
        LoginFrame loginFrame = new LoginFrame(authController);
        loginFrame.setVisible(true);
        dispose();
    }
}
