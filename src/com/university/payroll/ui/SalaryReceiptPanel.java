package com.university.payroll.ui;

import com.university.payroll.dao.EmployeeDAO;
import com.university.payroll.dao.PayrollDAO;
import com.university.payroll.model.Employee;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfWriter;
import com.university.payroll.model.Employee;
import com.university.payroll.model.PayrollRecord;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.Element;
import com.lowagie.text.Rectangle;
import java.io.FileOutputStream;
import java.io.IOException;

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
        txtYear.setText(String.valueOf(java.util.Calendar.getInstance().get(java.util.Calendar.YEAR)));
        inputPanel.add(txtYear);
        
        JButton btnShow = new JButton("Show Receipt");
        inputPanel.add(btnShow);
        
        JButton btnPrint = new JButton("Save as PDF");
        inputPanel.add(btnPrint);
        
        btnPrint.addActionListener(e -> saveAsPdf());

        add(inputPanel, BorderLayout.NORTH);

        textArea = new JTextArea();
        textArea.setFont(new Font("Monospaced", Font.BOLD, 18));
        textArea.setEditable(false);
        
        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.add(textArea);
        
        add(new JScrollPane(centerPanel), BorderLayout.CENTER);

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

    private void saveAsPdf() {
        if (textArea.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "No receipt to save. Please show a receipt first.", "Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String id = txtId.getText();
        String month = (String) cmbMonth.getSelectedItem();
        String year = txtYear.getText();
        String fileName = "SalaryReceipt_" + id + "_" + month + "_" + year + ".pdf";
        String userHome = System.getProperty("user.home");
        String filePath = userHome + "/Downloads/" + fileName;

        Document document = new Document();
        try {
            PdfWriter.getInstance(document, new FileOutputStream(filePath));
            document.open();
            
            com.lowagie.text.Font font = FontFactory.getFont(FontFactory.COURIER, 12);
            
            // Calculate max line length to center the block perfectly
            String[] lines = textArea.getText().split("\n");
            int maxLen = 0;
            for (String line : lines) {
                if (line.length() > maxLen) {
                    maxLen = line.length();
                }
            }
            float charWidth = 7.25f; // Approx width per char for Courier 12
            float totalWidth = maxLen * charWidth;

            // Create a table with 1 column
            PdfPTable table = new PdfPTable(1);
            table.setTotalWidth(totalWidth);
            table.setLockedWidth(true);
            table.setHorizontalAlignment(Element.ALIGN_CENTER); // Center the table on the page
            
            PdfPCell cell = new PdfPCell(new Paragraph(textArea.getText(), font));
            cell.setBorder(Rectangle.NO_BORDER);
            cell.setHorizontalAlignment(Element.ALIGN_LEFT); // Left align text inside the centered block
            
            table.addCell(cell);
            document.add(table);
            
            document.close();
            
            JOptionPane.showMessageDialog(this, "PDF saved successfully to:\n" + filePath, "Success", JOptionPane.INFORMATION_MESSAGE);
            
        } catch (DocumentException | IOException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error saving PDF: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
