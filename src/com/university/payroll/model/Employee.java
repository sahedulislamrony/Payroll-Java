package com.university.payroll.model;

import org.bson.types.ObjectId;
import java.util.HashMap;
import java.util.Map;

public abstract class Employee {
    protected ObjectId id;
    protected String employeeId;
    protected String name;
    protected int age;
    protected String phone;
    protected String email;
    protected String designation;
    protected double basicSalary;
    protected Map<String, Double> allowances;
    protected Map<String, Double> deductions;
    protected String type;

    public Employee(String employeeId, String name, int age, String phone, String email, String designation, double basicSalary) {
        this.employeeId = employeeId;
        this.name = name;
        this.age = age;
        this.phone = phone;
        this.email = email;
        this.designation = designation;
        this.basicSalary = basicSalary;
        this.allowances = new HashMap<>();
        this.deductions = new HashMap<>();
    }

    public ObjectId getId() { return id; }
    public void setId(ObjectId id) { this.id = id; }

    public String getEmployeeId() { return employeeId; }
    public void setEmployeeId(String employeeId) { this.employeeId = employeeId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getDesignation() { return designation; }
    public void setDesignation(String designation) { this.designation = designation; }

    public double getBasicSalary() { return basicSalary; }
    public void setBasicSalary(double basicSalary) { this.basicSalary = basicSalary; }

    public Map<String, Double> getAllowances() { return allowances; }
    public void setAllowances(Map<String, Double> allowances) { this.allowances = allowances; }
    public void addAllowance(String name, double amount) { this.allowances.put(name, amount); }

    public Map<String, Double> getDeductions() { return deductions; }
    public void setDeductions(Map<String, Double> deductions) { this.deductions = deductions; }
    public void addDeduction(String name, double amount) { this.deductions.put(name, amount); }
    
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public double calculateTotalSalary() {
        double totalAllowances = allowances.values().stream().mapToDouble(Double::doubleValue).sum();
        double totalDeductions = deductions.values().stream().mapToDouble(Double::doubleValue).sum();
        return basicSalary + totalAllowances - totalDeductions;
    }
}
