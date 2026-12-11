package com.example.employee_management;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.Optional;
public interface EmployeeDocumentRepository extends MongoRepository<EmployeeDocument, String> {
    Optional<EmployeeDocument> findByEmployeeId(String employeeId);
}