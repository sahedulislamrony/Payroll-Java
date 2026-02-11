package com.university.payroll.dao;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.university.payroll.model.*;
import org.bson.Document;
import org.bson.conversions.Bson;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

public class PayrollDAO {
    private final MongoCollection<Document> payrollCollection;
    private final EmployeeDAO employeeDAO;

    public PayrollDAO() {
        MongoDatabase database = DatabaseConnection.getInstance().getDatabase();
        this.payrollCollection = database.getCollection("payroll");
        this.employeeDAO = new EmployeeDAO();
    }

    public boolean isMonthPaid(int month, int year) {
        long count = payrollCollection.countDocuments(
            Filters.and(Filters.eq("month", month), Filters.eq("year", year))
        );
        return count > 0;
    }

    public boolean isPreviousMonthPaid(int month, int year) {
        int prevMonth = month - 1;
        int prevYear = year;
        if (prevMonth == 0) {
            prevMonth = 12;
            prevYear--;
        }
        
        // If the DB is empty (first month ever), we should allow it.
        if (payrollCollection.countDocuments() == 0) return true;

        return isMonthPaid(prevMonth, prevYear);
    }

    public void processPayroll(int month, int year) throws Exception {
        if (isMonthPaid(month, year)) {
            throw new Exception("Payroll for this month has already been processed.");
        }
        if (!isPreviousMonthPaid(month, year)) {
            int prevMonth = month - 1;
            int prevYear = year;
            if (prevMonth == 0) {
                prevMonth = 12;
                prevYear--;
            }
            throw new Exception("Previous month's (" + prevMonth + "/" + prevYear + ") payroll has not been processed yet.");
        }

        List<Employee> employees = employeeDAO.getAllEmployees();
        List<Document> payrollDocs = new ArrayList<>();

        for (Employee emp : employees) {
            double totalSalary = emp.calculateTotalSalary();
            
            Document doc = new Document("employeeId", emp.getEmployeeId())
                    .append("month", month)
                    .append("year", year)
                    .append("basicSalary", emp.getBasicSalary())
                    .append("allowances", emp.getAllowances())
                    .append("deductions", emp.getDeductions())
                    .append("totalSalary", totalSalary)
                    .append("paymentDate", new Date());
            
            payrollDocs.add(doc);
        }

        if (!payrollDocs.isEmpty()) {
            payrollCollection.insertMany(payrollDocs);
        }
    }

    public PayrollRecord getPayrollRecord(String employeeId, int month, int year) {
        Document doc = payrollCollection.find(
            Filters.and(
                Filters.eq("employeeId", employeeId),
                Filters.eq("month", month),
                Filters.eq("year", year)
            )
        ).first();

        return doc != null ? documentToPayrollRecord(doc) : null;
    }

    public double getTotalSalaryPaid(int month, int year) {
        double total = 0;
        for (Document doc : payrollCollection.find(Filters.and(Filters.eq("month", month), Filters.eq("year", year)))) {
            total += doc.getDouble("totalSalary");
        }
        return total;
    }

    public double getSalaryByDepartment(String department, int month, int year) {
        double total = 0;
        List<Employee> employees = employeeDAO.getAllEmployees(); 
        for(Employee emp : employees) {
            if (emp instanceof Teacher && department.equals(((Teacher)emp).getDepartment())) {
                 PayrollRecord record = getPayrollRecord(emp.getEmployeeId(), month, year);
                 if (record != null) {
                     total += record.getTotalSalary();
                 }
            }
        }
        return total;
    }

    public double getSalaryByFaculty(String faculty, int month, int year) {
        double total = 0;
        List<Employee> employees = employeeDAO.getAllEmployees(); 
        for(Employee emp : employees) {
            if (emp instanceof Teacher && faculty.equals(((Teacher)emp).getFaculty())) {
                 PayrollRecord record = getPayrollRecord(emp.getEmployeeId(), month, year);
                 if (record != null) {
                     total += record.getTotalSalary();
                 }
            }
        }
        return total;
    }
    
    public double getSalaryByDesignation(String designation, int month, int year) {
        double total = 0;
         List<Employee> employees = employeeDAO.getAllEmployees(); 
         for(Employee emp : employees) {
             if (designation.equals(emp.getDesignation())) {
                  PayrollRecord record = getPayrollRecord(emp.getEmployeeId(), month, year);
                  if (record != null) {
                      total += record.getTotalSalary();
                  }
             }
         }
         return total;
    }

    @SuppressWarnings("unchecked")
    private PayrollRecord documentToPayrollRecord(Document doc) {
        PayrollRecord record = new PayrollRecord();
        record.setId(doc.getObjectId("_id"));
        record.setEmployeeId(doc.getString("employeeId"));
        record.setMonth(doc.getInteger("month"));
        record.setYear(doc.getInteger("year"));
        record.setBasicSalary(doc.getDouble("basicSalary"));
        record.setAllowances((Map<String, Double>) doc.get("allowances"));
        record.setDeductions((Map<String, Double>) doc.get("deductions"));
        record.setTotalSalary(doc.getDouble("totalSalary"));
        record.setPaymentDate(doc.getDate("paymentDate"));
        return record;
    }
}
