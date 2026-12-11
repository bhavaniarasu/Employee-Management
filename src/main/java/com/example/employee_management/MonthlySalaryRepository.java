package com.example.employee_management;

import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

public interface MonthlySalaryRepository
        extends MongoRepository<MonthlySalary, String> {

    Optional<MonthlySalary> findByEmployeeIdAndMonth(
            String employeeId,
            String month
    );
}