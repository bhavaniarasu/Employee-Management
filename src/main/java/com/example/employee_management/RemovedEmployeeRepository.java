package com.example.employee_management;

import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface RemovedEmployeeRepository
        extends MongoRepository<RemovedEmployee, String> {

    Optional<RemovedEmployee> findByEmployeeId(String employeeId);
}