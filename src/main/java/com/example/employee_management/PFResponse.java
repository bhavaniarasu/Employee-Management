package com.example.employee_management;

public class PFResponse {

    private boolean success;
    private String message;
    private String employeeId;
    private String employeeName;

    private double dailySalary;
    private int presentDays;
    private double netSalary;
    private double pfAmount;

    public PFResponse(
            boolean success,
            String message,
            String employeeId,
            String employeeName,
            double dailySalary,
            int presentDays,
            double netSalary,
            double pfAmount) {

        this.success = success;
        this.message = message;
        this.employeeId = employeeId;
        this.employeeName = employeeName;
        this.dailySalary = dailySalary;
        this.presentDays = presentDays;
        this.netSalary = netSalary;
        this.pfAmount = pfAmount;
    }

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public String getEmployeeId() {
        return employeeId;
    }

    public String getEmployeeName() {
        return employeeName;
    }

    public double getDailySalary() {
        return dailySalary;
    }

    public int getPresentDays() {
        return presentDays;
    }

    public double getNetSalary() {
        return netSalary;
    }

    public double getPfAmount() {
        return pfAmount;
    }
}