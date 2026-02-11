package com.university.payroll.ui;

import com.university.payroll.dao.EmployeeDAO;
import com.university.payroll.dao.PayrollDAO;
import com.university.payroll.model.Employee;
import com.university.payroll.model.PayrollRecord;
import com.university.payroll.model.Teacher;

import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfWriter;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.Element;
import com.lowagie.text.Rectangle;
import java.io.FileOutputStream;
import java.io.IOException;

public class ReportsPanel extends JPanel {
    private JComboBox<String> cmbMonth;
    private JTextField txtYear;
    private JComboBox<String> cmbType;
    private JTextArea textArea;
    private PayrollDAO payrollDAO;
    private EmployeeDAO employeeDAO;

    private static final String[] MONTHS = {
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December"
    };

    public ReportsPanel() {
        payrollDAO = new PayrollDAO();
        employeeDAO = new EmployeeDAO();
        setLayout(new BorderLayout());

        JPanel inputPanel = new JPanel();
        inputPanel.add(new JLabel("Month:"));
        cmbMonth = new JComboBox<>(MONTHS);
        inputPanel.add(cmbMonth);
        
        inputPanel.add(new JLabel("Year:"));
        txtYear = new JTextField(5);
        txtYear.setText(String.valueOf(java.util.Calendar.getInstance().get(java.util.Calendar.YEAR)));
        inputPanel.add(txtYear);

        cmbType = new JComboBox<>(new String[]{"Total University Salary", "By Faculty", "By Department", "By Designation"});
        inputPanel.add(cmbType);

        JButton btnGenerate = new JButton("Generate Report");
        inputPanel.add(btnGenerate);
        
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

        btnGenerate.addActionListener(e -> generateReport());
    }

    private void generateReport() {
        try {
            int month = cmbMonth.getSelectedIndex() + 1;
            int year = Integer.parseInt(txtYear.getText());
            String type = (String) cmbType.getSelectedItem();

            StringBuilder sb = new StringBuilder();
            sb.append("========================================\n");
            sb.append("            SALARY REPORT           \n");
            sb.append("========================================\n");
            sb.append("Report Type  : ").append(type).append("\n");
            sb.append("Month/Year   : ").append(MONTHS[month-1]).append("/").append(year).append("\n");
            sb.append("----------------------------------------\n");

            if ("Total University Salary".equals(type)) {
                double total = payrollDAO.getTotalSalaryPaid(month, year);
                sb.append("Total Salary Paid by University\n");
                sb.append("Amount       : ").append(total).append("\n");
            } else {
                // Group by logic
                Map<String, Double> breakdown = new HashMap<>();
                List<Employee> employees = employeeDAO.getAllEmployees();
                
                for (Employee emp : employees) {
                    String key = "Unknown/Other";
                    boolean applicable = true;
                    
                    if ("By Faculty".equals(type)) {
                        if (emp instanceof Teacher) {
                            key = ((Teacher) emp).getFaculty();
                        } else {
                            applicable = false; // Only teachers belong to faculty in this model usually, or we group non-teachers
                        }
                    } else if ("By Department".equals(type)) {
                        if (emp instanceof Teacher) {
                            key = ((Teacher) emp).getDepartment();
                        } else {
                            applicable = false;
                        }
                    } else if ("By Designation".equals(type)) {
                        key = emp.getDesignation();
                    }
                    
                    if (applicable) {
                        PayrollRecord record = payrollDAO.getPayrollRecord(emp.getEmployeeId(), month, year);
                        if (record != null) {
                            breakdown.put(key, breakdown.getOrDefault(key, 0.0) + record.getTotalSalary());
                        }
                    }
                }
                
                sb.append(String.format("%-25s | %s\n", "Category", "Total Salary"));
                sb.append("----------------------------------------\n");
                for (Map.Entry<String, Double> entry : breakdown.entrySet()) {
                    sb.append(String.format("%-25s | %.2f\n", entry.getKey(), entry.getValue()));
                }
            }
            
            sb.append("========================================\n");
            textArea.setText(sb.toString());

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid inputs.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void saveAsPdf() {
        if (textArea.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "No report to save. Please generate a report first.", "Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String type = ((String) cmbType.getSelectedItem()).replaceAll("\\s+", "");
        String month = (String) cmbMonth.getSelectedItem();
        String year = txtYear.getText();
        String fileName = "SalaryReport_" + type + "_" + month + "_" + year + ".pdf";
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
