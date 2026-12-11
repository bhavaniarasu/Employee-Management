package com.example.employee_management;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import org.springframework.stereotype.Service;

@Service
public class SalaryService {

    private final AttendanceRepository attendanceRepository;
    private final EmployeeRepository employeeRepository;
    private final CompanyHolidayRepository holidayRepository;

    public SalaryService(
            AttendanceRepository attendanceRepository,
            EmployeeRepository employeeRepository,
            CompanyHolidayRepository holidayRepository) {

        this.attendanceRepository = attendanceRepository;
        this.employeeRepository = employeeRepository;
        this.holidayRepository = holidayRepository;
    }

    public SalaryResult calculateSalary(String employeeId, String month) {

        Employee employee =
                employeeRepository.findByEmployeeId(employeeId);

        if (employee == null) {
            return null;
        }

        YearMonth yearMonth = YearMonth.parse(month);

        LocalDate firstDay = yearMonth.atDay(1);
        LocalDate lastDay = yearMonth.atEndOfMonth();

        // =========================================
        // CALCULATE WORKING DAYS
        // =========================================

        int totalWorkingDays = 0;

        LocalDate currentDate = firstDay;

        while (!currentDate.isAfter(lastDay)) {

            // Sunday is holiday
            if (currentDate.getDayOfWeek() != DayOfWeek.SUNDAY) {

                String date = currentDate.toString();

                boolean isHoliday =
                        holidayRepository.existsByDate(date);

                if (!isHoliday) {
                    totalWorkingDays++;
                }
            }

            currentDate = currentDate.plusDays(1);
        }

        // =========================================
        // GET ATTENDANCE
        // =========================================

        List<Attendance> records =
                attendanceRepository
                        .findByEmployeeIdAndDateStartingWith(
                                employeeId,
                                month
                        );

        int presentDays = 0;
        int absentDays = 0;
        int leaveDays = 0;

        for (Attendance record : records) {

            String status = record.getStatus();

            if ("PRESENT".equalsIgnoreCase(status)) {

                presentDays++;

            } else if ("ABSENT".equalsIgnoreCase(status)) {

                absentDays++;

            } else if ("LEAVE".equalsIgnoreCase(status)) {

                leaveDays++;
            }
        }

        // =========================================
        // MANAGER FIXED VALUES
        // =========================================

        double dailySalary =
                employee.getDailySalary();

        double managerAttendanceSalary =
                employee.getAttendanceSalary();

        double bonus =
                employee.getBonus();

        // =========================================
        // SALARY BASED ON PRESENT DAYS
        // =========================================

        double attendanceBasedSalary =dailySalary * (presentDays+(leaveDays/4.0));

        // =========================================
        // ATTENDANCE SALARY
        // ONLY FOR FULL ATTENDANCE
        // =========================================

        double attendanceSalary = 0;

        if ((presentDays+leaveDays) == totalWorkingDays && totalWorkingDays > 0) {

            attendanceSalary =
                    managerAttendanceSalary;
        }

        // =========================================
        // PF - 12%
        // =========================================

        double pf =
                attendanceBasedSalary * 12 / 100;

        // =========================================
        // NET SALARY
        // =========================================

        double netSalary =
                attendanceBasedSalary
                + attendanceSalary
                + bonus
                - pf;

        // =========================================
        // BONUS MESSAGE
        // =========================================

        String bonusMessage;

        if (bonus > 0) {

            bonusMessage =
                    "Bonus fixed by Manager: ₹"
                    + String.format("%.2f", bonus);

        } else {

            bonusMessage =
                    "No bonus fixed by Manager.";
        }

        // =========================================
        // RETURN RESULT
        // =========================================

        return new SalaryResult(
                employee.getEmployeeId(),

                employee.getFirstName()
                        + " "
                        + employee.getLastName(),

                dailySalary,

                totalWorkingDays,

                presentDays,

                absentDays,

                leaveDays,

                attendanceBasedSalary,

                attendanceSalary,

                bonus,

                bonusMessage,

                pf,

                netSalary
        );
    }
}