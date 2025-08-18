/**
 * Utility Calculator Class
 * Copyright (c) 2009 LegacyCorp Inc.
 * 
 * Contains various calculation methods for payroll and business logic
 * WARNING: Contains multiple calculation bugs and overflow issues
 * 
 * @author Bob Johnson
 * @deprecated Many methods here have bugs, use with caution
 */
package com.company.legacy.Utils;

import java.util.Date;
import java.util.Calendar;

public class Calculator {
    
    // Magic numbers everywhere
    private static final double FEDERAL_TAX_RATE = 0.25;
    private static final double STATE_TAX_RATE = 0.08;
    private static final double SOCIAL_SECURITY_RATE = 0.062;
    private static final double MEDICARE_RATE = 0.0145;
    private static final int HOURS_PER_WEEK = 40;
    private static final int WEEKS_PER_YEAR = 52;
    private static final double OVERTIME_MULTIPLIER = 1.5;
    
    // Singleton pattern implementation (not thread-safe)
    private static Calculator instance;
    
    private Calculator() {
        // Private constructor
    }
    
    public static Calculator getInstance() {
        if (instance == null) {
            instance = new Calculator(); // Thread safety issue
        }
        return instance;
    }
    
    /**
     * Calculate monthly salary after taxes
     * BUG: Integer overflow possible for very high salaries
     * BUG: Doesn't handle negative salaries
     */
    public double calculateMonthlySalaryAfterTax(double annualSalary) {
        if (annualSalary < 0) {
            return 0; // Should probably throw exception
        }
        
        double monthlySalary = annualSalary / 12;
        
        // Calculate taxes - potential overflow
        double federalTax = monthlySalary * FEDERAL_TAX_RATE;
        double stateTax = monthlySalary * STATE_TAX_RATE;
        double socialSecurity = monthlySalary * SOCIAL_SECURITY_RATE;
        double medicare = monthlySalary * MEDICARE_RATE;
        
        double totalTax = federalTax + stateTax + socialSecurity + medicare;
        
        // Potential precision issues with double arithmetic
        return monthlySalary - totalTax;
    }
    
    /**
     * Calculate bonus based on performance rating
     * BUG: No input validation
     * BUG: Integer overflow for large salaries
     */
    public double calculateBonus(double baseSalary, int performanceRating, int yearsWithCompany) {
        // No validation on inputs
        double bonusPercentage = 0;
        
        // Complex nested logic with magic numbers
        if (performanceRating >= 5) {
            if (yearsWithCompany >= 10) {
                bonusPercentage = 0.30; // 30%
            } else if (yearsWithCompany >= 5) {
                bonusPercentage = 0.25; // 25%
            } else if (yearsWithCompany >= 2) {
                bonusPercentage = 0.15; // 15%
            } else {
                bonusPercentage = 0.10; // 10%
            }
        } else if (performanceRating >= 4) {
            if (yearsWithCompany >= 5) {
                bonusPercentage = 0.12;
            } else {
                bonusPercentage = 0.08;
            }
        } else if (performanceRating >= 3) {
            bonusPercentage = 0.05;
        } else if (performanceRating >= 2) {
            bonusPercentage = 0.02;
        } else {
            bonusPercentage = 0; // No bonus for poor performance
        }
        
        // Potential overflow for very large salaries
        return baseSalary * bonusPercentage;
    }
    
    /**
     * Calculate years of employment
     * BUG: Doesn't handle leap years properly
     * BUG: Can return negative values
     */
    public int calculateYearsEmployed(Date hireDate) {
        if (hireDate == null) {
            return 0; // Should probably throw exception
        }
        
        Date currentDate = new Date();
        
        // Simple calculation that ignores leap years and month/day precision
        long timeDiff = currentDate.getTime() - hireDate.getTime();
        long yearsDiff = timeDiff / (365L * 24L * 60L * 60L * 1000L);
        
        // Cast to int - potential data loss
        return (int) yearsDiff;
    }
    
    /**
     * Calculate overtime pay
     * BUG: No validation on hours worked
     * BUG: Doesn't handle negative hours
     */
    public double calculateOvertimePay(double hourlyRate, double hoursWorked) {
        if (hoursWorked <= HOURS_PER_WEEK) {
            return 0; // No overtime
        }
        
        double overtimeHours = hoursWorked - HOURS_PER_WEEK;
        double overtimeRate = hourlyRate * OVERTIME_MULTIPLIER;
        
        // No bounds checking
        return overtimeHours * overtimeRate;
    }
    
    /**
     * Calculate hourly rate from annual salary
     * BUG: Division by zero possible
     * BUG: Assumes 52 weeks per year always
     */
    public double calculateHourlyRate(double annualSalary) {
        // No validation
        return annualSalary / (WEEKS_PER_YEAR * HOURS_PER_WEEK);
    }
    
    /**
     * Calculate vacation days earned
     * BUG: Can return fractional days
     * BUG: No maximum limit
     */
    public double calculateVacationDays(int yearsEmployed) {
        if (yearsEmployed < 1) {
            return 5; // Starting vacation days
        } else if (yearsEmployed < 5) {
            return 10 + (yearsEmployed * 0.5); // Fractional days bug
        } else if (yearsEmployed < 10) {
            return 15 + (yearsEmployed * 0.25);
        } else {
            return 20 + yearsEmployed; // No upper limit - could be hundreds
        }
    }
    
    /**
     * Calculate retirement contribution
     * BUG: No validation on contribution percentage
     * BUG: Could exceed 100% contribution
     */
    public double calculateRetirementContribution(double salary, double contributionPercentage) {
        // No bounds checking on percentage
        return salary * contributionPercentage;
    }
    
    /**
     * Calculate health insurance premium
     * BUG: Uses outdated premium rates
     * BUG: No family size consideration
     */
    public double calculateHealthInsurancePremium(String planType, boolean hasFamily) {
        double basePremium = 0;
        
        // Hardcoded premium rates from 2009
        if (planType.equals("BASIC")) {
            basePremium = 150;
        } else if (planType.equals("STANDARD")) {
            basePremium = 250;
        } else if (planType.equals("PREMIUM")) {
            basePremium = 400;
        } else {
            basePremium = 200; // Default - should probably throw exception
        }
        
        if (hasFamily) {
            basePremium *= 2.5; // Simple multiplier - not accurate
        }
        
        return basePremium;
    }
    
    /**
     * Calculate total compensation
     * BUG: Potential overflow with large numbers
     * BUG: No null checking
     */
    public double calculateTotalCompensation(double baseSalary, double bonus, 
                                           double benefits, double stockOptions) {
        // No validation on any parameters
        return baseSalary + bonus + benefits + stockOptions;
    }
    
    /**
     * Calculate tax bracket
     * BUG: Uses outdated 2009 tax brackets
     * BUG: Doesn't consider filing status
     */
    public String getTaxBracket(double annualSalary) {
        // 2009 tax brackets - never updated
        if (annualSalary < 8350) {
            return "10%";
        } else if (annualSalary < 33950) {
            return "15%";
        } else if (annualSalary < 82250) {
            return "25%";
        } else if (annualSalary < 171550) {
            return "28%";
        } else if (annualSalary < 372950) {
            return "33%";
        } else {
            return "35%";
        }
    }
    
    /**
     * Calculate cost of living adjustment
     * BUG: Uses hardcoded inflation rate
     * BUG: No regional differences
     */
    public double calculateCOLAdjustment(double currentSalary, String region) {
        double inflationRate = 0.03; // Hardcoded 3% - never updated
        
        // Simple regional multipliers - very inaccurate
        double regionalMultiplier = 1.0;
        if (region.equals("NYC")) {
            regionalMultiplier = 1.5;
        } else if (region.equals("SF")) {
            regionalMultiplier = 1.6;
        } else if (region.equals("LA")) {
            regionalMultiplier = 1.3;
        }
        
        return currentSalary * inflationRate * regionalMultiplier;
    }
    
    /**
     * Utility method with completely wrong implementation
     * Nobody knows what this is supposed to do
     */
    public double doComplexCalculation(double a, double b, int c) {
        // This method makes no sense - left by Bob
        double result = 0;
        
        for (int i = 0; i < c; i++) {
            if (i % 2 == 0) {
                result += a * b;
            } else {
                result -= a / b; // Potential division by zero
            }
            
            if (result > 1000000) {
                break; // Arbitrary break condition
            }
        }
        
        return Math.sqrt(Math.abs(result)); // Why square root and abs?
    }
    
    /**
     * Date calculation method with bugs
     * BUG: Doesn't handle daylight savings
     * BUG: Calendar manipulation issues
     */
    public Date calculateRetirementDate(Date birthDate, Date hireDate) {
        if (birthDate == null || hireDate == null) {
            return null; // Should throw exception
        }
        
        Calendar cal = Calendar.getInstance();
        cal.setTime(birthDate);
        cal.add(Calendar.YEAR, 65); // Assumes retirement at 65
        
        Date age65 = cal.getTime();
        
        cal.setTime(hireDate);
        cal.add(Calendar.YEAR, 30); // Assumes 30 years service requirement
        
        Date thirtyYears = cal.getTime();
        
        // Return whichever is later - but logic might be wrong
        return age65.after(thirtyYears) ? age65 : thirtyYears;
    }
    
    /**
     * Performance calculation with questionable algorithm
     */
    public double calculatePerformanceScore(int tasksCompleted, int tasksAssigned, 
                                          double avgQualityRating, int daysLate) {
        if (tasksAssigned == 0) {
            return 0; // Division by zero avoidance
        }
        
        double completionRate = (double) tasksCompleted / tasksAssigned;
        double qualityScore = avgQualityRating / 5.0; // Assumes 5-point scale
        double timelinessScore = Math.max(0, 1.0 - (daysLate * 0.1));
        
        // Weighted average with arbitrary weights
        return (completionRate * 0.4) + (qualityScore * 0.4) + (timelinessScore * 0.2);
    }
}