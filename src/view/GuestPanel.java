package view;

import controller.CustomerController;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;
import model.MenuItem;
import model.Restaurant;

// Read-only browsing tab for unregistered Guests.
public class GuestPanel extends JPanel {
    private CustomerController customerController;
    private MainFrame mainFrame;
    private JTextField searchField;
    private JComboBox<String> cuisineBox;
    private JCheckBox onlyOpenCheck;
    private DefaultTableModel restaurantModel;
    private JTable restaurantTable;
    private DefaultTableModel menuModel;
    private JTable menuTable;
    private JLabel infoLabel;
    private ArrayList<Restaurant> currentRestaurants;

    public GuestPanel(CustomerController customerController, MainFrame mainFrame) {
        this.customerController = customerController;
        this.mainFrame = mainFrame;
        this.currentRestaurants = new ArrayList<Restaurant>();
        setLayout(new BorderLayout(8, 8));
        buildUI();
        loadRestaurants();
    }

    private void buildUI() {
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchField = new JTextField(15);
        cuisineBox = new JComboBox<String>(new String[]{"All", "Italian", "American", "Japanese"});
        onlyOpenCheck = new JCheckBox("Open Only");
        JButton searchBtn = new JButton("Search");
        JButton loginToOrderBtn = new JButton("Login to Order");

        searchBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                loadRestaurants();
            }
        });
        loginToOrderBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                mainFrame.returnToLogin();
            }
        });

        searchPanel.add(new JLabel("Search:"));
        searchPanel.add(searchField);
        searchPanel.add(new JLabel("Cuisine:"));
        searchPanel.add(cuisineBox);
        searchPanel.add(onlyOpenCheck);
        searchPanel.add(searchBtn);
        searchPanel.add(loginToOrderBtn);
        add(searchPanel, BorderLayout.NORTH);

        JPanel tablesPanel = new JPanel(new GridLayout(2, 1, 8, 8));

        String[] rCols = {"ID", "Name", "Cuisine", "Status", "Delivery Fee", "Rating"};
        restaurantModel = new DefaultTableModel(rCols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        restaurantTable = new JTable(restaurantModel);
        restaurantTable.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting()) {
                    loadSelectedMenu();
                }
            }
        });
        tablesPanel.add(new JScrollPane(restaurantTable));

        JPanel menuContainer = new JPanel(new BorderLayout(4, 4));
        infoLabel = new JLabel("Select a restaurant above to view its details and menu.");
        menuContainer.add(infoLabel, BorderLayout.NORTH);

        String[] mCols = {"ID", "Item", "Category", "Description", "Price (EGP)", "Availability"};
        menuModel = new DefaultTableModel(mCols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        menuTable = new JTable(menuModel);
        menuContainer.add(new JScrollPane(menuTable), BorderLayout.CENTER);
        tablesPanel.add(menuContainer);

        add(tablesPanel, BorderLayout.CENTER);
    }

    private void loadRestaurants() {
        String text = searchField.getText();
        String cuisine = (String) cuisineBox.getSelectedItem();
        boolean onlyOpen = onlyOpenCheck.isSelected();
        currentRestaurants = customerController.searchRestaurants(text, cuisine, onlyOpen);

        restaurantModel.setRowCount(0);
        menuModel.setRowCount(0);
        if (currentRestaurants.isEmpty()) {
            infoLabel.setText("No matching restaurants found.");
            return;
        }
        for (int i = 0; i < currentRestaurants.size(); i++) {
            Restaurant r = currentRestaurants.get(i);
            String ratingText = r.getReviews().isEmpty() ? "No ratings" : String.format("%.1f / 5", r.getAverageRating());
            restaurantModel.addRow(new Object[]{
                r.getId(), r.getName(), r.getCuisineType(),
                r.isOpen() ? "Open" : "Closed",
                CustomerController.DELIVERY_FEE + " EGP",
                ratingText
            });
        }
        restaurantTable.setRowSelectionInterval(0, 0);
        loadSelectedMenu();
    }

    private void loadSelectedMenu() {
        menuModel.setRowCount(0);
        int row = restaurantTable.getSelectedRow();
        if (row < 0 || row >= currentRestaurants.size()) {
            return;
        }
        Restaurant r = currentRestaurants.get(row);
        infoLabel.setText(r.getName() + " - " + r.getDescription() + " | Address: " + r.getAddress() + " | " + (r.isOpen() ? "Open" : "Closed"));
        ArrayList<MenuItem> items = r.getMenuItems();
        for (int i = 0; i < items.size(); i++) {
            MenuItem item = items.get(i);
            menuModel.addRow(new Object[]{
                item.getId(), item.getName(), item.getCategory(), item.getDescription(),
                item.getPrice(), item.isAvailable() ? "Available" : "Unavailable"
            });
        }
    }
}
