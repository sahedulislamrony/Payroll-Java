package com.university.payroll.ui;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {
    public MainFrame() {
        setTitle("University Payroll Management System");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane tabbedPane = new JTabbedPane();

        tabbedPane.addTab("Add Employee", new AddEmployeePanel());
        tabbedPane.addTab("View Employees", new ViewEmployeeListPanel());
        tabbedPane.addTab("Process Payroll", new ProcessSalaryPanel());
        tabbedPane.addTab("Salary Receipt", new SalaryReceiptPanel());
        tabbedPane.addTab("Reports", new ReportsPanel());

        add(tabbedPane, BorderLayout.CENTER);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new MainFrame().setVisible(true);
        });
    }
}
