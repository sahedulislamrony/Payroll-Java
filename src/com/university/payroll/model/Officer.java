package com.university.payroll.model;

public class Officer extends Employee {
    public Officer(String employeeId, String name, int age, String phone, String email, String designation, double basicSalary) {
        super(employeeId, name, age, phone, email, designation, basicSalary);
        this.type = "Officer";
    }
}
