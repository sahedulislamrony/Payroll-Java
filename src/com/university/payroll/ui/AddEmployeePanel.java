package com.university.payroll.ui;

import com.university.payroll.dao.EmployeeDAO;
import com.university.payroll.model.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.HashMap;
import java.util.Map;

public class AddEmployeePanel extends JPanel {
    private JTextField txtId, txtName, txtAge, txtPhone, txtEmail, txtDesignation, txtBasicSalary;
    private JTextField txtDepartment, txtFaculty; // For Teacher
    private JComboBox<String> cmbType;
    private JPanel dynamicPanel;
    private EmployeeDAO employeeDAO;

    public AddEmployeePanel() {
        employeeDAO = new EmployeeDAO();
        setLayout(new BorderLayout());

        // Use 0 rows to allow dynamic addition of components
        JPanel formPanel = new JPanel(new GridLayout(0, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        formPanel.add(new JLabel("Employee Type:"));
        cmbType = new JComboBox<>(new String[]{"Teacher", "Officer", "Staff"});
        formPanel.add(cmbType);

        formPanel.add(new JLabel("Employee ID:"));
        txtId = new JTextField();
        formPanel.add(txtId);

        formPanel.add(new JLabel("Name:"));
        txtName = new JTextField();
        txtName.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyTyped(java.awt.event.KeyEvent evt) {
                char c = evt.getKeyChar();
                if (Character.isDigit(c)) {
                    evt.consume();
                }
            }
        });
        formPanel.add(txtName);

        formPanel.add(new JLabel("Age:"));
        txtAge = new JTextField();
        txtAge.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyTyped(java.awt.event.KeyEvent evt) {
                char c = evt.getKeyChar();
                if (!Character.isDigit(c) && c != java.awt.event.KeyEvent.VK_BACK_SPACE) {
                    evt.consume();
                }
            }
        });
        formPanel.add(txtAge);

        formPanel.add(new JLabel("Phone:"));
        txtPhone = new JTextField();
        txtPhone.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyTyped(java.awt.event.KeyEvent evt) {
                char c = evt.getKeyChar();
                if (!Character.isDigit(c) && c != java.awt.event.KeyEvent.VK_BACK_SPACE) {
                    evt.consume();
                }
            }
        });
        formPanel.add(txtPhone);

        formPanel.add(new JLabel("Email:"));
        txtEmail = new JTextField();
        formPanel.add(txtEmail);

        formPanel.add(new JLabel("Designation:"));
        txtDesignation = new JTextField();
        txtDesignation.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyTyped(java.awt.event.KeyEvent evt) {
                char c = evt.getKeyChar();
                if (Character.isDigit(c)) {
                    evt.consume();
                }
            }
        });
        formPanel.add(txtDesignation);

        formPanel.add(new JLabel("Basic Salary:"));
        txtBasicSalary = new JTextField();
        txtBasicSalary.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyTyped(java.awt.event.KeyEvent evt) {
                char c = evt.getKeyChar();
                if (!Character.isDigit(c) && c != '.' && c != java.awt.event.KeyEvent.VK_BACK_SPACE) {
                    evt.consume();
                }
                // Only allow one decimal point
                if (c == '.' && txtBasicSalary.getText().contains(".")) {
                    evt.consume();
                }
            }
        });
        formPanel.add(txtBasicSalary);
        
        // Define labels and fields for Teacher specific info
        JLabel lblDepartment = new JLabel("Department:");
        txtDepartment = new JTextField();
        txtDepartment.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyTyped(java.awt.event.KeyEvent evt) {
                char c = evt.getKeyChar();
                if (Character.isDigit(c)) {
                    evt.consume();
                }
            }
        });

        JLabel lblFaculty = new JLabel("Faculty:");
        txtFaculty = new JTextField();
        txtFaculty.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyTyped(java.awt.event.KeyEvent evt) {
                char c = evt.getKeyChar();
                if (Character.isDigit(c)) {
                    evt.consume();
                }
            }
        });
        
        // Add them to the form panel
        formPanel.add(lblDepartment);
        formPanel.add(txtDepartment);
        formPanel.add(lblFaculty);
        formPanel.add(txtFaculty);
        
        JButton btnAdd = new JButton("Add Employee");
        btnAdd.addActionListener(e -> addEmployee());
        
        add(new JScrollPane(formPanel), BorderLayout.CENTER);
        add(btnAdd, BorderLayout.SOUTH);

        // Initial state
        cmbType.setSelectedIndex(0); // Select Teacher to show fields initially
        
        cmbType.addActionListener(e -> {
            String type = (String) cmbType.getSelectedItem();
            boolean isTeacher = "Teacher".equals(type);
            
            lblDepartment.setVisible(isTeacher);
            txtDepartment.setVisible(isTeacher);
            lblFaculty.setVisible(isTeacher);
            txtFaculty.setVisible(isTeacher);
            
            if(!isTeacher) {
                txtDepartment.setText("");
                txtFaculty.setText("");
            }
        });
    }

    private void addEmployee() {
        try {
            String type = (String) cmbType.getSelectedItem();
            String id = txtId.getText();
            String name = txtName.getText();
            String ageStr = txtAge.getText();
            String phone = txtPhone.getText();
            String email = txtEmail.getText();
            String designation = txtDesignation.getText();
            String salaryStr = txtBasicSalary.getText();

            // Simple validations
            if (id.isEmpty() || name.isEmpty() || ageStr.isEmpty() || phone.isEmpty() || email.isEmpty() || designation.isEmpty() || salaryStr.isEmpty()) {
                JOptionPane.showMessageDialog(this, "All fields must be filled.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Email Regex Validation
            if (!email.matches("^[\\w-\\.]+@([\\w-]+\\.)+[\\w-]{2,4}$")) {
                JOptionPane.showMessageDialog(this, "Invalid Email format.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            int age = Integer.parseInt(ageStr);
            double basicSalary = Double.parseDouble(salaryStr);

            Employee employee = null;
            if ("Teacher".equals(type)) {
                String dept = txtDepartment.getText();
                String faculty = txtFaculty.getText();
                if (dept.isEmpty() || faculty.isEmpty()) {
                     JOptionPane.showMessageDialog(this, "Department and Faculty are required for Teachers.", "Error", JOptionPane.ERROR_MESSAGE);
                     return;
                }
                employee = new Teacher(id, name, age, phone, email, designation, basicSalary, dept, faculty);
            } else if ("Officer".equals(type)) {
                employee = new Officer(id, name, age, phone, email, designation, basicSalary);
            } else if ("Staff".equals(type)) {
                employee = new Staff(id, name, age, phone, email, designation, basicSalary);
            }

            if (employee != null) {
                // Default allowances/deductions removed as per requirement.


                employeeDAO.addEmployee(employee);
                JOptionPane.showMessageDialog(this, "Employee Added Successfully!");
                clearFields();
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid number format for Age or Salary.", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error adding employee: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private void clearFields() {
        txtId.setText("");
        txtName.setText("");
        txtAge.setText("");
        txtPhone.setText("");
        txtEmail.setText("");
        txtDesignation.setText("");
        txtBasicSalary.setText("");
        txtDepartment.setText("");
        txtFaculty.setText("");
    }
}
