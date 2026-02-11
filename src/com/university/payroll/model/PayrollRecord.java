package com.university.payroll.model;

import org.bson.types.ObjectId;
import java.util.Map;
import java.util.Date;

public class PayrollRecord {
    private ObjectId id;
    private String employeeId;
    private int month;
    private int year;
    private double basicSalary;
    private Map<String, Double> allowances;
    private Map<String, Double> deductions;
    private double totalSalary;
    private Date paymentDate;

    public PayrollRecord(String employeeId, int month, int year, double basicSalary, Map<String, Double> allowances, Map<String, Double> deductions, double totalSalary) {
        this.employeeId = employeeId;
        this.month = month;
        this.year = year;
        this.basicSalary = basicSalary;
        this.allowances = allowances;
        this.deductions = deductions;
        this.totalSalary = totalSalary;
        this.paymentDate = new Date();
    }
    
    public PayrollRecord() {}

    public ObjectId getId() { return id; }
    public void setId(ObjectId id) { this.id = id; }

    public String getEmployeeId() { return employeeId; }
    public void setEmployeeId(String employeeId) { this.employeeId = employeeId; }

    public int getMonth() { return month; }
    public void setMonth(int month) { this.month = month; }

    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }

    public double getBasicSalary() { return basicSalary; }
    public void setBasicSalary(double basicSalary) { this.basicSalary = basicSalary; }

    public Map<String, Double> getAllowances() { return allowances; }
    public void setAllowances(Map<String, Double> allowances) { this.allowances = allowances; }

    public Map<String, Double> getDeductions() { return deductions; }
    public void setDeductions(Map<String, Double> deductions) { this.deductions = deductions; }

    public double getTotalSalary() { return totalSalary; }
    public void setTotalSalary(double totalSalary) { this.totalSalary = totalSalary; }

    public Date getPaymentDate() { return paymentDate; }
    public void setPaymentDate(Date paymentDate) { this.paymentDate = paymentDate; }
}
