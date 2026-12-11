package com.example.employee_management;

import java.time.LocalDateTime;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "pf_withdrawal_requests")
public class PFWithdrawalRequest {

    @Id
    private String id;

    private String employeeId;
    private String employeeName;

    private double pfAmount;

    private String status;

    private String managerRemark;

    private LocalDateTime requestDate;
    private LocalDateTime decisionDate;

    /*
     * Aadhaar document
     */
    private String aadhaarFileName;
    private String aadhaarContentType;
    private byte[] aadhaarDocument;

    /*
     * Bank document
     */
    private String bankFileName;
    private String bankContentType;
    private byte[] bankDocument;

    public PFWithdrawalRequest() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(String employeeId) {
        this.employeeId = employeeId;
    }

    public String getEmployeeName() {
        return employeeName;
    }

    public void setEmployeeName(String employeeName) {
        this.employeeName = employeeName;
    }

    public double getPfAmount() {
        return pfAmount;
    }

    public void setPfAmount(double pfAmount) {
        this.pfAmount = pfAmount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getManagerRemark() {
        return managerRemark;
    }

    public void setManagerRemark(String managerRemark) {
        this.managerRemark = managerRemark;
    }

    public LocalDateTime getRequestDate() {
        return requestDate;
    }

    public void setRequestDate(LocalDateTime requestDate) {
        this.requestDate = requestDate;
    }

    public LocalDateTime getDecisionDate() {
        return decisionDate;
    }

    public void setDecisionDate(LocalDateTime decisionDate) {
        this.decisionDate = decisionDate;
    }

    public String getAadhaarFileName() {
        return aadhaarFileName;
    }

    public void setAadhaarFileName(String aadhaarFileName) {
        this.aadhaarFileName = aadhaarFileName;
    }

    public String getAadhaarContentType() {
        return aadhaarContentType;
    }

    public void setAadhaarContentType(String aadhaarContentType) {
        this.aadhaarContentType = aadhaarContentType;
    }

    public byte[] getAadhaarDocument() {
        return aadhaarDocument;
    }

    public void setAadhaarDocument(byte[] aadhaarDocument) {
        this.aadhaarDocument = aadhaarDocument;
    }

    public String getBankFileName() {
        return bankFileName;
    }

    public void setBankFileName(String bankFileName) {
        this.bankFileName = bankFileName;
    }

    public String getBankContentType() {
        return bankContentType;
    }

    public void setBankContentType(String bankContentType) {
        this.bankContentType = bankContentType;
    }

    public byte[] getBankDocument() {
        return bankDocument;
    }

    public void setBankDocument(byte[] bankDocument) {
        this.bankDocument = bankDocument;
    }
}