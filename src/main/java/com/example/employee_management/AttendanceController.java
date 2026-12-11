
package com.example.employee_management;

import java.util.List;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/attendance")
@CrossOrigin
public class AttendanceController {

    private final AttendanceRepository repository;

    public AttendanceController(AttendanceRepository repository) {
        this.repository = repository;
    }

    @PostMapping
    public Attendance addAttendance(
            @RequestBody Attendance attendance) {

        Attendance existing = repository
                .findByEmployeeIdAndDate(
                        attendance.getEmployeeId(),
                        attendance.getDate())
                .orElse(null);

        if (existing != null) {
            existing.setEmployeeName(attendance.getEmployeeName());
            existing.setStatus(attendance.getStatus());
            return repository.save(existing);
        }

        return repository.save(attendance);
    }

    @GetMapping
    public List<Attendance> getAllAttendance() {
        return repository.findAll();
    }

    @GetMapping("/employee/{employeeId}")
    public List<Attendance> getEmployeeAttendance(
            @PathVariable String employeeId) {

        return repository.findByEmployeeId(employeeId);
    }

    @GetMapping("/employee/{employeeId}/month/{month}")
    public List<Attendance> getMonthlyAttendance(
            @PathVariable String employeeId,
            @PathVariable String month) {

        return repository.findByEmployeeIdAndDateStartingWith(
                employeeId, month);
    }

    @PutMapping("/{id}")
    public Attendance updateAttendance(
            @PathVariable String id,
            @RequestBody Attendance attendance) {

        attendance.setId(id);
        return repository.save(attendance);
    }

    @DeleteMapping("/{id}")
    public String deleteAttendance(@PathVariable String id) {

        repository.deleteById(id);

        return "Attendance deleted successfully";
    }
}
