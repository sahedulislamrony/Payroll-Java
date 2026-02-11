package com.university.payroll.ui;

import com.university.payroll.dao.PayrollDAO;

import javax.swing.*;
import java.awt.*;

public class ProcessSalaryPanel extends JPanel {
    private JComboBox<String> cmbMonth;
    private JTextField txtYear;
    private PayrollDAO payrollDAO;

    private static final String[] MONTHS = {
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December"
    };

    public ProcessSalaryPanel() {
        payrollDAO = new PayrollDAO();
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        gbc.gridx = 0; gbc.gridy = 0;
        add(new JLabel("Month:"), gbc);
        
        gbc.gridx = 1;
        cmbMonth = new JComboBox<>(MONTHS);
        add(cmbMonth, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        add(new JLabel("Year:"), gbc);
        
        gbc.gridx = 1;
        txtYear = new JTextField(10);
        txtYear.setText(String.valueOf(java.util.Calendar.getInstance().get(java.util.Calendar.YEAR)));
        add(txtYear, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        JButton btnProcess = new JButton("Process Salary");
        add(btnProcess, gbc);

        btnProcess.addActionListener(e -> processSalary());
    }

    private void processSalary() {
        try {
            int month = cmbMonth.getSelectedIndex() + 1; // 0-indexed to 1-indexed
            int year = Integer.parseInt(txtYear.getText());

            payrollDAO.processPayroll(month, year);
            JOptionPane.showMessageDialog(this, "Payroll Processed Successfully!");
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid number for Year.", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
