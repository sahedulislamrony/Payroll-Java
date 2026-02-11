package com.university.payroll.model;

public class Teacher extends Employee {
    private String department;
    private String faculty;

    public Teacher(String employeeId, String name, int age, String phone, String email, String designation, double basicSalary, String department, String faculty) {
        super(employeeId, name, age, phone, email, designation, basicSalary);
        this.department = department;
        this.faculty = faculty;
        this.type = "Teacher";
    }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public String getFaculty() { return faculty; }
    public void setFaculty(String faculty) { this.faculty = faculty; }
}
