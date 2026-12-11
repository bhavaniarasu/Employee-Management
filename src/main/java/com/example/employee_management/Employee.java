package com.example.employee_management;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "employees")
public class Employee {

    @Id
    private String id;

    private String firstName;
    private String lastName;
    private String dob;
    private int age;
    private String gender;
    private String nationality;
    private String education;
    private String skills;

    private String employmentType;
    private String experienceYears;

    private String aadhaar;
    private String pan;

    private String mobile;
    private String anotherMobile;
    private String email;

    private String city;
    private String address;
    private String pincode;

    private String photo;
    private String signature;

    private String accountHolder;
    private String accountNumber;
    private String bankName;
    private String ifsc;

    private String passbook;
    private String aadhaarDocument;
    private String educationDocument;
    private String experienceDocument;
    private String bankDocument;
    private String otherDocument;

    private double basicSalary;
    private double bonus;
    private double pfAmount;

    private int presentDays;
    private int completedMonths;

    private double deduction;
    private double netSalary;

    private boolean pfWithdrawn;
    private boolean resigned;

    private String leavingDate;
    private String leavingReason;

    private String employeeId;

    private String employeeType;
    private String status;

    private long registeredAt;

    private double dailySalary;
    private double attendanceSalary;

    private String employmentCategory;

    // Manager fixes this
    private String department;


    public Employee() {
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


    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }


    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }


    public String getDob() {
        return dob;
    }

    public void setDob(String dob) {
        this.dob = dob;
    }


    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }


    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }


    public String getNationality() {
        return nationality;
    }

    public void setNationality(String nationality) {
        this.nationality = nationality;
    }


    public String getEducation() {
        return education;
    }

    public void setEducation(String education) {
        this.education = education;
    }


    public String getSkills() {
        return skills;
    }

    public void setSkills(String skills) {
        this.skills = skills;
    }


    public String getEmploymentType() {
        return employmentType;
    }

    public void setEmploymentType(String employmentType) {
        this.employmentType = employmentType;
    }


    public String getExperienceYears() {
        return experienceYears;
    }

    public void setExperienceYears(String experienceYears) {
        this.experienceYears = experienceYears;
    }


    public String getAadhaar() {
        return aadhaar;
    }

    public void setAadhaar(String aadhaar) {
        this.aadhaar = aadhaar;
    }


    public String getPan() {
        return pan;
    }

    public void setPan(String pan) {
        this.pan = pan;
    }


    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }


    public String getAnotherMobile() {
        return anotherMobile;
    }

    public void setAnotherMobile(String anotherMobile) {
        this.anotherMobile = anotherMobile;
    }


    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }


    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }


    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }


    public String getPincode() {
        return pincode;
    }

    public void setPincode(String pincode) {
        this.pincode = pincode;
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


    public String getAccountHolder() {
        return accountHolder;
    }

    public void setAccountHolder(String accountHolder) {
        this.accountHolder = accountHolder;
    }


    public String getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }


    public String getBankName() {
        return bankName;
    }

    public void setBankName(String bankName) {
        this.bankName = bankName;
    }


    public String getIfsc() {
        return ifsc;
    }

    public void setIfsc(String ifsc) {
        this.ifsc = ifsc;
    }


    public String getPassbook() {
        return passbook;
    }

    public void setPassbook(String passbook) {
        this.passbook = passbook;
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


    public String getOtherDocument() {
        return otherDocument;
    }

    public void setOtherDocument(String otherDocument) {
        this.otherDocument = otherDocument;
    }


    public double getBasicSalary() {
        return basicSalary;
    }

    public void setBasicSalary(double basicSalary) {
        this.basicSalary = basicSalary;
    }


    public double getDailySalary() {
        return dailySalary;
    }

    public void setDailySalary(double dailySalary) {
        this.dailySalary = dailySalary;
    }


    public double getAttendanceSalary() {
        return attendanceSalary;
    }

    public void setAttendanceSalary(double attendanceSalary) {
        this.attendanceSalary = attendanceSalary;
    }


    public double getBonus() {
        return bonus;
    }

    public void setBonus(double bonus) {
        this.bonus = bonus;
    }


    public int getPresentDays() {
        return presentDays;
    }

    public void setPresentDays(int presentDays) {
        this.presentDays = presentDays;
    }


    public int getCompletedMonths() {
        return completedMonths;
    }

    public void setCompletedMonths(int completedMonths) {
        this.completedMonths = completedMonths;
    }


    public double getDeduction() {
        return deduction;
    }

    public void setDeduction(double deduction) {
        this.deduction = deduction;
    }


    public double getNetSalary() {
        return netSalary;
    }

    public void setNetSalary(double netSalary) {
        this.netSalary = netSalary;
    }


    public double getPfAmount() {
        return pfAmount;
    }

    public void setPfAmount(double pfAmount) {
        this.pfAmount = pfAmount;
    }


    public boolean isPfWithdrawn() {
        return pfWithdrawn;
    }

    public void setPfWithdrawn(boolean pfWithdrawn) {
        this.pfWithdrawn = pfWithdrawn;
    }


    public boolean isResigned() {
        return resigned;
    }

    public void setResigned(boolean resigned) {
        this.resigned = resigned;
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


    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }


    public long getRegisteredAt() {
        return registeredAt;
    }

    public void setRegisteredAt(long registeredAt) {
        this.registeredAt = registeredAt;
    }


    public String getEmployeeType() {
        return employeeType;
    }

    public void setEmployeeType(String employeeType) {
        this.employeeType = employeeType;
    }


    public String getEmploymentCategory() {
        return employmentCategory;
    }

    public void setEmploymentCategory(String employmentCategory) {
        this.employmentCategory = employmentCategory;
    }


    // =========================================================
    // DEPARTMENT
    // Manager fixes the department
    // =========================================================

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }
}