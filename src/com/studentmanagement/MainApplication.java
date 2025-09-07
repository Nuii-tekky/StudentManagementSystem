package com.studentmanagement;

import javax.swing.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import com.studentmanagement.gui.StudentManagementGUI;

/**
 * Main Application class - Entry point for the Student Management System
 * This class initializes the application and handles startup/shutdown procedures
 * 
 * @author Student
 * @version 1.0
 */
public class MainApplication {
    
    /**
     * Main method - Application entry point
     * @param args Command line arguments
     */
    public static void main(String[] args) {
        // Print application startup information
        printStartupInfo();
        
        // Run the GUI application in the Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            try {
                // Create and display the main GUI
                StudentManagementGUI mainGUI = new StudentManagementGUI();
                
                // Add window listener for cleanup on close
                mainGUI.addWindowListener(new WindowAdapter() {
                    @Override
                    public void windowClosing(WindowEvent e) {
                        handleApplicationShutdown(mainGUI);
                    }
                });
                
                // Add shutdown hook for cleanup
                Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                    System.out.println("Application shutdown hook executed.");
                    mainGUI.cleanup();
                }));
                
                // Make the GUI visible
                mainGUI.setVisible(true);
                
                System.out.println("Student Management System started successfully!");
                
            } catch (Exception e) {
                // Handle any startup errors
                handleStartupError(e);
            }
        });
    }
    
    /**
     * Print application startup information
     */
    private static void printStartupInfo() {
        System.out.println("================================================");
        System.out.println("    Student Management System v1.0");
        System.out.println("    Java Swing GUI with PostgreSQL Database");
    }
    
    
    /**
     * Handle application shutdown procedures
     * @param mainGUI The main GUI instance
     */
    private static void handleApplicationShutdown(StudentManagementGUI mainGUI) {
        System.out.println("Shutting down Student Management System...");
        
        // Show confirmation dialog
        int choice = JOptionPane.showConfirmDialog(
            mainGUI,
            "Are you sure you want to exit the Student Management System?",
            "Confirm Exit",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE
        );
        
        if (choice == JOptionPane.YES_OPTION) {
            // Cleanup resources
            mainGUI.cleanup();
            
            System.out.println("Application shutdown completed successfully.");
            System.out.println("Thank you for using Student Management System!");
            
            // Exit the application
            System.exit(0);
        } else {
            // User cancelled, do nothing (window stays open)
            System.out.println("Shutdown cancelled by user.");
        }
    }
    
    /**
     * Handle startup errors
     * @param e The exception that occurred during startup
     */
    private static void handleStartupError(Exception e) {
        System.err.println("ERROR: Failed to start Student Management System!");
        System.err.println("Error details: " + e.getMessage());
        e.printStackTrace();
        
        // Show error dialog to user
        String errorMessage = """
                              Failed to start the application!
                              
                              Error: """ + e.getMessage() + "\n\n" +
                             "Please check:\n" +
                             "1. Java version (requires Java 8+)\n" +
                             "2. PostgreSQL JDBC driver is in classpath\n" +
                             "3. Internet connection for database access\n\n" +
                             "Contact support if the problem persists.";
        
        JOptionPane.showMessageDialog(
            null,
            errorMessage,
            "Startup Error",
            JOptionPane.ERROR_MESSAGE
        );
        
        // Exit with error code
        System.exit(1);
    }
    
    /**
     * Display application information
     */
    public static void showAboutInfo() {
        String aboutMessage = """
            Student Management System v1.0 designed and built by JOHN UDO EKONG 22/SC/CO/1259
            
            A comprehensive Java Swing application for managing student records
            with PostgreSQL database integration.
            
            Features:
            • Add, Update, Delete student records
            • Search functionality across all fields
            • Data validation and error handling
            • Professional GUI with modern design
            • Database connection management
           
            
            Developed as part of Java GUI programming course.
            """;
        
        JOptionPane.showMessageDialog(
            null,
            aboutMessage,
            "About Student Management System",
            JOptionPane.INFORMATION_MESSAGE
        );
    }
    
    /**
     * Check system requirements
     * @return true if requirements are met, false otherwise
     */
    public static boolean checkSystemRequirements() {
        try {
            // Check Java version
            String javaVersion = System.getProperty("java.version");
            System.out.println("Checking Java version: " + javaVersion);
            
            // Check if PostgreSQL driver is available
            Class.forName("org.postgresql.Driver");
            System.out.println("PostgreSQL JDBC driver found.");
            
            return true;
            
        } catch (ClassNotFoundException e) {
            System.err.println("ERROR: PostgreSQL JDBC driver not found!");
            System.err.println("Please add postgresql-42.x.x.jar to your classpath.");
            return false;
        } catch (Exception e) {
            System.err.println("ERROR: System requirements check failed: " + e.getMessage());
            return false;
        }
    }
}