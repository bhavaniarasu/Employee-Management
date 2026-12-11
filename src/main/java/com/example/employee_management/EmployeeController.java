package com.example.employee_management;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/employees")
@CrossOrigin
public class EmployeeController {

    private final EmployeeRepository repository;
    private final UserRepository userRepository;
    private final RemovedEmployeeRepository removedEmployeeRepository;

    public EmployeeController(
            EmployeeRepository repository,
            UserRepository userRepository,
            RemovedEmployeeRepository removedEmployeeRepository) {
        this.repository = repository;
        this.userRepository = userRepository;
        this.removedEmployeeRepository = removedEmployeeRepository;
    }

    @PostMapping
    public ResponseEntity<?> createEmployee(@RequestBody Employee employee) {
        try {
            Employee lastEmployee =
                    repository.findTopByIdStartingWithOrderByIdDesc("EMP");

            int nextNumber = 1;

            if (lastEmployee != null && lastEmployee.getEmployeeId() != null) {
                try {
                    String lastId = lastEmployee.getEmployeeId();
                    nextNumber = Integer.parseInt(lastId.substring(3)) + 1;
                } catch (Exception e) {
                    nextNumber = 1;
                }
            }

            String employeeId = String.format("EMP%04d", nextNumber);

            employee.setId(employeeId);
            employee.setEmployeeId(employeeId);
            employee.setStatus("PENDING");
            employee.setEmployeeType("NEW");
            employee.setEmploymentCategory(null);
            employee.setDepartment(null);
            employee.setBasicSalary(0);
            employee.setRegisteredAt(System.currentTimeMillis());

            Employee savedEmployee = repository.save(employee);

            if (employee.getEmail() != null
                    && !employee.getEmail().trim().isEmpty()) {
                Optional<User> userOptional =
                        userRepository.findByUsernameIgnoreCase(
                                employee.getEmail().trim());

                if (userOptional.isPresent()) {
                    User user = userOptional.get();
                    user.setEmployeeId(employeeId);
                    user.setEmployeeType("NEW");
                    userRepository.save(user);
                }
            }

            return ResponseEntity.ok(savedEmployee);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError()
                    .body("Error while registering employee: " + e.getMessage());
        }
    }

    @GetMapping
    public ResponseEntity<List<Employee>> getAllEmployees() {
        return ResponseEntity.ok(repository.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getEmployeeById(@PathVariable String id) {
        Optional<Employee> employee = repository.findById(id);

        if (employee.isPresent()) {
            return ResponseEntity.ok(employee.get());
        }

        return ResponseEntity.notFound().build();
    }

    @GetMapping("/employee-id/{employeeId}")
    public ResponseEntity<?> getEmployeeByEmployeeId(
            @PathVariable String employeeId) {
        Employee employee = repository.findByEmployeeId(employeeId);

        if (employee == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(employee);
    }

    @GetMapping("/removed/{employeeId}")
    public ResponseEntity<?> getRemovedEmployee(
            @PathVariable String employeeId) {
        Optional<RemovedEmployee> removedEmployee =
                removedEmployeeRepository.findByEmployeeId(employeeId);

        if (removedEmployee.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(removedEmployee.get());
    }

    @GetMapping("/email/{email}")
    public ResponseEntity<?> getEmployeeByEmail(@PathVariable String email) {
        Employee employee = repository.findByEmailIgnoreCase(email);

        if (employee == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(employee);
    }

    @GetMapping("/name/{name}")
    public ResponseEntity<?> getEmployeeByName(@PathVariable String name) {
        List<Employee> employees = repository.findAll();
        List<Employee> result = new ArrayList<>();

        for (Employee employee : employees) {
            String fullName =
                    (employee.getFirstName() == null ? "" : employee.getFirstName())
                    + " "
                    + (employee.getLastName() == null ? "" : employee.getLastName());

            if (fullName.trim().equalsIgnoreCase(name.trim())) {
                result.add(employee);
            }
        }

        return ResponseEntity.ok(result);
    }

    @GetMapping("/pending")
    public ResponseEntity<List<Employee>> getPendingEmployees() {
        return ResponseEntity.ok(repository.findByStatus("PENDING"));
    }

    @PutMapping("/approve/{employeeId}")
    public ResponseEntity<?> approveEmployee(
            @PathVariable String employeeId,
            @RequestParam double basicSalary) {
        try {
            if (basicSalary <= 0) {
                return ResponseEntity.badRequest()
                        .body("Basic salary must be greater than 0");
            }

            Employee employee = repository.findByEmployeeId(employeeId);

            if (employee == null) {
                return ResponseEntity.notFound().build();
            }

            if ("REMOVED".equalsIgnoreCase(employee.getStatus())) {
                return ResponseEntity.badRequest()
                        .body("Removed employees cannot be approved");
            }

            employee.setStatus("APPROVED");
            employee.setEmployeeType("OLD");
            employee.setBasicSalary(basicSalary);

            Employee savedEmployee = repository.save(employee);

            Optional<User> userOptional =
                    userRepository.findByEmployeeId(employeeId);

            if (userOptional.isEmpty()
                    && employee.getEmail() != null
                    && !employee.getEmail().trim().isEmpty()) {
                userOptional = userRepository.findByUsernameIgnoreCase(
                        employee.getEmail().trim());
            }

            if (userOptional.isPresent()) {
                User user = userOptional.get();
                user.setEmployeeId(employeeId);
                user.setEmployeeType("OLD");
                userRepository.save(user);
            }

            return ResponseEntity.ok(savedEmployee);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError()
                    .body("Error while approving employee: " + e.getMessage());
        }
    }

    @PutMapping("/reject/{employeeId}")
    public ResponseEntity<?> rejectEmployee(@PathVariable String employeeId) {
        try {
            Employee employee = repository.findByEmployeeId(employeeId);

            if (employee == null) {
                return ResponseEntity.notFound().build();
            }

            if ("REMOVED".equalsIgnoreCase(employee.getStatus())) {
                return ResponseEntity.badRequest()
                        .body("Removed employees cannot be rejected");
            }

            employee.setStatus("REJECTED");
            employee.setEmployeeType("NEW");
            employee.setBasicSalary(0);

            Employee savedEmployee = repository.save(employee);

            Optional<User> userOptional =
                    userRepository.findByEmployeeId(employeeId);

            if (userOptional.isEmpty()
                    && employee.getEmail() != null
                    && !employee.getEmail().trim().isEmpty()) {
                userOptional = userRepository.findByUsernameIgnoreCase(
                        employee.getEmail().trim());
            }

            if (userOptional.isPresent()) {
                User user = userOptional.get();
                user.setEmployeeId(employeeId);
                user.setEmployeeType("NEW");
                userRepository.save(user);
            }

            return ResponseEntity.ok(savedEmployee);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError()
                    .body("Error while rejecting employee: " + e.getMessage());
        }
    }

    @GetMapping("/manager/all")
    public ResponseEntity<List<Map<String, Object>>> getAllEmployeesForManager() {
        List<Employee> employees = repository.findAll();
        List<Map<String, Object>> result = new ArrayList<>();

        for (Employee employee : employees) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("employee", employee);

            User user = null;

            if (employee.getEmployeeId() != null) {
                Optional<User> userOptional =
                        userRepository.findByEmployeeId(employee.getEmployeeId());

                if (userOptional.isPresent()) {
                    user = userOptional.get();
                }
            }

            if (user == null
                    && employee.getEmail() != null
                    && !employee.getEmail().trim().isEmpty()) {
                Optional<User> userOptional =
                        userRepository.findByUsernameIgnoreCase(
                                employee.getEmail().trim());

                if (userOptional.isPresent()) {
                    user = userOptional.get();
                }
            }

            if (user != null) {
                item.put("username", user.getUsername());
                item.put("userId", user.getId());
                item.put("userRole", user.getRole());
                item.put("userEmployeeType", user.getEmployeeType());
            } else {
                item.put("username", employee.getEmail());
                item.put("userId", null);
                item.put("userRole", null);
                item.put("userEmployeeType", null);
            }

            result.add(item);
        }

        return ResponseEntity.ok(result);
    }

    @PutMapping("/change-to-old/{employeeId}")
    public ResponseEntity<?> changeEmployeeToOld(
            @PathVariable String employeeId) {
        try {
            Employee employee = repository.findByEmployeeId(employeeId);

            if (employee == null) {
                return ResponseEntity.notFound().build();
            }

            if ("REMOVED".equalsIgnoreCase(employee.getStatus())) {
                return ResponseEntity.badRequest()
                        .body("Removed employees cannot be changed to OLD");
            }

            employee.setEmployeeType("OLD");
            Employee savedEmployee = repository.save(employee);

            Optional<User> userOptional =
                    userRepository.findByEmployeeId(employeeId);

            if (userOptional.isEmpty()
                    && employee.getEmail() != null
                    && !employee.getEmail().trim().isEmpty()) {
                userOptional = userRepository.findByUsernameIgnoreCase(
                        employee.getEmail().trim());
            }

            if (userOptional.isPresent()) {
                User user = userOptional.get();
                user.setEmployeeId(employeeId);
                user.setEmployeeType("OLD");
                userRepository.save(user);
            }

            return ResponseEntity.ok(savedEmployee);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError()
                    .body("Error while changing employee type: " + e.getMessage());
        }
    }

    @PutMapping("/change-employment-category/{employeeId}")
    public ResponseEntity<?> changeEmploymentCategory(
            @PathVariable String employeeId,
            @RequestParam String employmentCategory) {
        try {
            Employee employee = repository.findByEmployeeId(employeeId);

            if (employee == null) {
                return ResponseEntity.badRequest().body("Employee not found");
            }

            if ("REMOVED".equalsIgnoreCase(employee.getStatus())) {
                return ResponseEntity.badRequest()
                        .body("Removed employees cannot be updated");
            }

            if (!"PERMANENT".equalsIgnoreCase(employmentCategory)
                    && !"TEMPORARY".equalsIgnoreCase(employmentCategory)) {
                return ResponseEntity.badRequest()
                        .body("Employment category must be PERMANENT or TEMPORARY");
            }

            employee.setEmploymentCategory(employmentCategory.toUpperCase());
            return ResponseEntity.ok(repository.save(employee));

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError()
                    .body("Error while changing employment category: " + e.getMessage());
        }
    }

    @PutMapping("/fix-department/{employeeId}")
    public ResponseEntity<?> fixDepartment(
            @PathVariable String employeeId,
            @RequestParam String department) {
        try {
            Employee employee = repository.findByEmployeeId(employeeId);

            if (employee == null) {
                return ResponseEntity.badRequest().body("Employee not found");
            }

            if ("REMOVED".equalsIgnoreCase(employee.getStatus())) {
                return ResponseEntity.badRequest()
                        .body("Removed employees cannot be updated");
            }

            if (department == null || department.trim().isEmpty()) {
                return ResponseEntity.badRequest()
                        .body("Department cannot be empty");
            }

            String fixedDepartment = department.trim();

            if (!fixedDepartment.equals("Software Development Engineering")
                    && !fixedDepartment.equals("Quality Assurance & Testing")
                    && !fixedDepartment.equals("UI / UX Design")
                    && !fixedDepartment.equals("Data Science & Analytics")
                    && !fixedDepartment.equals("IT Infrastructure & DevOps")
                    && !fixedDepartment.equals("Cyber Security")
                    && !fixedDepartment.equals("Technical Support & Help Desk")
                    && !fixedDepartment.equals("Product / Project Management")
                    && !fixedDepartment.equals("Human Resources")
                    && !fixedDepartment.equals("Sales & Marketing")) {
                return ResponseEntity.badRequest()
                        .body("Invalid department. Please select a valid company department.");
            }

            employee.setDepartment(fixedDepartment);
            return ResponseEntity.ok(repository.save(employee));

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError()
                    .body("Error while fixing department: " + e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateEmployee(
            @PathVariable String id,
            @RequestBody Employee updatedEmployee) {
        Optional<Employee> optional = repository.findById(id);

        if (optional.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Employee employee = optional.get();

        if ("REMOVED".equalsIgnoreCase(employee.getStatus())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Removed employees cannot be updated");
        }

        updatedEmployee.setId(employee.getId());

        if (updatedEmployee.getEmployeeId() == null) {
            updatedEmployee.setEmployeeId(employee.getEmployeeId());
        }

        updatedEmployee.setDepartment(employee.getDepartment());

        return ResponseEntity.ok(repository.save(updatedEmployee));
    }

    @PutMapping("/employee-id/{employeeId}")
    public ResponseEntity<?> updateByEmployeeId(
            @PathVariable String employeeId,
            @RequestBody Employee updatedEmployee) {
        Employee employee = repository.findByEmployeeId(employeeId);

        if (employee == null) {
            return ResponseEntity.notFound().build();
        }

        if ("REMOVED".equalsIgnoreCase(employee.getStatus())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Removed employees cannot be updated");
        }

        updatedEmployee.setId(employee.getId());
        updatedEmployee.setEmployeeId(employeeId);

        if (updatedEmployee.getStatus() == null) {
            updatedEmployee.setStatus(employee.getStatus());
        }

        if (updatedEmployee.getEmployeeType() == null) {
            updatedEmployee.setEmployeeType(employee.getEmployeeType());
        }

        if (updatedEmployee.getEmploymentCategory() == null) {
            updatedEmployee.setEmploymentCategory(
                    employee.getEmploymentCategory());
        }

        if (updatedEmployee.getDepartment() == null
                || updatedEmployee.getDepartment().trim().isEmpty()) {
            updatedEmployee.setDepartment(employee.getDepartment());
        }

        if (updatedEmployee.getBasicSalary() == 0
                && employee.getBasicSalary() > 0) {
            updatedEmployee.setBasicSalary(employee.getBasicSalary());
        }

        return ResponseEntity.ok(repository.save(updatedEmployee));
    }

    @PutMapping("/manager/remove/{employeeId}")
    public ResponseEntity<?> removeEmployee(
            @PathVariable String employeeId,
            @RequestParam(required = false) String reason,
            @RequestParam(required = false) String removedBy) {

        Employee employee = repository.findByEmployeeId(employeeId);

        if (employee == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Employee not found");
        }

        if ("REMOVED".equalsIgnoreCase(employee.getStatus())) {
            return ResponseEntity.badRequest()
                    .body("Employee already removed");
        }

        RemovedEmployee removed = new RemovedEmployee();

        removed.setEmployeeId(employee.getEmployeeId());
        removed.setFirstName(employee.getFirstName());
        removed.setLastName(employee.getLastName());
        removed.setEmail(employee.getEmail());
        removed.setMobile(employee.getMobile());
        removed.setDepartment(employee.getDepartment());
        removed.setStatus("REMOVED");
        removed.setRemovalDate(java.time.LocalDate.now().toString());
        removed.setRemovalReason(reason);
        removed.setRemovedBy(removedBy);

        removedEmployeeRepository.save(removed);

        employee.setStatus("REMOVED");
        repository.save(employee);

        return ResponseEntity.ok("Employee removed successfully");
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteEmployee(@PathVariable String id) {
        if (!repository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        repository.deleteById(id);

        return ResponseEntity.ok("Employee deleted successfully");
    }
}