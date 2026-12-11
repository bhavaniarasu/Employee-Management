package com.example.employee_management;

public class PFRequest {

    private String employeeId;

    private String password;

    private String month;


    public PFRequest() {

    }


    public String getEmployeeId() {

        return employeeId;
    }


    public void setEmployeeId(String employeeId) {

        this.employeeId = employeeId;
    }


    public String getPassword() {

        return password;
    }


    public void setPassword(String password) {

        this.password = password;
    }


    public String getMonth() {

        return month;
    }


    public void setMonth(String month) {

        this.month = month;
    }
}