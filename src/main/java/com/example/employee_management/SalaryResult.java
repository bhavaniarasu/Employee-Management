package com.example.employee_management;

public class SalaryResult {

    private String employeeId;
    private String employeeName;

    private double dailySalary;

    private int totalWorkingDays;
    private int presentDays;
    private int absentDays;
    private int leaveDays;

    // Daily Salary × Present Days
    private double attendanceBasedSalary;

    // Manager fixed Attendance Salary
    private double attendanceSalary;

    private double bonus;
    private double pf;
    private double netSalary;

    private String bonusMessage;

    public SalaryResult(
            String employeeId,
            String employeeName,
            double dailySalary,
            int totalWorkingDays,
            int presentDays,
            int absentDays,
            int leaveDays,
            double attendanceBasedSalary,
            double attendanceSalary,
            double bonus,
            String bonusMessage,
            double pf,
            double netSalary) {

        this.employeeId = employeeId;
        this.employeeName = employeeName;
        this.dailySalary = dailySalary;

        this.totalWorkingDays = totalWorkingDays;
        this.presentDays = presentDays;
        this.absentDays = absentDays;
        this.leaveDays = leaveDays;

        this.attendanceBasedSalary = attendanceBasedSalary;
        this.attendanceSalary = attendanceSalary;

        this.bonus = bonus;
        this.bonusMessage = bonusMessage;

        this.pf = pf;
        this.netSalary = netSalary;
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

    public int getTotalWorkingDays() {
        return totalWorkingDays;
    }

    public int getPresentDays() {
        return presentDays;
    }

    public int getAbsentDays() {
        return absentDays;
    }

    public int getLeaveDays() {
        return leaveDays;
    }

    public double getAttendanceBasedSalary() {
        return attendanceBasedSalary;
    }

    public double getAttendanceSalary() {
        return attendanceSalary;
    }

    public double getBonus() {
        return bonus;
    }

    public String getBonusMessage() {
        return bonusMessage;
    }

    public double getPf() {
        return pf;
    }

    public double getNetSalary() {
        return netSalary;
    }
}