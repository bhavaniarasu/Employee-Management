package com.example.employee_management;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

public interface ResignationRepository
        extends MongoRepository<Resignation, String> {

    List<Resignation> findAllByOrderBySubmittedAtDesc();

    List<Resignation> findByStatusOrderBySubmittedAtDesc(String status);

    Resignation findTopByEmployeeIdAndStatusOrderBySubmittedAtDesc(
            String employeeId,
            String status
    );
}
