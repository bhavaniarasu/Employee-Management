# Employee Management System

## Project Overview

The Employee Management System is a web-based application developed using Java, Spring Boot, and MongoDB. It is designed to manage employee information, attendance, salary, Provident Fund (PF), and employee-related activities.

The application provides separate login portals for Employees and Managers.

## Technologies Used

- Java
- Spring Boot
- MongoDB
- HTML
- CSS
- JavaScript
- Maven
- Visual Studio Code

## Login Modules

### 1. Employee Login

Employees can access their personal dashboard after login.

Features:
- Employee login
- View personal details
- Update personal information
- View attendance records
- View salary details
- View PF details and balance
- Submit PF withdrawal requests
- View Aadhaar and bank documents
- Forgot Password using OTP

### 2. Manager Login

Managers can access the management dashboard.

Features:
- Manager login
- View and manage employee details
- Approve or reject employee requests
- Manage employee attendance
- Manage salary information
- View and manage PF withdrawal requests
- Approve or reject PF withdrawal requests
- View employee documents

## Main Features

### 1. Employee Management
- Employee registration
- Unique employee ID generation
- Employee details management
- Update employee information
- Manager approval and rejection

### 2. Authentication and Password Management
- Separate Employee and Manager login pages
- BCrypt password hashing
- Forgot Password functionality
- OTP-based password reset
- OTP expiry and resend restrictions
- Passwords are stored as hashed values instead of plain text.

### 3. Attendance Management
- Employee attendance tracking
- Attendance records
- Manager attendance management

### 4. Salary Management
- Employee salary details
- Salary information management

### 5. Provident Fund (PF) Management
- Employee PF details
- PF balance calculation
- PF withdrawal requests
- Manager approval or rejection of withdrawal requests
- PF password verification

**PF Password Information:**

PF uses the same password as the Employee Login. There is no separate PF password. The entered password is verified against the BCrypt-hashed employee login password stored in the database.

### 6. Document Management
- Aadhaar document viewing
- Bank document viewing
- Employee document management

## Database Configuration

**Database Name:** `employee_management`

MongoDB connection configuration:

```properties
spring.mongodb.uri=mongodb://localhost:27017/employee_management
```

Make sure MongoDB is running before starting the application.

## OTP Configuration

For local development and testing, OTPs can be displayed in the VS Code terminal.

```properties
app.otp.console-mode=true
```

**Note:** Console mode is only for local testing. OTPs displayed in the terminal are not real email delivery.

For actual email delivery, configure valid SMTP settings and set:

```properties
app.otp.console-mode=false
```

## How to Run the Project

### Prerequisites
- Java JDK
- MongoDB
- Visual Studio Code

### Steps

1. Install Java JDK.
2. Install and start MongoDB.
3. Open the project in Visual Studio Code.
4. Configure MongoDB connection details in `application.properties`.
5. Run the Spring Boot application.
6. Open the frontend login page in a browser.
7. Use the Employee Login or Manager Login page.

**Backend URL:**

`http://localhost:8080`

## Project Structure

```text
employee-management/
│
├── .mvn/
│   └── wrapper/
│       └── maven-wrapper.properties
│
├── src/
│   ├── main/
│   │   ├── java/
│   │   └── resources/
│   │
│   └── test/
│
├── mvnw
├── mvnw.cmd
├── pom.xml
├── README.md
└── .gitignore
```

## Project Purpose

This project was developed as an academic project to gain practical knowledge of Java application development, Spring Boot, MongoDB integration, frontend development, employee management, attendance tracking, salary management, and PF operations.

## Future Enhancements

- Improved authentication and authorization
- Email-based OTP delivery
- Enhanced dashboard and reporting
- Additional employee management features

## Note

This project is intended for academic and learning purposes. It is a demonstration project and is not designed as a production-ready HR management system.
