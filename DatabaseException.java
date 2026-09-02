package com.canteen.exceptions;

/**
 * Custom exception for database-related errors.
 */
public class DatabaseException extends Exception {
    public DatabaseException(String message) {
        super(message);
    }
    
    public DatabaseException(String message, Throwable cause) {
        super(message, cause);
    }
}
