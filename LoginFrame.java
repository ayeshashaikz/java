package com.canteen.gui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import com.canteen.services.UserService;
import com.canteen.models.User;
import com.canteen.exceptions.*;

/**
 * Login Frame - User authentication interface
 */
public class LoginFrame extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JButton registerButton;
    private JLabel messageLabel;
    private UserService userService;
    
    public LoginFrame() {
        this.userService = UserService.getInstance();
        initializeGUI();
    }
    
    private void initializeGUI() {
        setTitle("Canteen Food Ordering System - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(400, 300);
        setLocationRelativeTo(null);
        setResizable(false);
        
        // Main panel with color
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout());
        mainPanel.setBackground(new Color(240, 240, 240));
        
        // Title panel
        JPanel titlePanel = new JPanel();
        titlePanel.setBackground(new Color(70, 130, 180));
        JLabel titleLabel = new JLabel("Canteen Ordering System");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setForeground(Color.WHITE);
        titlePanel.add(titleLabel);
        
        // Login panel
        JPanel loginPanel = new JPanel();
        loginPanel.setLayout(new GridLayout(4, 2, 10, 10));
        loginPanel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));
        loginPanel.setBackground(new Color(240, 240, 240));
        
        // Username
        JLabel usernameLabel = new JLabel("Username:");
        usernameLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        usernameField = new JTextField();
        usernameField.setFont(new Font("Arial", Font.PLAIN, 12));
        
        // Password
        JLabel passwordLabel = new JLabel("Password:");
        passwordLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        passwordField = new JPasswordField();
        passwordField.setFont(new Font("Arial", Font.PLAIN, 12));
        
        // Message label
        messageLabel = new JLabel();
        messageLabel.setFont(new Font("Arial", Font.PLAIN, 10));
        messageLabel.setForeground(Color.RED);
        
        // Add components
        loginPanel.add(usernameLabel);
        loginPanel.add(usernameField);
        loginPanel.add(passwordLabel);
        loginPanel.add(passwordField);
        loginPanel.add(messageLabel);
        loginPanel.add(new JLabel());
        
        // Button panel
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 0));
        buttonPanel.setBackground(new Color(240, 240, 240));
        
        loginButton = new JButton("Login");
        loginButton.setFont(new Font("Arial", Font.BOLD, 12));
        loginButton.setBackground(new Color(70, 130, 180));
        loginButton.setForeground(Color.WHITE);
        loginButton.setPreferredSize(new Dimension(100, 35));
        loginButton.addActionListener(e -> handleLogin());
        
        registerButton = new JButton("Register");
        registerButton.setFont(new Font("Arial", Font.BOLD, 12));
        registerButton.setBackground(new Color(100, 100, 100));
        registerButton.setForeground(Color.WHITE);
        registerButton.setPreferredSize(new Dimension(100, 35));
        registerButton.addActionListener(e -> openRegistrationDialog());
        
        buttonPanel.add(loginButton);
        buttonPanel.add(registerButton);
        
        loginPanel.add(buttonPanel);
        
        mainPanel.add(titlePanel, BorderLayout.NORTH);
        mainPanel.add(loginPanel, BorderLayout.CENTER);
        
        add(mainPanel);
        setVisible(true);
    }
    
    /**
     * Handles login action.
     */
    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        
        if (username.isEmpty() || password.isEmpty()) {
            messageLabel.setText("Please enter username and password");
            messageLabel.setForeground(Color.RED);
            return;
        }
        
        try {
            User user = userService.authenticate(username, password);
            messageLabel.setText("Login successful!");
            messageLabel.setForeground(new Color(0, 128, 0));
            
            // Delay to show message
            Timer timer = new Timer(1000, e -> {
                this.dispose();
                if (user.getRole().equals("ADMIN")) {
                    new AdminDashboard(user);
                } else {
                    new CustomerDashboard(user);
                }
            });
            timer.setRepeats(false);
            timer.start();
            
        } catch (AuthenticationException e) {
            messageLabel.setText("Login failed: " + e.getMessage());
            messageLabel.setForeground(Color.RED);
        } catch (DatabaseException e) {
            messageLabel.setText("Database error: " + e.getMessage());
            messageLabel.setForeground(Color.RED);
        }
    }
    
    /**
     * Opens registration dialog.
     */
    private void openRegistrationDialog() {
        new RegistrationDialog(this);
    }
    
    /**
     * Main entry point
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginFrame());
    }
}
