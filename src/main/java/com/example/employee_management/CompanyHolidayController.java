package com.example.employee_management;
import java.util.List;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/holidays")
@CrossOrigin
public class CompanyHolidayController {
    private final CompanyHolidayRepository repository;
    public CompanyHolidayController(CompanyHolidayRepository repository) {
        this.repository = repository;
    }
    @PostMapping
    public CompanyHoliday addHoliday(@RequestBody CompanyHoliday holiday) {
        return repository.save(holiday);
    }
    @GetMapping
    public List<CompanyHoliday> getAllHolidays() {
        return repository.findAll();
    }
    @DeleteMapping("/{id}")
    public String deleteHoliday(@PathVariable String id) {
        repository.deleteById(id);
        return "Holiday deleted successfully";
}}