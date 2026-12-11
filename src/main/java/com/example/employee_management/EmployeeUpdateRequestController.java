package com.example.employee_management;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/employee-update-requests")
@CrossOrigin
public class EmployeeUpdateRequestController {

    private final EmployeeUpdateRequestRepository requestRepository;
    private final EmployeeRepository employeeRepository;

    public EmployeeUpdateRequestController(
            EmployeeUpdateRequestRepository requestRepository,
            EmployeeRepository employeeRepository) {

        this.requestRepository = requestRepository;
        this.employeeRepository = employeeRepository;
    }

    // ==========================================
    // EMPLOYEE SUBMITS UPDATE REQUEST
    // ==========================================

    @PostMapping("/submit/{employeeId}")
    public ResponseEntity<?> submitUpdateRequest(
            @PathVariable String employeeId,
            @RequestBody EmployeeUpdateRequest request) {

        Employee employee =
                employeeRepository.findByEmployeeId(employeeId);

        if (employee == null) {
            return ResponseEntity
                    .badRequest()
                    .body("Employee not found");
        }

        // Only approved old employees can submit update requests
        if (!"APPROVED".equalsIgnoreCase(employee.getStatus())
                || !"OLD".equalsIgnoreCase(employee.getEmployeeType())) {

            return ResponseEntity
                    .badRequest()
                    .body("Update is available only for approved employees");
        }

        // Check whether a request is already pending
        EmployeeUpdateRequest existingRequest =
                requestRepository
                        .findFirstByEmployeeIdAndStatusIgnoreCaseOrderByRequestedAtDesc(
                                employeeId,
                                "PENDING"
                        );

        if (existingRequest != null) {
            return ResponseEntity
                    .badRequest()
                    .body("You already have a pending update request");
        }

        // Employee ID always comes from URL
        request.setEmployeeId(employeeId);

        // New request status
        request.setStatus("PENDING");

        // Current time
        request.setRequestedAt(
                System.currentTimeMillis()
        );

        EmployeeUpdateRequest savedRequest =
                requestRepository.save(request);

        return ResponseEntity.ok(savedRequest);
    }


    // ==========================================
    // GET PENDING REQUESTS - MANAGER
    // ==========================================

    @GetMapping("/pending")
    public List<EmployeeUpdateRequest> getPendingRequests() {

        return requestRepository
                .findByStatusIgnoreCase("PENDING");
    }


    // ==========================================
    // GET REQUEST BY ID
    // ==========================================

    @GetMapping("/{id}")
    public ResponseEntity<?> getRequest(
            @PathVariable String id) {

        return requestRepository
                .findById(id)
                .map(ResponseEntity::ok)
                .orElse(
                        ResponseEntity
                                .notFound()
                                .build()
                );
    }


    // ==========================================
    // APPROVE UPDATE REQUEST - MANAGER
    // ==========================================

    @PutMapping("/approve/{id}")
    public ResponseEntity<?> approveRequest(
            @PathVariable String id) {

        EmployeeUpdateRequest request =
                requestRepository
                        .findById(id)
                        .orElse(null);

        if (request == null) {
            return ResponseEntity
                    .badRequest()
                    .body("Update request not found");
        }

        if (!"PENDING".equalsIgnoreCase(
                request.getStatus())) {

            return ResponseEntity
                    .badRequest()
                    .body("This request is already processed");
        }

        Employee employee =
                employeeRepository.findByEmployeeId(
                        request.getEmployeeId()
                );

        if (employee == null) {
            return ResponseEntity
                    .badRequest()
                    .body("Employee not found");
        }


        // ==========================================
        // APPLY APPROVED DETAILS TO EMPLOYEE
        // ==========================================

        employee.setFirstName(
                request.getFirstName()
        );

        employee.setLastName(
                request.getLastName()
        );

        employee.setDob(
                request.getDob()
        );

        employee.setAge(
                request.getAge()
        );

        employee.setGender(
                request.getGender()
        );

        employee.setNationality(
                request.getNationality()
        );

        employee.setEducation(
                request.getEducation()
        );

        employee.setSkills(
                request.getSkills()
        );

        employee.setMobile(
                request.getMobile()
        );

        employee.setAnotherMobile(
                request.getAnotherMobile()
        );

        employee.setCity(
                request.getCity()
        );

        employee.setAddress(
                request.getAddress()
        );

        employee.setPincode(
                request.getPincode()
        );


        // Save updated employee
        employeeRepository.save(employee);


        // Mark request as approved
        request.setStatus("APPROVED");

        requestRepository.save(request);


        return ResponseEntity.ok(
                "Employee update request approved successfully"
        );
    }


    // ==========================================
    // REJECT UPDATE REQUEST - MANAGER
    // ==========================================

    @PutMapping("/reject/{id}")
    public ResponseEntity<?> rejectRequest(
            @PathVariable String id) {

        EmployeeUpdateRequest request =
                requestRepository
                        .findById(id)
                        .orElse(null);

        if (request == null) {
            return ResponseEntity
                    .badRequest()
                    .body("Update request not found");
        }

        if (!"PENDING".equalsIgnoreCase(
                request.getStatus())) {

            return ResponseEntity
                    .badRequest()
                    .body("This request is already processed");
        }

        // Only change request status
        // Employee details remain unchanged
        request.setStatus("REJECTED");

        requestRepository.save(request);

        return ResponseEntity.ok(
                "Employee update request rejected"
        );
    }
}