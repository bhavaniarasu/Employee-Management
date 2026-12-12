package com.example.employee_management;

import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/monthly-salary")
@CrossOrigin
public class MonthlySalaryController {

    private final MonthlySalaryRepository monthlySalaryRepository;
    private final EmployeeRepository employeeRepository;
    private final SalaryService salaryService;

    public MonthlySalaryController(
            MonthlySalaryRepository monthlySalaryRepository,
            EmployeeRepository employeeRepository,
            SalaryService salaryService) {

        this.monthlySalaryRepository = monthlySalaryRepository;
        this.employeeRepository = employeeRepository;
        this.salaryService = salaryService;
    }


    /*
     * MANAGER APPROVES MONTHLY SALARY
     *
     * POST:
     * /monthly-salary/approve/EMP0001/2026-10
     */
    @PostMapping("/approve/{employeeId}/{month}")
    public ResponseEntity<?> approveSalary(
            @PathVariable String employeeId,
            @PathVariable String month) {

        try {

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
            .body("Salary cannot be approved for this employee");
}

            if (month == null || month.trim().isEmpty()) {

                return ResponseEntity
                        .badRequest()
                        .body("Salary month is required");
            }


            /*
             * Calculate salary using the existing
             * SalaryService.
             */
            SalaryResult result =
                    salaryService.calculateSalary(
                            employeeId,
                            month
                    );


            if (result == null) {

                return ResponseEntity
                        .badRequest()
                        .body("Salary could not be calculated");
            }


            /*
             * Check whether this employee already
             * has a salary record for this month.
             */
            Optional<MonthlySalary> existing =
                    monthlySalaryRepository
                            .findByEmployeeIdAndMonth(
                                    employeeId,
                                    month
                            );


            MonthlySalary monthlySalary;


            if (existing.isPresent()) {

                monthlySalary =
                        existing.get();

            } else {

                monthlySalary =
                        new MonthlySalary();
            }


            /*
             * Save salary details
             */
            monthlySalary.setEmployeeId(
                    result.getEmployeeId()
            );

            monthlySalary.setEmployeeName(
                    result.getEmployeeName()
            );

            monthlySalary.setMonth(month);

            monthlySalary.setDailySalary(
                    result.getDailySalary()
            );

            monthlySalary.setTotalWorkingDays(
                    result.getTotalWorkingDays()
            );

            monthlySalary.setPresentDays(
                    result.getPresentDays()
            );

            monthlySalary.setAbsentDays(
                    result.getAbsentDays()
            );

            monthlySalary.setLeaveDays(
                    result.getLeaveDays()
            );

            monthlySalary.setAttendanceBasedSalary(
                    result.getAttendanceBasedSalary()
            );

            monthlySalary.setAttendanceSalary(
                    result.getAttendanceSalary()
            );

            monthlySalary.setBonus(
                    result.getBonus()
            );

            monthlySalary.setPf(
                    result.getPf()
            );

            monthlySalary.setNetSalary(
                    result.getNetSalary()
            );

            monthlySalary.setBonusMessage(
                    result.getBonusMessage()
            );


            /*
             * VERY IMPORTANT
             *
             * Salary becomes visible to employee
             * only after this status is APPROVED.
             */
            monthlySalary.setStatus("APPROVED");

            monthlySalary.setApprovedAt(
                    LocalDateTime.now()
            );


            MonthlySalary saved =
                    monthlySalaryRepository.save(
                            monthlySalary
                    );


            return ResponseEntity.ok(saved);

        } catch (Exception e) {

            e.printStackTrace();

            return ResponseEntity
                    .internalServerError()
                    .body(
                            "Error while approving salary: "
                                    + e.getMessage()
                    );
        }
    }


    /*
     * EMPLOYEE CHECKS MONTHLY SALARY
     *
     * GET:
     * /monthly-salary/EMP0001/2026-10
     */
    @GetMapping("/{employeeId}/{month}")
    public ResponseEntity<?> getMonthlySalary(
            @PathVariable String employeeId,
            @PathVariable String month) {

        Optional<MonthlySalary> salary =
                monthlySalaryRepository
                        .findByEmployeeIdAndMonth(
                                employeeId,
                                month
                        );


        if (salary.isEmpty()) {

            return ResponseEntity
                    .notFound()
                    .build();
        }


        MonthlySalary record =
                salary.get();


        /*
         * Employee can receive salary details
         * ONLY when Manager approved.
         */
        if (!"APPROVED".equalsIgnoreCase(
                record.getStatus())) {

            return ResponseEntity
                    .status(403)
                    .body(
                            "Salary has not been approved by Manager yet."
                    );
        }


        return ResponseEntity.ok(record);
    }
}
