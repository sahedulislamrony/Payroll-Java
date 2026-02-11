package com.university.payroll.ui;

import com.university.payroll.dao.EmployeeDAO;
import com.university.payroll.dao.PayrollDAO;
import com.university.payroll.model.Employee;
import com.university.payroll.model.PayrollRecord;

import javax.swing.*;
import java.awt.*;

public class SalaryReceiptPanel extends JPanel {
    private JTextField txtId, txtYear;
    private JComboBox<String> cmbMonth;
    private JTextArea textArea;
    private PayrollDAO payrollDAO;
    private EmployeeDAO employeeDAO;

    private static final String[] MONTHS = {
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December"
    };

    public SalaryReceiptPanel() {
        payrollDAO = new PayrollDAO();
        employeeDAO = new EmployeeDAO();
        setLayout(new BorderLayout());

        JPanel inputPanel = new JPanel();
        inputPanel.add(new JLabel("Employee ID:"));
        txtId = new JTextField(10);
        inputPanel.add(txtId);
        
        inputPanel.add(new JLabel("Month:"));
        cmbMonth = new JComboBox<>(MONTHS);
        inputPanel.add(cmbMonth);
        
        inputPanel.add(new JLabel("Year:"));
        txtYear = new JTextField(5);
        inputPanel.add(txtYear);
        
        JButton btnShow = new JButton("Show Receipt");
        inputPanel.add(btnShow);

        add(inputPanel, BorderLayout.NORTH);

        textArea = new JTextArea();
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        add(new JScrollPane(textArea), BorderLayout.CENTER);

        btnShow.addActionListener(e -> showReceipt());
    }

    private void showReceipt() {
        try {
            String id = txtId.getText();
            int month = cmbMonth.getSelectedIndex() + 1;
            int year = Integer.parseInt(txtYear.getText());

            PayrollRecord record = payrollDAO.getPayrollRecord(id, month, year);
            if (record == null) {
                textArea.setText("No payroll record found for the given details.");
                return;
            }

            Employee emp = employeeDAO.getEmployeeById(id);
            if (emp == null) {
                textArea.setText("Employee details not found.");
                return;
            }

            StringBuilder sb = new StringBuilder();
            sb.append("========================================\n");
            sb.append("           SALARY RECEIPT           \n");
            sb.append("========================================\n");
            sb.append("Employee ID  : ").append(emp.getEmployeeId()).append("\n");
            sb.append("Name         : ").append(emp.getName()).append("\n");
            sb.append("Designation  : ").append(emp.getDesignation()).append("\n");
            sb.append("Month/Year   : ").append(MONTHS[month-1]).append("/").append(year).append("\n");
            sb.append("----------------------------------------\n");
            sb.append("Basic Salary : ").append(record.getBasicSalary()).append("\n");
            sb.append("Allowances   :\n");
            record.getAllowances().forEach((k, v) -> sb.append("  - ").append(k).append(": ").append(v).append("\n"));
            sb.append("Deductions   :\n");
            record.getDeductions().forEach((k, v) -> sb.append("  - ").append(k).append(": ").append(v).append("\n"));
            sb.append("----------------------------------------\n");
            sb.append("TOTAL SALARY : ").append(record.getTotalSalary()).append("\n");
            sb.append("========================================\n");

            textArea.setText(sb.toString());

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid inputs.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
