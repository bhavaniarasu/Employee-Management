
package com.example.employee_management;

import java.time.LocalDateTime;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "resignations")
public class Resignation {

    @Id
    private String id;

    private String employeeId;
    private String employeeName;
    private String letterFileName;
    private String letterContentType;
    private String letterData;
    private LocalDateTime submittedAt;
    private String status = "PENDING";
    private String leavingDate;
    private String leavingReason;

    public Resignation() {}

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

    public String getLetterFileName() {
        return letterFileName;
    }

    public void setLetterFileName(String letterFileName) {
        this.letterFileName = letterFileName;
    }

    public String getLetterContentType() {
        return letterContentType;
    }

    public void setLetterContentType(String letterContentType) {
        this.letterContentType = letterContentType;
    }

    public String getLetterData() {
        return letterData;
    }

    public void setLetterData(String letterData) {
        this.letterData = letterData;
    }

    public LocalDateTime getSubmittedAt() {
        return submittedAt;
    }

    public void setSubmittedAt(LocalDateTime submittedAt) {
        this.submittedAt = submittedAt;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getLeavingDate() {
        return leavingDate;
    }

    public void setLeavingDate(String leavingDate) {
        this.leavingDate = leavingDate;
    }

    public String getLeavingReason() {
        return leavingReason;
    }

    public void setLeavingReason(String leavingReason) {
        this.leavingReason = leavingReason;
    }
}
