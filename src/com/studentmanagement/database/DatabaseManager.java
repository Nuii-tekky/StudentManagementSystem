package com.studentmanagement.database;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import com.studentmanagement.model.Student;


public class DatabaseManager {
    
    // Database connection constants
    private static final String DB_URL = "jdbc:postgresql://dpg-d2r2lm56ubrc73e51lj0-a.singapore-postgres.render.com/joblynk_o1o0";
    private static final String DB_USER = "joblynk_o1o0_user";
    private static final String DB_PASSWORD = "BB7YFqqpjtgOWZfRN6gAqJ7RQ5geLRws";
    
    private Connection connection;
    private static DatabaseManager instance;
    
    /**
     * Private constructor for Singleton pattern
     */
    private DatabaseManager() {
        initializeConnection();
    }
    
    /**
     * Get singleton instance of DatabaseManager
     * @return DatabaseManager instance
     */
    public static DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }
    
    /**
     * Initialize database connection and create table
     */
    private void initializeConnection() {
        try {
            // Load PostgreSQL JDBC driver
            Class.forName("org.postgresql.Driver");
            
            // Establish connection
            connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            System.out.println("Database connection established successfully!");
            
            // Create table if not exists
            createStudentsTable();
            
        } catch (ClassNotFoundException e) {
            System.err.println("PostgreSQL JDBC Driver not found: " + e.getMessage());
            throw new RuntimeException("Database driver not found", e);
        } catch (SQLException e) {
            System.err.println("Database connection failed: " + e.getMessage());
            throw new RuntimeException("Database connection failed", e);
        }
    }
    
    /**
     * Create students table if it doesn't exist
     */
    private void createStudentsTable() throws SQLException {
        String createTableSQL = """
            CREATE TABLE IF NOT EXISTS students (
                student_id SERIAL PRIMARY KEY,
                name VARCHAR(100) NOT NULL,
                email VARCHAR(100) UNIQUE NOT NULL,
                age INTEGER CHECK (age > 0 AND age < 120),
                course VARCHAR(100) NOT NULL,
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
            )
            """;
        
        try (PreparedStatement stmt = connection.prepareStatement(createTableSQL)) {
            stmt.execute();
            System.out.println("Students table ready!");
        }
    }
    
    /**
     * Add a new student to the database
     * @param student Student object to add
     * @return true if successful, false otherwise
     * @throws SQLException if database error occurs
     */
    public boolean addStudent(Student student) throws SQLException {
        String sql = "INSERT INTO students (name, email, age, course) VALUES (?, ?, ?, ?)";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, student.getName());
            stmt.setString(2, student.getEmail().toLowerCase());
            stmt.setInt(3, student.getAge());
            stmt.setString(4, student.getCourse());
            
            int result = stmt.executeUpdate();
            return result > 0;
        }
    }
    
    /**
     * Get all students from database
     * @return List of all students
     * @throws SQLException if database error occurs
     */
    public List<Student> getAllStudents() throws SQLException {
        List<Student> students = new ArrayList<>();
        String sql = "SELECT * FROM students ORDER BY student_id";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                Student student = new Student();
                student.setStudentId(rs.getInt("student_id"));
                student.setName(rs.getString("name"));
                student.setEmail(rs.getString("email"));
                student.setAge(rs.getInt("age"));
                student.setCourse(rs.getString("course"));
                student.setCreatedAt(rs.getTimestamp("created_at"));
                
                students.add(student);
            }
        }
        
        return students;
    }
    
    /**
     * Update an existing student
     * @param student Student object with updated information
     * @return true if successful, false otherwise
     * @throws SQLException if database error occurs
     */
    public boolean updateStudent(Student student) throws SQLException {
        String sql = "UPDATE students SET name = ?, email = ?, age = ?, course = ? WHERE student_id = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, student.getName());
            stmt.setString(2, student.getEmail().toLowerCase());
            stmt.setInt(3, student.getAge());
            stmt.setString(4, student.getCourse());
            stmt.setInt(5, student.getStudentId());
            
            int result = stmt.executeUpdate();
            return result > 0;
        }
    }
    
    /**
     * Delete a student by ID
     * @param studentId ID of student to delete
     * @return true if successful, false otherwise
     * @throws SQLException if database error occurs
     */
    public boolean deleteStudent(int studentId) throws SQLException {
        String sql = "DELETE FROM students WHERE student_id = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, studentId);
            
            int result = stmt.executeUpdate();
            return result > 0;
        }
    }
    
    /**
     * Search students by name, email, or course
     * @param searchTerm Term to search for
     * @return List of matching students
     * @throws SQLException if database error occurs
     */
    public List<Student> searchStudents(String searchTerm) throws SQLException {
        List<Student> students = new ArrayList<>();
        String sql = """
            SELECT * FROM students 
            WHERE LOWER(name) LIKE LOWER(?) 
               OR LOWER(email) LIKE LOWER(?) 
               OR LOWER(course) LIKE LOWER(?)
            ORDER BY student_id
            """;
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            String searchPattern = "%" + searchTerm + "%";
            stmt.setString(1, searchPattern);
            stmt.setString(2, searchPattern);
            stmt.setString(3, searchPattern);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Student student = new Student();
                    student.setStudentId(rs.getInt("student_id"));
                    student.setName(rs.getString("name"));
                    student.setEmail(rs.getString("email"));
                    student.setAge(rs.getInt("age"));
                    student.setCourse(rs.getString("course"));
                    student.setCreatedAt(rs.getTimestamp("created_at"));
                    
                    students.add(student);
                }
            }
        }
        
        return students;
    }
    
    /**
     * Check if database connection is active
     * @return true if connected, false otherwise
     */
    public boolean isConnected() {
        try {
            return connection != null && !connection.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }
    
    /**
     * Close database connection
     */
    public void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("Database connection closed successfully!");
            }
        } catch (SQLException e) {
            System.err.println("Error closing database connection: " + e.getMessage());
        }
    }
}