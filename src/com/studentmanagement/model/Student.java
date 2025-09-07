package com.studentmanagement.model;

import java.sql.Timestamp;

public class Student {
    
    // Private fields (encapsulation)
    private int studentId;
    private String name;
    private String email;
    private int age;
    private String course;
    private Timestamp createdAt;
    
    /**
     * Default constructor
     */
    public Student() {
    }
    
    /**
     * Constructor with all fields except ID and timestamp (for new students)
     * @param name Student's name
     * @param email Student's email
     * @param age Student's age
     * @param course Student's course
     */
    public Student(String name, String email, int age, String course) {
        this.name = name;
        this.email = email;
        this.age = age;
        this.course = course;
    }
    
    /**
     * Constructor with all fields
     * @param studentId Student's ID
     * @param name Student's name
     * @param email Student's email
     * @param age Student's age
     * @param course Student's course
     * @param createdAt Creation timestamp
     */
    public Student(int studentId, String name, String email, int age, String course, Timestamp createdAt) {
        this.studentId = studentId;
        this.name = name;
        this.email = email;
        this.age = age;
        this.course = course;
        this.createdAt = createdAt;
    }
    
    // Getter and Setter methods (Encapsulation)
    
    /**
     * Get student ID
     * @return student ID
     */
    public int getStudentId() {
        return studentId;
    }
    
 
    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }
    
   
    public String getName() {
        return name;
    }
    
    /**
     * Set student name
     * @param name student name to set
     */
    public void setName(String name) {
        this.name = name != null ? name.trim() : null;
    }
    
    /**
     * Get student email
     * @return student email
     */
    public String getEmail() {
        return email;
    }
    
    /**
     * Set student email
     * @param email student email to set
     */
    public void setEmail(String email) {
        this.email = email != null ? email.trim().toLowerCase() : null;
    }
    
    /**
     * Get student age
     * @return student age
     */
    public int getAge() {
        return age;
    }
    
    /**
     * Set student age
     * @param age student age to set
     */
    public void setAge(int age) {
        this.age = age;
    }
    
    /**
     * Get student course
     * @return student course
     */
    public String getCourse() {
        return course;
    }
    
    /**
     * Set student course
     * @param course student course to set
     */
    public void setCourse(String course) {
        this.course = course != null ? course.trim() : null;
    }
    
    /**
     * Get creation timestamp
     * @return creation timestamp
     */
    public Timestamp getCreatedAt() {
        return createdAt;
    }
    
    /**
     * Set creation timestamp
     * @param createdAt creation timestamp to set
     */
    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }
    
    /**
     * Validate student data
     * @return true if valid, false otherwise
     */
    public boolean isValid() {
        return name != null && !name.trim().isEmpty() &&
               email != null && !email.trim().isEmpty() && email.contains("@") &&
               age > 0 && age < 120 &&
               course != null && !course.trim().isEmpty();
    }
    
    /**
     * Get validation error message
     * @return error message if invalid, null if valid
     */
    public String getValidationError() {
        if (name == null || name.trim().isEmpty()) {
            return "Name is required";
        }
        if (email == null || email.trim().isEmpty()) {
            return "Email is required";
        }
        if (!email.contains("@")) {
            return "Please enter a valid email address";
        }
        if (age <= 0 || age >= 120) {
            return "Age must be between 1 and 119";
        }
        if (course == null || course.trim().isEmpty()) {
            return "Course is required";
        }
        return null; // No errors
    }
    
    /**
     * String representation of the student object
     * @return formatted string with student information
     */
    @Override
    public String toString() {
        return String.format("Student{id=%d, name='%s', email='%s', age=%d, course='%s', createdAt=%s}",
                studentId, name, email, age, course, createdAt);
    }
    
    /**
     * Check if two students are equal (based on email)
     * @param obj object to compare
     * @return true if equal, false otherwise
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        
        Student student = (Student) obj;
        return email != null ? email.equals(student.email) : student.email == null;
    }
    
    /**
     * Generate hash code based on email
     * @return hash code
     */
    @Override
    public int hashCode() {
        return email != null ? email.hashCode() : 0;
    }
}