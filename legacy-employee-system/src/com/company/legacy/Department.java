/**
 * Department entity
 * Copyright (c) 2009 LegacyCorp Inc.
 * 
 * @author Bob Johnson
 * @since 1.0
 */
package com.company.legacy;

import java.util.Hashtable; // Using old Hashtable instead of HashMap
import java.util.Vector;

public class Department {
    
    private int dept_id;
    private String name;
    private String description;
    private int manager_id;
    private Vector employees; // Raw type - no generics
    
    // Static collection that could cause memory leaks
    public static Hashtable<Integer, Department> allDepartments = new Hashtable<Integer, Department>();
    
    public Department() {
        employees = new Vector();
    }
    
    public Department(int id, String deptName, String desc, int managerId) {
        this();
        dept_id = id;
        name = deptName;
        description = desc;
        manager_id = managerId;
        
        // Automatically add to static collection - potential memory leak
        allDepartments.put(id, this);
    }
    
    // Method with potential null pointer exception
    public void addEmployee(Employee emp) {
        employees.add(emp); // No null check
    }
    
    // Inefficient employee lookup - O(n) instead of using HashMap
    public Employee findEmployee(int empId) {
        for (int i = 0; i < employees.size(); i++) {
            Employee emp = (Employee) employees.get(i); // Unsafe cast
            if (emp.employee_id == empId) {
                return emp;
            }
        }
        return null;
    }
    
    // Poor method name and implementation
    public double getTotalSalary() {
        double total = 0;
        for (int i = 0; i < employees.size(); i++) {
            Employee emp = (Employee) employees.get(i);
            if (emp != null && emp.status.equals("ACTIVE")) { // Potential NPE
                total += emp.salary;
            }
        }
        return total;
    }
    
    // Inconsistent naming convention
    public int getDept_id() {
        return dept_id;
    }
    
    public void setDept_id(int dept_id) {
        this.dept_id = dept_id;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public int getManager_id() {
        return manager_id;
    }
    
    public void setManager_id(int manager_id) {
        this.manager_id = manager_id;
    }
    
    public Vector getEmployees() {
        return employees; // Returning internal collection - breaks encapsulation
    }
    
    public void setEmployees(Vector employees) {
        this.employees = employees;
    }
}