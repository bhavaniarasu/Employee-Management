package com.example.employee_management;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

public interface EmployeeRepository
        extends MongoRepository<Employee, String> {
    Employee findTopByIdStartingWithOrderByIdDesc(
            String prefix
    );

    @Query("{\"firstName\": /^\\Q?0\\E$/i, \"lastName\": /^\\Q?1\\E$/i}")
    Employee findByFirstNameIgnoreCaseAndLastNameIgnoreCase(
            String firstName,
            String lastName
    );
    Employee findByEmployeeId(
            String employeeId
    );
    Employee findByEmailIgnoreCase(
            String email
    );
    List<Employee> findByStatus(
            String status
    );
}