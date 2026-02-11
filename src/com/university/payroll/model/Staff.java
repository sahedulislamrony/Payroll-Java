package com.university.payroll.model;

public class Staff extends Employee {
    public Staff(String employeeId, String name, int age, String phone, String email, String designation, double basicSalary) {
        super(employeeId, name, age, phone, email, designation, basicSalary);
        this.type = "Staff";
    }
}
