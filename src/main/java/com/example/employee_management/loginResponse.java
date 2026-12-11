package com.example.employee_management;

public class loginResponse {

    private boolean success;
    private String role;
    private String employeeType;
    private String employeeId;
    private String message;

    public loginResponse(
            boolean success,
            String role,
            String employeeType,
            String employeeId,
            String message) {

        this.success = success;
        this.role = role;
        this.employeeType = employeeType;
        this.employeeId = employeeId;
        this.message = message;
    }

    public boolean isSuccess() {
        return success;
    }

    public String getRole() {
        return role;
    }

    public String getEmployeeType() {
        return employeeType;
    }

    public String getEmployeeId() {
        return employeeId;
    }

    public String getMessage() {
        return message;
    }
}