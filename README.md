# Employee Management System

## Project Overview
The Employee Management System is a Java-based web application developed using Spring Boot and MongoDB. It helps manage employee information, attendance, salary, Provident Fund (PF), and employee-related activities.

## Technologies Used
- Java
- Spring Boot
- MongoDB
- HTML
- CSS
- JavaScript
- Maven
- Visual Studio Code

## Features

### 1. Employee Management
- Employee registration and login
- Unique employee ID generation
- View and update employee details
- Manager approval and rejection of employee requests

### 2. Login and Password Management
- Employee and manager login
- BCrypt password hashing
- Forgot Password functionality
- OTP-based password reset
- OTP expiry and resend restrictions
- Passwords are not stored as plain text.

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

**Important:** PF uses the same password as the employee login. There is no separate PF password. The entered password is verified against the BCrypt-hashed employee login password stored in the database.

### 6. Document Management
- Aadhaar document viewing
- Bank document viewing
- Employee document management

## Database Configuration

Database: `employee_management`

MongoDB connection:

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

For production, configure SMTP email settings and set:

```properties
app.otp.console-mode=false
```

## How to Run the Project

1. Install Java JDK.
2. Install and start MongoDB.
3. Open the project in Visual Studio Code.
4. Configure the MongoDB connection in `application.properties`.
5. Run the Spring Boot application.
6. Open the frontend login page in a browser.

Backend URL:

`http://localhost:8080`

## Project Structure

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
│   └── test/
│
├── mvnw
├── mvnw.cmd
├── pom.xml
├── README.md
└── .gitignore

## Project Purpose

This project was developed as an academic project to understand Java application development, Spring Boot, MongoDB integration, frontend development, employee management, and database operations.

## Note
This project is intended for learning and demonstration purposes. It is not designed as a production-ready HR system.
