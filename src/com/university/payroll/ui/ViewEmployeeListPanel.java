package com.university.payroll.ui;

import com.university.payroll.dao.EmployeeDAO;
import com.university.payroll.model.Employee;
import com.university.payroll.model.Teacher;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ViewEmployeeListPanel extends JPanel {
    private JTable table;
    private DefaultTableModel model;
    private EmployeeDAO employeeDAO;

    public ViewEmployeeListPanel() {
        employeeDAO = new EmployeeDAO();
        setLayout(new BorderLayout());

        String[] columns = {"ID", "Name", "Type", "Designation", "Department", "Basic Salary"};
        // Make cells non-editable
        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(model);
        refreshList();

        // Add double-click listener
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int row = table.getSelectedRow();
                    if (row != -1) {
                        String id = (String) model.getValueAt(row, 0);
                        openSalaryAdjustmentDialog(id);
                    }
                }
            }
        });

        add(new JScrollPane(table), BorderLayout.CENTER);
        
        JButton btnRefresh = new JButton("Refresh");
        btnRefresh.addActionListener(e -> refreshList());
        add(btnRefresh, BorderLayout.SOUTH);
    }

    private void refreshList() {
        model.setRowCount(0);
        List<Employee> employees = employeeDAO.getAllEmployees();
        for (Employee emp : employees) {
            String dept = "-";
            if (emp instanceof Teacher) {
                dept = ((Teacher) emp).getDepartment();
            }
            model.addRow(new Object[]{
                emp.getEmployeeId(),
                emp.getName(),
                emp.getType(),
                emp.getDesignation(),
                dept,
                emp.getBasicSalary()
            });
        }
    }

    private void openSalaryAdjustmentDialog(String employeeId) {
        Employee emp = employeeDAO.getEmployeeById(employeeId);
        if (emp == null) return;

        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Adjust Salary: " + emp.getName(), true);
        dialog.setLayout(new BorderLayout());
        dialog.setSize(600, 500);
        dialog.setLocationRelativeTo(this);

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Basic Salary
        JPanel basicPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        basicPanel.add(new JLabel("Basic Salary:"));
        JTextField txtBasicSalary = new JTextField(String.valueOf(emp.getBasicSalary()), 10);
        basicPanel.add(txtBasicSalary);
        mainPanel.add(basicPanel);

        // Allowances
        DefaultTableModel allowanceModel = new DefaultTableModel(new String[]{"Name", "Amount"}, 0);
        if (emp.getAllowances() != null) {
            for (Map.Entry<String, Double> entry : emp.getAllowances().entrySet()) {
                allowanceModel.addRow(new Object[]{entry.getKey(), entry.getValue()});
            }
        }
        mainPanel.add(createTablePanel("Allowances", allowanceModel));

        // Deductions
        DefaultTableModel deductionModel = new DefaultTableModel(new String[]{"Name", "Amount"}, 0);
        if (emp.getDeductions() != null) {
            for (Map.Entry<String, Double> entry : emp.getDeductions().entrySet()) {
                deductionModel.addRow(new Object[]{entry.getKey(), entry.getValue()});
            }
        }
        mainPanel.add(createTablePanel("Deductions", deductionModel));

        dialog.add(new JScrollPane(mainPanel), BorderLayout.CENTER);

        // Buttons
        JPanel btnPanel = new JPanel();
        JButton btnSave = new JButton("Save & Update");
        JButton btnCancel = new JButton("Cancel");
        btnPanel.add(btnSave);
        btnPanel.add(btnCancel);
        dialog.add(btnPanel, BorderLayout.SOUTH);

        btnCancel.addActionListener(e -> dialog.dispose());

        btnSave.addActionListener(e -> {
            try {
                double newBasic = Double.parseDouble(txtBasicSalary.getText());
                emp.setBasicSalary(newBasic);

                Map<String, Double> newAllowances = new HashMap<>();
                for (int i = 0; i < allowanceModel.getRowCount(); i++) {
                    String name = (String) allowanceModel.getValueAt(i, 0);
                    Object amountObj = allowanceModel.getValueAt(i, 1);
                    double amount = Double.parseDouble(amountObj.toString());
                    if (name != null && !name.trim().isEmpty()) {
                        newAllowances.put(name, amount);
                    }
                }
                emp.setAllowances(newAllowances);

                Map<String, Double> newDeductions = new HashMap<>();
                for (int i = 0; i < deductionModel.getRowCount(); i++) {
                    String name = (String) deductionModel.getValueAt(i, 0);
                    Object amountObj = deductionModel.getValueAt(i, 1);
                    double amount = Double.parseDouble(amountObj.toString());
                    if (name != null && !name.trim().isEmpty()) {
                        newDeductions.put(name, amount);
                    }
                }
                emp.setDeductions(newDeductions);

                employeeDAO.updateEmployee(emp);
                JOptionPane.showMessageDialog(dialog, "Salary updated successfully!");
                refreshList();
                dialog.dispose();

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Invalid number format in inputs.", "Error", JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Error updating: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        dialog.setVisible(true);
    }

    private JPanel createTablePanel(String title, DefaultTableModel model) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder(title));
        
        JTable table = new JTable(model);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel controls = new JPanel();
        JButton btnAdd = new JButton("Add");
        JButton btnRemove = new JButton("Remove");
        controls.add(btnAdd);
        controls.add(btnRemove);
        panel.add(controls, BorderLayout.SOUTH);

        btnAdd.addActionListener(e -> model.addRow(new Object[]{"", 0.0}));
        btnRemove.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row != -1) {
                model.removeRow(row);
            }
        });

        // Set preferred size to limit height in BoxLayout
        panel.setPreferredSize(new Dimension(500, 150));
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));
        
        return panel;
    }
}
