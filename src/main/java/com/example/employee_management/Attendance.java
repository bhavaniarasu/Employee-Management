package com.example.employee_management;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
@Document(collection = "attendance")
public class Attendance {
    @Id
    private String id;
    private String employeeId;
    private String employeeName;
    private String date;
    private String status;
    public Attendance() {}
    public String getId() {
        return id;}
    public void setId(String id) {
        this.id = id;}
    public String getEmployeeId() {
        return employeeId;}
    public void setEmployeeId(String employeeId) {
        this.employeeId = employeeId;}
    public String getEmployeeName() {
        return employeeName;}
    public void setEmployeeName(String employeeName) {
        this.employeeName = employeeName;}
    public String getDate() {
        return date;}
    public void setDate(String date) {
        this.date = date;}
    public String getStatus() {
        return status;}
    public void setStatus(String status) {
        this.status = status;
}}