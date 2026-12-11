package com.example.employee_management;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

public interface PFWithdrawalRequestRepository
        extends MongoRepository<PFWithdrawalRequest, String> {

    List<PFWithdrawalRequest> findByEmployeeIdOrderByRequestDateDesc(
            String employeeId);

    List<PFWithdrawalRequest> findAllByOrderByRequestDateDesc();

    Optional<PFWithdrawalRequest> findFirstByEmployeeIdOrderByRequestDateDesc(
            String employeeId);

    boolean existsByEmployeeIdAndStatus(
            String employeeId,
            String status);
}