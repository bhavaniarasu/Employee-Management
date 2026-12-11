
package com.example.employee_management;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/pf")
@CrossOrigin
public class PFController {

    private final EmployeeRepository employeeRepository;
    private final AttendanceRepository attendanceRepository;
    private final UserRepository userRepository;
    private final CompanyHolidayRepository holidayRepository;
    private final PasswordEncoder passwordEncoder;

    public PFController(
            EmployeeRepository employeeRepository,
            AttendanceRepository attendanceRepository,
            UserRepository userRepository,
            CompanyHolidayRepository holidayRepository,
            PasswordEncoder passwordEncoder) {

        this.employeeRepository = employeeRepository;
        this.attendanceRepository = attendanceRepository;
        this.userRepository = userRepository;
        this.holidayRepository = holidayRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping("/verify")
    public PFResponse verifyPF(@RequestBody PFRequest request) {

        Optional<User> user =
                userRepository.findByEmployeeId(request.getEmployeeId());

        if (user.isEmpty()) {
            return new PFResponse(false, "Employee ID not found",
                    null, null, 0, 0, 0, 0);
        }

        User loggedUser = user.get();

        if (!"EMPLOYEE".equalsIgnoreCase(loggedUser.getRole())) {
            return new PFResponse(false, "Employee login required",
                    null, null, 0, 0, 0, 0);
        }

        // Verify login password using BCrypt
        if (loggedUser.getPassword() == null
                || request.getPassword() == null
                || !passwordEncoder.matches(
                        request.getPassword(),
                        loggedUser.getPassword())) {

            return new PFResponse(false, "Invalid password",
                    null, null, 0, 0, 0, 0);
        }

        Employee employee =
                employeeRepository.findByEmployeeId(request.getEmployeeId());

        if (employee == null) {
            return new PFResponse(false, "Employee not found",
                    null, null, 0, 0, 0, 0);
        }

        if (!"APPROVED".equalsIgnoreCase(employee.getStatus())
                || !"OLD".equalsIgnoreCase(employee.getEmployeeType())) {

            return new PFResponse(false,
                    "PF is available only after employee approval",
                    employee.getEmployeeId(),
                    employee.getFirstName() + " " + employee.getLastName(),
                    0, 0, 0, 0);
        }

        double dailySalary = employee.getDailySalary();
        double managerAttendanceSalary = employee.getAttendanceSalary();
        double bonus = employee.getBonus();

        if (dailySalary <= 0) {
            return new PFResponse(false,
                    "Daily salary has not been fixed by the manager",
                    employee.getEmployeeId(),
                    employee.getFirstName() + " " + employee.getLastName(),
                    0, 0, 0, 0);
        }

        String month = request.getMonth();

        if (month == null || month.isBlank()) {
            return new PFResponse(false, "Month is required",
                    employee.getEmployeeId(),
                    employee.getFirstName() + " " + employee.getLastName(),
                    0, 0, 0, 0);
        }

        YearMonth yearMonth;

        try {
            yearMonth = YearMonth.parse(month);
        } catch (Exception e) {
            return new PFResponse(false,
                    "Invalid month format. Use YYYY-MM",
                    employee.getEmployeeId(),
                    employee.getFirstName() + " " + employee.getLastName(),
                    0, 0, 0, 0);
        }

        int totalWorkingDays = 0;

        LocalDate currentDate = yearMonth.atDay(1);
        LocalDate lastDay = yearMonth.atEndOfMonth();

        while (!currentDate.isAfter(lastDay)) {

            if (currentDate.getDayOfWeek() != DayOfWeek.SUNDAY) {

                String date = currentDate.toString();

                boolean isHoliday = holidayRepository.existsByDate(date);

                if (!isHoliday) {
                    totalWorkingDays++;
                }
            }

            currentDate = currentDate.plusDays(1);
        }

        List<Attendance> attendanceList =
                attendanceRepository.findByEmployeeIdAndDateStartingWith(
                        request.getEmployeeId(), month);

        int presentDays = 0;

        for (Attendance attendance : attendanceList) {

            if (attendance.getStatus() != null
                    && attendance.getStatus().trim()
                            .equalsIgnoreCase("PRESENT")) {
                presentDays++;
            }
        }

        double attendanceBasedSalary = dailySalary * presentDays;

        double attendanceSalary = 0;

        if (presentDays == totalWorkingDays && totalWorkingDays > 0) {
            attendanceSalary = managerAttendanceSalary;
        }

        double pf = attendanceBasedSalary * 0.12;

        double netSalary =
                attendanceBasedSalary + attendanceSalary + bonus - pf;

        return new PFResponse(
                true,
                "PF details loaded successfully",
                employee.getEmployeeId(),
                employee.getFirstName() + " " + employee.getLastName(),
                dailySalary,
                presentDays,
                netSalary,
                pf
        );
    }
}
