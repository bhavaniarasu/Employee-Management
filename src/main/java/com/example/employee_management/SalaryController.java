package com.example.employee_management;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/salary")
@CrossOrigin
public class SalaryController {

    private final SalaryService salaryService;
    private final EmployeeRepository employeeRepository;

    public SalaryController(
            SalaryService salaryService,
            EmployeeRepository employeeRepository) {

        this.salaryService = salaryService;
        this.employeeRepository = employeeRepository;
    }

    // ===============================
    // GET SALARY
    // ===============================
    @GetMapping("/{id}/{month}")
    public SalaryResult getSalary(
            @PathVariable String id,
            @PathVariable String month) {

        SalaryResult result =
                salaryService.calculateSalary(id, month);

        if (result == null) {
            throw new RuntimeException("Employee not found");
        }
        
        return result;
    }

    // ===============================
    // FIX SALARY BY MANAGER
    // ===============================
    @PutMapping("/fix/{employeeId}")
    public ResponseEntity<?> fixSalary(
            @PathVariable String employeeId,
            @RequestParam double dailySalary,
            @RequestParam double attendanceSalary,
            @RequestParam double bonus) {

        Employee employee =
                employeeRepository.findByEmployeeId(employeeId);

        if (employee == null) {
            return ResponseEntity
                    .badRequest()
                    .body("Employee not found");
        }
        if (!"APPROVED".equalsIgnoreCase(employee.getStatus())) {
    return ResponseEntity
            .badRequest()
            .body("Salary cannot be fixed for this employee");
}
        // Daily Salary validation
        if (dailySalary <= 0) {
            return ResponseEntity
                    .badRequest()
                    .body("Daily salary must be greater than 0");
        }

        // Attendance Salary validation
        if (attendanceSalary < 0) {
            return ResponseEntity
                    .badRequest()
                    .body("Attendance salary cannot be negative");
        }

        // Bonus validation
        if (bonus < 0) {
            return ResponseEntity
                    .badRequest()
                    .body("Bonus cannot be negative");
        }

        // Save manager-fixed values
        employee.setDailySalary(dailySalary);
        employee.setAttendanceSalary(attendanceSalary);
        employee.setBonus(bonus);

        employeeRepository.save(employee);

        return ResponseEntity.ok(
                "Daily salary, attendance salary and bonus fixed successfully"
        );
    }
}
