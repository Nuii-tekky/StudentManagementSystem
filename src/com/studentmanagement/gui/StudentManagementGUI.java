package com.studentmanagement.gui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import java.util.List;
import java.util.Vector;

import com.studentmanagement.model.Student;
import com.studentmanagement.controller.StudentController;

/**
 * Main GUI class for Student Management System
 * Clean and simple Swing interface without advanced styling
 * 
 * @author JOHN UDO EKONG 22/SC/CO/1259
 * @version 1.0
 */
public class StudentManagementGUI extends JFrame {
    
    // GUI Components
    private JTextField txtStudentId, txtName, txtEmail, txtAge, txtCourse, txtSearch;
    private JTable studentTable;
    private DefaultTableModel tableModel;
    private JButton btnAdd, btnUpdate, btnDelete, btnClear, btnSearch, btnRefresh;
    
    // Controller for business logic
    private final StudentController controller;
    
    /**
     * Constructor - Initialize GUI and controller
     */
    public StudentManagementGUI() {
        this.controller = new StudentController();
        initializeGUI();
        loadStudentData();
    }
    
    /**
     * Initialize all GUI components and layout
     */
    private void initializeGUI() {
        // Frame properties
        setTitle("Student Management System : JOHN UDO EKONG 22/SC/CO/1259");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        
        // Create and add panels
        add(createInputPanel(), BorderLayout.NORTH);
        add(createTablePanel(), BorderLayout.CENTER);
        add(createButtonPanel(), BorderLayout.SOUTH);
        
        // Frame settings
        setSize(800, 600);
        setLocationRelativeTo(null);
        setResizable(true);
    }
    
    /**
     * Create input panel for student data entry
     */
    private JPanel createInputPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Student Information"));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        
        // Row 1: Student ID and Name
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Student ID:"), gbc);
        gbc.gridx = 1;
        txtStudentId = new JTextField(15);
        txtStudentId.setEditable(false);
        txtStudentId.setBackground(Color.LIGHT_GRAY);
        panel.add(txtStudentId, gbc);
        
        gbc.gridx = 2;
        panel.add(new JLabel("Name:"), gbc);
        gbc.gridx = 3;
        txtName = new JTextField(20);
        panel.add(txtName, gbc);
        
        // Row 2: Email and Age
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1;
        txtEmail = new JTextField(20);
        panel.add(txtEmail, gbc);
        
        gbc.gridx = 2;
        panel.add(new JLabel("Age:"), gbc);
        gbc.gridx = 3;
        txtAge = new JTextField(10);
        panel.add(txtAge, gbc);
        
        // Row 3: Course
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("Course:"), gbc);
        gbc.gridx = 1;
        txtCourse = new JTextField(20);
        panel.add(txtCourse, gbc);
        
        // Row 4: Search
        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(new JLabel("Search:"), gbc);
        gbc.gridx = 1;
        txtSearch = new JTextField(15);
        panel.add(txtSearch, gbc);
        gbc.gridx = 2;
        btnSearch = new JButton("Search");
        btnSearch.addActionListener(new SearchActionListener());
        panel.add(btnSearch, gbc);
        
        return panel;
    }
    
    /**
     * Create table panel to display student records
     */
    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Student Records"));
        
        // Create table model
        String[] columnNames = {"ID", "Name", "Email", "Age", "Course", "Created At"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            public boolean isCellEditable(int row, int column) {
                return false; // Make table read-only
            }
        };
        
        // Create and configure table
        studentTable = new JTable(tableModel);
        studentTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // Add selection listener
        studentTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadSelectedRowData();
            }
        });
        
        // Add scroll pane
        JScrollPane scrollPane = new JScrollPane(studentTable);
        scrollPane.setPreferredSize(new Dimension(750, 300));
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    /**
     * Create button panel for CRUD operations
     */
    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout());
        
        // Create buttons
        btnAdd = new JButton("Add Student");
        btnUpdate = new JButton("Update Student");
        btnDelete = new JButton("Delete Student");
        btnClear = new JButton("Clear Fields");
        btnRefresh = new JButton("Refresh Table");
        
        // Add action listeners
        btnAdd.addActionListener(new AddActionListener());
        btnUpdate.addActionListener(new UpdateActionListener());
        btnDelete.addActionListener(new DeleteActionListener());
        btnClear.addActionListener(e -> clearFields());
        btnRefresh.addActionListener(e -> loadStudentData());
        
        // Add buttons to panel
        panel.add(btnAdd);
        panel.add(btnUpdate);
        panel.add(btnDelete);
        panel.add(btnClear);
        panel.add(btnRefresh);
        
        return panel;
    }
    
    /**
     * Load all student data into the table
     */
    public void loadStudentData() {
        try {
            List<Student> students = controller.getAllStudents();
            updateTable(students);
        } catch (SQLException e) {
            showErrorMessage("Error loading student data: " + e.getMessage());
        }
    }
    
    /**
     * Update table with student data
     */
    private void updateTable(List<Student> students) {
        tableModel.setRowCount(0); // Clear existing data
        
        for (Student student : students) {
            Vector<Object> row = new Vector<>();
            row.add(student.getStudentId());
            row.add(student.getName());
            row.add(student.getEmail());
            row.add(student.getAge());
            row.add(student.getCourse());
            row.add(student.getCreatedAt());
            tableModel.addRow(row);
        }
    }
    
    /**
     * Load selected row data into input fields
     */
    private void loadSelectedRowData() {
        int selectedRow = studentTable.getSelectedRow();
        if (selectedRow >= 0) {
            txtStudentId.setText(tableModel.getValueAt(selectedRow, 0).toString());
            txtName.setText(tableModel.getValueAt(selectedRow, 1).toString());
            txtEmail.setText(tableModel.getValueAt(selectedRow, 2).toString());
            txtAge.setText(tableModel.getValueAt(selectedRow, 3).toString());
            txtCourse.setText(tableModel.getValueAt(selectedRow, 4).toString());
        }
    }
    
    /**
     * Clear all input fields
     */
    private void clearFields() {
        txtStudentId.setText("");
        txtName.setText("");
        txtEmail.setText("");
        txtAge.setText("");
        txtCourse.setText("");
        txtSearch.setText("");
        studentTable.clearSelection();
    }
    
    /**
     * Create student object from input fields
     */
    private Student createStudentFromInput() throws NumberFormatException {
        Student student = new Student();
        
        if (!txtStudentId.getText().trim().isEmpty()) {
            student.setStudentId(Integer.parseInt(txtStudentId.getText().trim()));
        }
        
        student.setName(txtName.getText().trim());
        student.setEmail(txtEmail.getText().trim());
        student.setAge(Integer.parseInt(txtAge.getText().trim()));
        student.setCourse(txtCourse.getText().trim());
        
        return student;
    }
    
    /**
     * Show success message
     */
    private void showSuccessMessage(String message) {
        JOptionPane.showMessageDialog(this, message, "Success", JOptionPane.INFORMATION_MESSAGE);
    }
    
    /**
     * Show error message
     */
    private void showErrorMessage(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
    
    /**
     * Show warning message
     */
    private void showWarningMessage(String message) {
        JOptionPane.showMessageDialog(this, message, "Warning", JOptionPane.WARNING_MESSAGE);
    }
    
    // Action Listeners for buttons
    
    /**
     * Add button action listener
     */
    private class AddActionListener implements ActionListener {
        public void actionPerformed(ActionEvent e) {
            try {
                Student student = createStudentFromInput();
                
                // Validate student data
                if (!student.isValid()) {
                    showWarningMessage(student.getValidationError());
                    return;
                }
                
                // Add student through controller
                boolean success = controller.addStudent(student);
                
                if (success) {
                    showSuccessMessage("Student added successfully!");
                    clearFields();
                    loadStudentData();
                } else {
                    showErrorMessage("Failed to add student!");
                }
                
            } catch (NumberFormatException ex) {
                showWarningMessage("Please enter a valid age!");
            } catch (SQLException ex) {
                if (ex.getMessage().contains("duplicate key")) {
                    showWarningMessage("Email already exists! Please use a different email.");
                } else {
                    showErrorMessage("Database error: " + ex.getMessage());
                }
            } catch (Exception ex) {
                showErrorMessage("Unexpected error: " + ex.getMessage());
            }
        }
    }
    
    /**
     * Update button action listener
     */
    private class UpdateActionListener implements ActionListener {
        public void actionPerformed(ActionEvent e) {
            if (txtStudentId.getText().trim().isEmpty()) {
                showWarningMessage("Please select a student to update!");
                return;
            }
            
            try {
                Student student = createStudentFromInput();
                
                // Validate student data
                if (!student.isValid()) {
                    showWarningMessage(student.getValidationError());
                    return;
                }
                
                // Update student through controller
                boolean success = controller.updateStudent(student);
                
                if (success) {
                    showSuccessMessage("Student updated successfully!");
                    clearFields();
                    loadStudentData();
                } else {
                    showErrorMessage("Failed to update student!");
                }
                
            } catch (NumberFormatException ex) {
                showWarningMessage("Please enter a valid age!");
            } catch (SQLException ex) {
                if (ex.getMessage().contains("duplicate key")) {
                    showWarningMessage("Email already exists! Please use a different email.");
                } else {
                    showErrorMessage("Database error: " + ex.getMessage());
                }
            } catch (Exception ex) {
                showErrorMessage("Unexpected error: " + ex.getMessage());
            }
        }
    }
    
    /**
     * Delete button action listener
     */
    private class DeleteActionListener implements ActionListener {
        public void actionPerformed(ActionEvent e) {
            if (txtStudentId.getText().trim().isEmpty()) {
                showWarningMessage("Please select a student to delete!");
                return;
            }
            
            int confirm = JOptionPane.showConfirmDialog(
                StudentManagementGUI.this,
                "Are you sure you want to delete this student?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
            );
            
            if (confirm == JOptionPane.YES_OPTION) {
                try {
                    int studentId = Integer.parseInt(txtStudentId.getText().trim());
                    
                    // Delete student through controller
                    boolean success = controller.deleteStudent(studentId);
                    
                    if (success) {
                        showSuccessMessage("Student deleted successfully!");
                        clearFields();
                        loadStudentData();
                    } else {
                        showErrorMessage("Failed to delete student!");
                    }
                    
                } catch (SQLException ex) {
                    showErrorMessage("Database error: " + ex.getMessage());
                } catch (Exception ex) {
                    showErrorMessage("Unexpected error: " + ex.getMessage());
                }
            }
        }
    }
    
    /**
     * Search button action listener
     */
    private class SearchActionListener implements ActionListener {
        public void actionPerformed(ActionEvent e) {
            String searchTerm = txtSearch.getText().trim();
            
            if (searchTerm.isEmpty()) {
                loadStudentData(); // Load all students if search is empty
                return;
            }
            
            try {
                List<Student> students = controller.searchStudents(searchTerm);
                updateTable(students);
                
                if (students.isEmpty()) {
                    showWarningMessage("No students found matching: " + searchTerm);
                }
                
            } catch (SQLException ex) {
                showErrorMessage("Search error: " + ex.getMessage());
            }
        }
    }
    
    /**
     * Clean up resources when window is closed
     */
    public void cleanup() {
        if (controller != null) {
            controller.cleanup();
        }
    }
}