package com.canteen.gui;

import javax.swing.*;
import java.awt.*;
import com.canteen.services.UserService;
import com.canteen.exceptions.DatabaseException;

/**
 * Registration Dialog - User registration interface
 */
public class RegistrationDialog extends JDialog {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JPasswordField confirmPasswordField;
    private JTextField emailField;
    private JTextField phoneField;
    private JComboBox<String> roleCombo;
    private JButton registerButton;
    private JButton cancelButton;
    private JLabel messageLabel;
    private UserService userService;
    
    public RegistrationDialog(Frame parent) {
        super(parent, "Register New User", true);
        this.userService = UserService.getInstance();
        initializeGUI();
    }
    
    private void initializeGUI() {
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        setSize(450, 500);
        setLocationRelativeTo(getParent());
        setResizable(false);
        
        // Main panel
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout());
        mainPanel.setBackground(new Color(240, 240, 240));
        
        // Title panel
        JPanel titlePanel = new JPanel();
        titlePanel.setBackground(new Color(70, 130, 180));
        JLabel titleLabel = new JLabel("Create New Account");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        titleLabel.setForeground(Color.WHITE);
        titlePanel.add(titleLabel);
        
        // Form panel
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new GridLayout(7, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        formPanel.setBackground(new Color(240, 240, 240));
        
        // Username
        JLabel usernameLabel = new JLabel("Username:");
        usernameLabel.setFont(new Font("Arial", Font.PLAIN, 11));
        usernameField = new JTextField();
        usernameField.setFont(new Font("Arial", Font.PLAIN, 11));
        
        // Password
        JLabel passwordLabel = new JLabel("Password:");
        passwordLabel.setFont(new Font("Arial", Font.PLAIN, 11));
        passwordField = new JPasswordField();
        passwordField.setFont(new Font("Arial", Font.PLAIN, 11));
        
        // Confirm Password
        JLabel confirmLabel = new JLabel("Confirm Password:");
        confirmLabel.setFont(new Font("Arial", Font.PLAIN, 11));
        confirmPasswordField = new JPasswordField();
        confirmPasswordField.setFont(new Font("Arial", Font.PLAIN, 11));
        
        // Email
        JLabel emailLabel = new JLabel("Email:");
        emailLabel.setFont(new Font("Arial", Font.PLAIN, 11));
        emailField = new JTextField();
        emailField.setFont(new Font("Arial", Font.PLAIN, 11));
        
        // Phone
        JLabel phoneLabel = new JLabel("Phone Number:");
        phoneLabel.setFont(new Font("Arial", Font.PLAIN, 11));
        phoneField = new JTextField();
        phoneField.setFont(new Font("Arial", Font.PLAIN, 11));
        
        // Role
        JLabel roleLabel = new JLabel("Role:");
        roleLabel.setFont(new Font("Arial", Font.PLAIN, 11));
        roleCombo = new JComboBox<>(new String[]{"STUDENT", "FACULTY", "STAFF"});
        roleCombo.setFont(new Font("Arial", Font.PLAIN, 11));
        
        // Message label
        messageLabel = new JLabel();
        messageLabel.setFont(new Font("Arial", Font.PLAIN, 10));
        messageLabel.setForeground(Color.RED);
        
        // Add components
        formPanel.add(usernameLabel);
        formPanel.add(usernameField);
        formPanel.add(passwordLabel);
        formPanel.add(passwordField);
        formPanel.add(confirmLabel);
        formPanel.add(confirmPasswordField);
        formPanel.add(emailLabel);
        formPanel.add(emailField);
        formPanel.add(phoneLabel);
        formPanel.add(phoneField);
        formPanel.add(roleLabel);
        formPanel.add(roleCombo);
        formPanel.add(messageLabel);
        formPanel.add(new JLabel());
        
        // Button panel
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 15));
        buttonPanel.setBackground(new Color(240, 240, 240));
        
        registerButton = new JButton("Register");
        registerButton.setFont(new Font("Arial", Font.BOLD, 12));
        registerButton.setBackground(new Color(70, 130, 180));
        registerButton.setForeground(Color.WHITE);
        registerButton.setPreferredSize(new Dimension(100, 35));
        registerButton.addActionListener(e -> handleRegistration());
        
        cancelButton = new JButton("Cancel");
        cancelButton.setFont(new Font("Arial", Font.BOLD, 12));
        cancelButton.setBackground(new Color(100, 100, 100));
        cancelButton.setForeground(Color.WHITE);
        cancelButton.setPreferredSize(new Dimension(100, 35));
        cancelButton.addActionListener(e -> dispose());
        
        buttonPanel.add(registerButton);
        buttonPanel.add(cancelButton);
        
        mainPanel.add(titlePanel, BorderLayout.NORTH);
        mainPanel.add(formPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
        setVisible(true);
    }
    
    /**
     * Handles registration action.
     */
    private void handleRegistration() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        String confirmPassword = new String(confirmPasswordField.getPassword());
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();
        String role = (String) roleCombo.getSelectedItem();
        
        // Validation
        if (username.isEmpty() || password.isEmpty() || email.isEmpty() || phone.isEmpty()) {
            showMessage("All fields are required", Color.RED);
            return;
        }
        
        if (!password.equals(confirmPassword)) {
            showMessage("Passwords do not match", Color.RED);
            return;
        }
        
        try {
            // Check username availability
            if (!userService.isUsernameAvailable(username)) {
                showMessage("Username already taken", Color.RED);
                return;
            }
            
            // Register user
            userService.registerUser(username, password, email, phone, role);
            showMessage("Registration successful! Please login.", new Color(0, 128, 0));
            
            // Close dialog after delay
            Timer timer = new Timer(2000, e -> dispose());
            timer.setRepeats(false);
            timer.start();
            
        } catch (DatabaseException e) {
            showMessage("Registration error: " + e.getMessage(), Color.RED);
        }
    }
    
    /**
     * Shows message in the label.
     */
    private void showMessage(String message, Color color) {
        messageLabel.setText(message);
        messageLabel.setForeground(color);
    }
}
