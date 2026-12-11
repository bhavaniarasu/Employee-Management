package com.example.employee_management;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;
public interface UserRepository extends MongoRepository<User, String> {
    Optional<User> findByUsernameAndPassword(String username,String password);
    Optional<User> findByUsername(String username);
    Optional<User>findByUsernameIgnoreCase(String username);
    Optional<User>findByEmployeeId(String employeeId);
}