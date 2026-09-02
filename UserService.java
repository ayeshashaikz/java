package com.canteen.services;

import com.canteen.models.User;
import com.canteen.dao.UserDAO;
import com.canteen.exceptions.AuthenticationException;
import com.canteen.exceptions.DatabaseException;
import java.util.*;

/**
 * Service class for user-related operations.
 * Handles authentication, registration, and user management.
 */
public class UserService {
    private UserDAO userDAO;
    private static volatile UserService instance;
    
    private UserService() {
        this.userDAO = new UserDAO();
    }
    
    /**
     * Gets singleton instance of UserService.
     */
    public static UserService getInstance() {
        if (instance == null) {
            synchronized (UserService.class) {
                if (instance == null) {
                    instance = new UserService();
                }
            }
        }
        return instance;
    }
    
    /**
     * Registers a new user.
     * @param username The username
     * @param password The password
     * @param email The email address
     * @param phoneNumber The phone number
     * @param role The role (STUDENT, FACULTY, STAFF)
     * @return User ID if successful
     * @throws DatabaseException if registration fails
     */
    public int registerUser(String username, String password, String email, 
                           String phoneNumber, String role) throws DatabaseException {
        validateUserInput(username, password, email, phoneNumber);
        
        User user = new User(username, password, email, phoneNumber, role);
        return userDAO.registerUser(user);
    }
    
    /**
     * Authenticates a user with username and password.
     * @param username The username
     * @param password The password
     * @return User object if authentication successful
     * @throws AuthenticationException if authentication fails
     * @throws DatabaseException if database operation fails
     */
    public User authenticate(String username, String password) throws AuthenticationException, DatabaseException {
        if (username == null || username.trim().isEmpty() || 
            password == null || password.trim().isEmpty()) {
            throw new AuthenticationException("Username and password cannot be empty");
        }
        
        User user = userDAO.getUserByUsername(username);
        
        if (user == null) {
            throw new AuthenticationException("User not found");
        }
        
        if (!user.isActive()) {
            throw new AuthenticationException("User account is inactive");
        }
        
        if (!user.getPassword().equals(password)) {
            throw new AuthenticationException("Invalid password");
        }
        
        return user;
    }
    
    /**
     * Gets user by ID.
     * @param userId The user ID
     * @return User object if found
     * @throws DatabaseException if query fails
     */
    public User getUserById(int userId) throws DatabaseException {
        return userDAO.getUserById(userId);
    }
    
    /**
     * Gets all active users.
     * @return List of User objects
     * @throws DatabaseException if query fails
     */
    public List<User> getAllUsers() throws DatabaseException {
        return userDAO.getAllUsers();
    }
    
    /**
     * Updates user information.
     * @param user User object with updated data
     * @throws DatabaseException if update fails
     */
    public void updateUser(User user) throws DatabaseException {
        if (user.getUserId() <= 0) {
            throw new DatabaseException("Invalid user ID");
        }
        userDAO.updateUser(user);
    }
    
    /**
     * Deactivates a user account.
     * @param userId The user ID
     * @throws DatabaseException if operation fails
     */
    public void deactivateUser(int userId) throws DatabaseException {
        User user = getUserById(userId);
        if (user != null) {
            user.setActive(false);
            updateUser(user);
        }
    }
    
    /**
     * Updates user's wallet balance.
     * @param userId The user ID
     * @param amount The amount to add/subtract (negative to deduct)
     * @throws DatabaseException if update fails
     */
    public synchronized void updateWalletBalance(int userId, double amount) throws DatabaseException {
        User user = getUserById(userId);
        if (user != null) {
            double newBalance = user.getWalletBalance() + amount;
            if (newBalance < 0) {
                throw new DatabaseException("Insufficient wallet balance");
            }
            userDAO.updateWalletBalance(userId, newBalance);
        }
    }
    
    /**
     * Checks if username is available.
     * @param username The username to check
     * @return true if available, false otherwise
     * @throws DatabaseException if query fails
     */
    public boolean isUsernameAvailable(String username) throws DatabaseException {
        User user = userDAO.getUserByUsername(username);
        return user == null;
    }
    
    /**
     * Validates user input.
     * @param username The username
     * @param password The password
     * @param email The email
     * @param phoneNumber The phone number
     * @throws DatabaseException if validation fails
     */
    private void validateUserInput(String username, String password, String email, String phoneNumber) throws DatabaseException {
        if (username == null || username.trim().length() < 3) {
            throw new DatabaseException("Username must be at least 3 characters");
        }
        
        if (password == null || password.length() < 6) {
            throw new DatabaseException("Password must be at least 6 characters");
        }
        
        if (email == null || !email.contains("@")) {
            throw new DatabaseException("Invalid email address");
        }
        
        if (phoneNumber == null || phoneNumber.length() < 10) {
            throw new DatabaseException("Invalid phone number");
        }
    }
}
