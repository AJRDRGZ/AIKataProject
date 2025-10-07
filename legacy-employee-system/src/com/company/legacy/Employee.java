/**
 * Employee entity class
 * Copyright (c) 2009 LegacyCorp Inc.
 *
 * Represents an employee in the system
 * WARNING: This class has grown too large, needs refactoring
 *
 * SECURITY UPDATE 2025: Added GDPR-compliant SSN masking
 */
package com.company.legacy;

import com.company.legacy.Security.DataMasking;
import java.util.Date;
import java.util.Vector;

public class Employee {
    
    // Public fields - easier to access directly
    public int employee_id;
    public String firstName;
    public String lastName;
    public String SSN; // Social Security Number - stored in plain text
    public double salary;
    public Date hire_date; // Using deprecated Date class
    public int departmentId;
    public String status; // ACTIVE, INACTIVE, TERMINATED
    public Vector<String> skills; // Using old Vector instead of ArrayList
    
    // Magic numbers everywhere
    public static final int MAX_NAME_LENGTH = 50;
    public static final double TAX_RATE = 0.25; // 25% tax rate hardcoded
    public static final double OVERTIME_MULTIPLIER = 1.5;
    
    public Employee() {
        skills = new Vector<String>();
        hire_date = new Date();
        status = "ACTIVE";
    }
    
    public Employee(int id, String fname, String lname, String ssn, double sal, int deptId) {
        this();
        employee_id = id;
        firstName = fname;
        lastName = lname;
        SSN = ssn;
        salary = sal;
        departmentId = deptId;
    }
    
    // No input validation
    public void setFirstName(String name) {
        firstName = name;
    }
    
    public void setLastName(String name) {
        lastName = name;
    }
    
    public void setSalary(double newSalary) {
        // Validate salary before setting
        if (newSalary < 0) {
            throw new IllegalArgumentException("Salary cannot be negative: " + newSalary);
        }
        if (newSalary > 10000000) {
            throw new IllegalArgumentException("Salary cannot exceed $10,000,000: " + newSalary);
        }
        salary = newSalary;
    }
    
    public String getFullName() {
        // Potential null pointer exception
        return firstName + " " + lastName;
    }
    
    // Inefficient salary calculation with potential integer overflow
    public double calculateMonthlySalary() {
        double monthly = salary / 12;
        double taxDeduction = monthly * TAX_RATE;
        return monthly - taxDeduction;
    }
    
    // Bonus calculation with overflow risk
    public double calculateBonus(int performanceRating) {
        if (performanceRating > 5) {
            return salary * 2; // Could overflow for large salaries
        } else if (performanceRating > 3) {
            return salary * 0.1;
        }
        return 0;
    }
    
    // Method with deep nesting
    public boolean isEligibleForPromotion() {
        if (status.equals("ACTIVE")) {
            if (hire_date != null) {
                long timeWithCompany = new Date().getTime() - hire_date.getTime();
                if (timeWithCompany > 31536000000L) { // Magic number: 1 year in milliseconds
                    if (salary < 100000) {
                        if (skills.size() > 3) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }
    
    // SECURITY FIX: toString with masked SSN for GDPR compliance
    public String toString() {
        return "Employee{" +
                "employee_id=" + employee_id +
                ", firstName='" + firstName + '\'' +
                ", lastName='" + lastName + '\'' +
                ", SSN='" + getMaskedSSN() + '\'' +
                ", salary=" + salary +
                ", hire_date=" + hire_date +
                ", departmentId=" + departmentId +
                ", status='" + status + '\'' +
                '}';
    }
    
    // Getters without proper encapsulation
    public int getEmployee_id() { return employee_id; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getSSN() { return SSN; }
    public double getSalary() { return salary; }
    public Date getHire_date() { return hire_date; }
    public int getDepartmentId() { return departmentId; }
    public String getStatus() { return status; }
    public Vector<String> getSkills() { return skills; }

    /**
     * GDPR/Privacy Compliance: Get masked SSN for display
     * Only shows last 4 digits: ***-**-6789
     *
     * @return Masked SSN
     */
    public String getMaskedSSN() {
        return DataMasking.maskSSN(SSN);
    }

    /**
     * GDPR/Privacy Compliance: Get SSN based on user permissions
     *
     * @param username Current user viewing the data
     * @return Full or masked SSN based on permissions
     */
    public String getSSNForDisplay(String username) {
        return DataMasking.getSSNForDisplay(SSN, username);
    }
}