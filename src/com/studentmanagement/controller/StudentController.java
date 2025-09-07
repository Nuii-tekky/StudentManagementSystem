package com.studentmanagement.controller;

import java.sql.SQLException;
import java.util.List;

import com.studentmanagement.database.DatabaseManager;
import com.studentmanagement.model.Student;

/**
 * StudentController handles business logic and communication between GUI and Database
 * This class implements the Controller pattern (MVC Architecture)
 * 
 * @author Student
 * @version 1.0
 */
public class StudentController {
    
    private final DatabaseManager databaseManager;
    
    /**
     * Constructor - Initialize database manager
     */
    public StudentController() {
        this.databaseManager = DatabaseManager.getInstance();
    }
    
    /**
     * Add a new student
     * @param student Student object to add
     * @return true if successful, false otherwise
     * @throws SQLException if database error occurs
     */
    public boolean addStudent(Student student) throws SQLException {
        // Business logic validation
        if (student == null) {
            throw new IllegalArgumentException("Student cannot be null");
        }
        
        if (!student.isValid()) {
            throw new IllegalArgumentException("Student data is invalid: " + student.getValidationError());
        }
        
        // Additional business rules can be added here
        // For example: check for duplicate email, validate course codes, etc.
        
        return databaseManager.addStudent(student);
    }
    
    /**
     * Get all students from database
     * @return List of all students
     * @throws SQLException if database error occurs
     */
    public List<Student> getAllStudents() throws SQLException {
        return databaseManager.getAllStudents();
    }
    
    /**
     * Update an existing student
     * @param student Student object with updated information
     * @return true if successful, false otherwise
     * @throws SQLException if database error occurs
     */
    public boolean updateStudent(Student student) throws SQLException {
        // Business logic validation
        if (student == null) {
            throw new IllegalArgumentException("Student cannot be null");
        }
        
        if (student.getStudentId() <= 0) {
            throw new IllegalArgumentException("Invalid student ID for update");
        }
        
        if (!student.isValid()) {
            throw new IllegalArgumentException("Student data is invalid: " + student.getValidationError());
        }
        
        return databaseManager.updateStudent(student);
    }
    
    /**
     * Delete a student by ID
     * @param studentId ID of student to delete
     * @return true if successful, false otherwise
     * @throws SQLException if database error occurs
     */
    public boolean deleteStudent(int studentId) throws SQLException {
        // Business logic validation
        if (studentId <= 0) {
            throw new IllegalArgumentException("Invalid student ID for deletion");
        }
        
        // Additional business rules can be added here
        // For example: check if student has enrolled courses, etc.
        
        return databaseManager.deleteStudent(studentId);
    }
    
    /**
     * Search students by term
     * @param searchTerm Term to search for
     * @return List of matching students
     * @throws SQLException if database error occurs
     */
    public List<Student> searchStudents(String searchTerm) throws SQLException {
        // Business logic validation
        if (searchTerm == null || searchTerm.trim().isEmpty()) {
            return getAllStudents(); // Return all students if search term is empty
        }
        
        // Clean search term
        searchTerm = searchTerm.trim();
        
        // Additional business rules can be added here
        // For example: minimum search length, special character handling, etc.
        if (searchTerm.length() < 2) {
            throw new IllegalArgumentException("Search term must be at least 2 characters long");
        }
        
        return databaseManager.searchStudents(searchTerm);
    }
    
    /**
     * Get student count
     * @return total number of students
     * @throws SQLException if database error occurs
     */
    public int getStudentCount() throws SQLException {
        List<Student> students = getAllStudents();
        return students.size();
    }
    
    /**
     * Check if email is unique (business logic)
     * @param email Email to check
     * @param excludeStudentId Student ID to exclude from check (for updates)
     * @return true if email is unique, false otherwise
     * @throws SQLException if database error occurs
     */
    public boolean isEmailUnique(String email, int excludeStudentId) throws SQLException {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        
        List<Student> allStudents = getAllStudents();
        
        for (Student student : allStudents) {
            if (student.getStudentId() != excludeStudentId && 
                student.getEmail().equalsIgnoreCase(email.trim())) {
                return false; // Email already exists
            }
        }
        
        return true; // Email is unique
    }
    
    /**
     * Get students by course
     * @param course Course name to filter by
     * @return List of students in the specified course
     * @throws SQLException if database error occurs
     */
    public List<Student> getStudentsByCourse(String course) throws SQLException {
        if (course == null || course.trim().isEmpty()) {
            throw new IllegalArgumentException("Course cannot be empty");
        }
        
        return databaseManager.searchStudents(course);
    }
    
    /**
     * Get students by age range
     * @param minAge Minimum age
     * @param maxAge Maximum age
     * @return List of students in the specified age range
     * @throws SQLException if database error occurs
     */
    public List<Student> getStudentsByAgeRange(int minAge, int maxAge) throws SQLException {
        if (minAge < 0 || maxAge < 0 || minAge > maxAge) {
            throw new IllegalArgumentException("Invalid age range");
        }
        
        List<Student> allStudents = getAllStudents();
        return allStudents.stream()
                .filter(student -> student.getAge() >= minAge && student.getAge() <= maxAge)
                .toList();
    }
    
    /**
     * Validate student business rules
     * @param student Student to validate
     * @return true if valid according to business rules
     */
    public boolean validateStudentBusinessRules(Student student) {
        if (student == null) {
            return false;
        }
        
        // Basic validation
        if (!student.isValid()) {
            return false;
        }
        
        // Business-specific validation rules
        // Example: Age must be at least 16 for certain courses
        if (student.getCourse().toLowerCase().contains("advanced") && student.getAge() < 18) {
            return false;
        }
        
        // Example: Email must be from educational domain for students
        // (This is just an example - you can modify based on requirements)
        
        return true;
    }
    
    /**
     * Get business validation error message
     * @param student Student to validate
     * @return error message if validation fails, null if valid
     */
    public String getBusinessValidationError(Student student) {
        if (student == null) {
            return "Student cannot be null";
        }
        
        // Check basic validation first
        String basicError = student.getValidationError();
        if (basicError != null) {
            return basicError;
        }
        
        // Business-specific validation
        if (student.getCourse().toLowerCase().contains("advanced") && student.getAge() < 18) {
            return "Advanced courses require students to be at least 18 years old";
        }
        
        // Add more business rules as needed
        
        return null; // No business validation errors
    }
    
    /**
     * Check database connection status
     * @return true if connected, false otherwise
     */
    public boolean isDatabaseConnected() {
        return databaseManager.isConnected();
    }
    
    /**
     * Cleanup resources
     */
    public void cleanup() {
        if (databaseManager != null) {
            databaseManager.closeConnection();
        }
    }
    
    /**
     * Get database manager instance (for advanced operations)
     * @return DatabaseManager instance
     */
    protected DatabaseManager getDatabaseManager() {
        return databaseManager;
    }
}