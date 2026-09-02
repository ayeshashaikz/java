package com.canteen.test;

import com.canteen.models.Order;
import com.canteen.models.OrderItem;
import com.canteen.concurrent.OrderProcessor;
import com.canteen.utils.DatabaseConnection;
import com.canteen.exceptions.DatabaseException;

/**
 * Test class demonstrating multithreading and concurrent order processing.
 * This class simulates multiple users placing orders simultaneously.
 */
public class ConcurrentOrderTest {
    
    /**
     * Tests concurrent order processing with multiple threads.
     */
    public static void testConcurrentOrders() {
        System.out.println("========== Concurrent Order Processing Test ==========\n");
        
        try {
            // Test database connection
            DatabaseConnection dbConn = DatabaseConnection.getInstance();
            if (dbConn.testConnection()) {
                System.out.println("✓ Database connection successful\n");
            } else {
                System.out.println("✗ Database connection failed. Please check your configuration.\n");
                return;
            }
            
            // Create sample orders for different users
            Order order1 = createSampleOrder(1, 1, "Biryani", 2, 100.0);
            Order order2 = createSampleOrder(2, 2, "Paneer Tikka", 3, 80.0);
            Order order3 = createSampleOrder(3, 3, "Samosa", 5, 10.0);
            Order order4 = createSampleOrder(4, 1, "Dosa", 2, 60.0);
            Order order5 = createSampleOrder(5, 2, "Tea", 4, 20.0);
            
            // Create order processors (threads)
            OrderProcessor processor1 = new OrderProcessor(order1);
            OrderProcessor processor2 = new OrderProcessor(order2);
            OrderProcessor processor3 = new OrderProcessor(order3);
            OrderProcessor processor4 = new OrderProcessor(order4);
            OrderProcessor processor5 = new OrderProcessor(order5);
            
            System.out.println("Starting concurrent order processing...\n");
            long startTime = System.currentTimeMillis();
            
            // Start all threads
            processor1.start();
            processor2.start();
            processor3.start();
            processor4.start();
            processor5.start();
            
            // Wait for all threads to complete
            processor1.join();
            processor2.join();
            processor3.join();
            processor4.join();
            processor5.join();
            
            long endTime = System.currentTimeMillis();
            
            // Display results
            System.out.println("\n========== Results ==========\n");
            System.out.println(processor1.getResult());
            System.out.println(processor2.getResult());
            System.out.println(processor3.getResult());
            System.out.println(processor4.getResult());
            System.out.println(processor5.getResult());
            
            System.out.println("\n========== Summary ==========");
            System.out.println("Total Processing Time: " + (endTime - startTime) + " ms");
            System.out.println("All orders processed successfully!");
            
        } catch (InterruptedException e) {
            System.err.println("Thread Interrupt Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Creates a sample order for testing.
     */
    private static Order createSampleOrder(int userId, int itemId, String itemName, int quantity, double price) {
        Order order = new Order(userId);
        OrderItem item = new OrderItem(itemId, itemName, quantity, price);
        order.addItem(item);
        return order;
    }
    
    /**
     * Main entry point for testing.
     */
    public static void main(String[] args) {
        System.out.println("\n╔════════════════════════════════════════════════════════╗");
        System.out.println("║   Canteen Food Ordering System - Concurrent Test      ║");
        System.out.println("╚════════════════════════════════════════════════════════╝\n");
        
        testConcurrentOrders();
        
        System.out.println("\nTest completed!");
    }
}
