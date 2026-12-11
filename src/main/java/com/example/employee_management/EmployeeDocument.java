package com.example.employee_management;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "employee_documents")
public class EmployeeDocument {

    @Id
    private String id;

    private String employeeId;

    private String photo;

    private String signature;

    private String aadhaarDocument;

    private String educationDocument;

    private String experienceDocument;

    private String bankDocument;

    private String resumeDocument;

    private String otherDocument;

    public EmployeeDocument() {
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

    public String getPhoto() {
        return photo;
    }

    public void setPhoto(String photo) {
        this.photo = photo;
    }

    public String getSignature() {
        return signature;
    }

    public void setSignature(String signature) {
        this.signature = signature;
    }

    public String getAadhaarDocument() {
        return aadhaarDocument;
    }

    public void setAadhaarDocument(String aadhaarDocument) {
        this.aadhaarDocument = aadhaarDocument;
    }

    public String getEducationDocument() {
        return educationDocument;
    }

    public void setEducationDocument(String educationDocument) {
        this.educationDocument = educationDocument;
    }

    public String getExperienceDocument() {
        return experienceDocument;
    }

    public void setExperienceDocument(String experienceDocument) {
        this.experienceDocument = experienceDocument;
    }

    public String getBankDocument() {
        return bankDocument;
    }

    public void setBankDocument(String bankDocument) {
        this.bankDocument = bankDocument;
    }

    public String getResumeDocument() {
        return resumeDocument;
    }

    public void setResumeDocument(String resumeDocument) {
        this.resumeDocument = resumeDocument;
    }

    public String getOtherDocument() {
        return otherDocument;
    }

    public void setOtherDocument(String otherDocument) {
        this.otherDocument = otherDocument;
    }
}