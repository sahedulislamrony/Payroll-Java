package com.university.payroll.dao;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import com.university.payroll.model.*;
import org.bson.Document;
import org.bson.types.ObjectId;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class EmployeeDAO {
    private final MongoCollection<Document> collection;

    public EmployeeDAO() {
        MongoDatabase database = DatabaseConnection.getInstance().getDatabase();
        this.collection = database.getCollection("employees");
    }

    public void addEmployee(Employee employee) {
        Document doc = new Document("employeeId", employee.getEmployeeId())
                .append("name", employee.getName())
                .append("age", employee.getAge())
                .append("phone", employee.getPhone())
                .append("email", employee.getEmail())
                .append("designation", employee.getDesignation())
                .append("basicSalary", employee.getBasicSalary())
                .append("allowances", employee.getAllowances())
                .append("deductions", employee.getDeductions())
                .append("type", employee.getType());

        if (employee instanceof Teacher) {
            Teacher teacher = (Teacher) employee;
            doc.append("department", teacher.getDepartment())
               .append("faculty", teacher.getFaculty());
        }

        collection.insertOne(doc);
        employee.setId(doc.getObjectId("_id"));
    }

    public List<Employee> getAllEmployees() {
        List<Employee> employees = new ArrayList<>();
        for (Document doc : collection.find()) {
            employees.add(documentToEmployee(doc));
        }
        return employees;
    }

    public Employee getEmployeeById(String employeeId) {
        Document doc = collection.find(Filters.eq("employeeId", employeeId)).first();
        return doc != null ? documentToEmployee(doc) : null;
    }

    public void updateEmployee(Employee employee) {
        Document doc = new Document("name", employee.getName())
                .append("age", employee.getAge())
                .append("phone", employee.getPhone())
                .append("email", employee.getEmail())
                .append("designation", employee.getDesignation())
                .append("basicSalary", employee.getBasicSalary())
                .append("allowances", employee.getAllowances())
                .append("deductions", employee.getDeductions());

        if (employee instanceof Teacher) {
            Teacher teacher = (Teacher) employee;
            doc.append("department", teacher.getDepartment())
               .append("faculty", teacher.getFaculty());
        }
        
        collection.updateOne(Filters.eq("employeeId", employee.getEmployeeId()), new Document("$set", doc));
    }

    @SuppressWarnings("unchecked")
    private Employee documentToEmployee(Document doc) {
        String type = doc.getString("type");
        String empId = doc.getString("employeeId");
        String name = doc.getString("name");
        int age = doc.getInteger("age");
        String phone = doc.getString("phone");
        String email = doc.getString("email");
        String designation = doc.getString("designation");
        double basicSalary = doc.getDouble("basicSalary");
        
        Employee employee = null;
        
        if ("Teacher".equals(type)) {
            String dept = doc.getString("department");
            String faculty = doc.getString("faculty");
            employee = new Teacher(empId, name, age, phone, email, designation, basicSalary, dept, faculty);
        } else if ("Officer".equals(type)) {
            employee = new Officer(empId, name, age, phone, email, designation, basicSalary);
        } else if ("Staff".equals(type)) {
            employee = new Staff(empId, name, age, phone, email, designation, basicSalary);
        }
        
        if (employee != null) {
            employee.setId(doc.getObjectId("_id"));
            employee.setAllowances((Map<String, Double>) doc.get("allowances"));
            employee.setDeductions((Map<String, Double>) doc.get("deductions"));
        }
        
        return employee;
    }
}
