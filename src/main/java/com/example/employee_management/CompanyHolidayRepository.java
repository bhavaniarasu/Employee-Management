package com.example.employee_management;
import org.springframework.data.mongodb.repository.MongoRepository;
public interface CompanyHolidayRepository extends MongoRepository<CompanyHoliday, String> {
    boolean existsByDate(String date);
}