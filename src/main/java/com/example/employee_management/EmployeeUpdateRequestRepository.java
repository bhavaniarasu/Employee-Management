package com.example.employee_management;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

public interface EmployeeUpdateRequestRepository
        extends MongoRepository<EmployeeUpdateRequest, String> {

    List<EmployeeUpdateRequest>
    findByStatusIgnoreCase(String status);

    List<EmployeeUpdateRequest>
    findByEmployeeId(String employeeId);

    EmployeeUpdateRequest
    findFirstByEmployeeIdAndStatusIgnoreCaseOrderByRequestedAtDesc(
            String employeeId,
            String status
    );
}