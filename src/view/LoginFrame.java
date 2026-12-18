package view;

import controller.AuthController;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

public class LoginFrame extends JFrame {
    private AuthController authController;
    private JTextField emailField;
    private JPasswordField passwordField;

    public LoginFrame(AuthController authController) {
        this.authController = authController;
        setTitle("OFOS - Online Food Ordering System");
        setSize(420, 270);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        buildUI();
    }

    private void buildUI() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JLabel titleLabel = new JLabel("Online Food Ordering System (OFOS)", JLabel.CENTER);
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridLayout(2, 2, 8, 8));
        formPanel.add(new JLabel("Email:"));
        emailField = new JTextField();
        formPanel.add(emailField);

        formPanel.add(new JLabel("Password:"));
        passwordField = new JPasswordField();
        formPanel.add(passwordField);
        mainPanel.add(formPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new GridLayout(2, 2, 8, 8));
        JButton loginBtn = new JButton("Login");
        JButton registerBtn = new JButton("Register");
        JButton guestBtn = new JButton("Browse as Guest");
        JButton exitBtn = new JButton("Exit");

        loginBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                handleLogin();
            }
        });
        registerBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                handleRegister();
            }
        });
        guestBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                openGuestDashboard();
            }
        });
        exitBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                System.exit(0);
            }
        });

        buttonPanel.add(loginBtn);
        buttonPanel.add(registerBtn);
        buttonPanel.add(guestBtn);
        buttonPanel.add(exitBtn);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private void handleLogin() {
        String email = emailField.getText();
        String password = new String(passwordField.getPassword());
        String result = authController.login(email, password);
        if (!result.equals("OK")) {
            JOptionPane.showMessageDialog(this, result, "Login Failed", JOptionPane.ERROR_MESSAGE);
            return;
        }
        MainFrame mainFrame = new MainFrame(authController);
        mainFrame.setVisible(true);
        dispose();
    }

    private void handleRegister() {
        JTextField nameField = new JTextField();
        JTextField regEmailField = new JTextField();
        JTextField phoneField = new JTextField();
        JPasswordField regPasswordField = new JPasswordField();

        JPanel panel = new JPanel(new GridLayout(4, 2, 6, 6));
        panel.add(new JLabel("Full Name:"));
        panel.add(nameField);
        panel.add(new JLabel("Email:"));
        panel.add(regEmailField);
        panel.add(new JLabel("Phone:"));
        panel.add(phoneField);
        panel.add(new JLabel("Password (min 4 chars):"));
        panel.add(regPasswordField);

        int option = JOptionPane.showConfirmDialog(
            this, panel, "Register Customer Account", JOptionPane.OK_CANCEL_OPTION
        );
        if (option == JOptionPane.OK_OPTION) {
            String result = authController.register(
                nameField.getText(),
                regEmailField.getText(),
                phoneField.getText(),
                new String(regPasswordField.getPassword())
            );
            if (result.equals("OK")) {
                JOptionPane.showMessageDialog(this, "Account created! You can now log in.");
                emailField.setText(regEmailField.getText().trim());
                passwordField.setText("");
            } else {
                JOptionPane.showMessageDialog(this, result, "Registration Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void openGuestDashboard() {
        authController.logout();
        MainFrame mainFrame = new MainFrame(authController);
        mainFrame.setVisible(true);
        dispose();
    }
}
