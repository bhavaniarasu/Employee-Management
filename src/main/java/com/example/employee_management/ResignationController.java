package com.example.employee_management;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/resignations")
@CrossOrigin
public class ResignationController {

    private final ResignationRepository resignationRepository;
    private final EmployeeRepository employeeRepository;

    public ResignationController(
            ResignationRepository resignationRepository,
            EmployeeRepository employeeRepository) {
        this.resignationRepository = resignationRepository;
        this.employeeRepository = employeeRepository;
    }

    @PostMapping(
        value = "/submit",
        consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<?> submitResignation(
            @RequestParam String employeeId,
            @RequestParam String employeeName,
            @RequestParam(required = false) String leavingDate,
            @RequestParam(required = false) String leavingReason,
            @RequestParam("letter") MultipartFile letter) throws IOException {

        Employee employee = employeeRepository.findByEmployeeId(employeeId);

        if (employee == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Employee ID not found"));
        }

        if (employee.isResigned()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Employee has already resigned"));
        }

        if (letter == null || letter.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Please upload the leaving letter"));
        }

        String contentType = letter.getContentType();

        if (contentType == null ||
                !(contentType.equalsIgnoreCase("application/pdf")
                || contentType.equalsIgnoreCase("image/jpeg")
                || contentType.equalsIgnoreCase("image/png")
                || contentType.equalsIgnoreCase("image/webp"))) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Upload a PDF or JPG, PNG, WEBP image"));
        }

        if (letter.getSize() > 5 * 1024 * 1024) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "File size must be 5 MB or less"));
        }

        Resignation resignation = new Resignation();
        resignation.setEmployeeId(employeeId);
        resignation.setEmployeeName(employeeName);
        resignation.setLetterFileName(letter.getOriginalFilename());
        resignation.setLetterContentType(contentType);
        resignation.setLetterData(
                Base64.getEncoder().encodeToString(letter.getBytes()));
        resignation.setSubmittedAt(LocalDateTime.now());
        resignation.setStatus("PENDING");
        resignation.setLeavingDate(leavingDate);
        resignation.setLeavingReason(leavingReason);

        resignationRepository.save(resignation);

        return ResponseEntity.ok(
                Map.of("message", "Leaving letter submitted successfully"));
    }

    @GetMapping
    public List<Resignation> getResignations() {
        return resignationRepository.findAllByOrderBySubmittedAtDesc();
    }

    @GetMapping("/pending")
    public List<Resignation> getPendingResignations() {
        return resignationRepository.findByStatusOrderBySubmittedAtDesc(
                "PENDING");
    }

    @GetMapping("/letter/{id}")
    public ResponseEntity<byte[]> viewLetter(@PathVariable String id) {

        Resignation resignation =
                resignationRepository.findById(id).orElse(null);

        if (resignation == null || resignation.getLetterData() == null) {
            return ResponseEntity.notFound().build();
        }

        byte[] fileBytes =
                Base64.getDecoder().decode(resignation.getLetterData());

        String contentType = resignation.getLetterContentType();

        if (contentType == null ||
                !(contentType.equalsIgnoreCase("application/pdf")
                || contentType.equalsIgnoreCase("image/jpeg")
                || contentType.equalsIgnoreCase("image/png")
                || contentType.equalsIgnoreCase("image/webp"))) {
            return ResponseEntity.badRequest().build();
        }

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline")
                .body(fileBytes);
    }

    @PutMapping("/approve/{id}")
    public ResponseEntity<?> approveResignation(@PathVariable String id) {

        Resignation resignation =
                resignationRepository.findById(id).orElse(null);

        if (resignation == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Resignation request not found"));
        }

        if (!"PENDING".equalsIgnoreCase(resignation.getStatus())) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "This request has already been processed"));
        }

        Employee employee =
                employeeRepository.findByEmployeeId(resignation.getEmployeeId());

        if (employee == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Employee record not found"));
        }

        employee.setResigned(true);

        String leavingDate = resignation.getLeavingDate();
        if (leavingDate == null || leavingDate.isBlank()) {
            leavingDate = LocalDate.now().toString();
        }

        employee.setLeavingDate(leavingDate);
        employee.setLeavingReason(resignation.getLeavingReason());

        employeeRepository.save(employee);

        resignation.setStatus("APPROVED");
        resignationRepository.save(resignation);

        return ResponseEntity.ok(
                Map.of("message", "Resignation approved successfully"));
    }

    @PutMapping("/reject/{id}")
    public ResponseEntity<?> rejectResignation(@PathVariable String id) {

        Resignation resignation =
                resignationRepository.findById(id).orElse(null);

        if (resignation == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Resignation request not found"));
        }

        if (!"PENDING".equalsIgnoreCase(resignation.getStatus())) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "This request has already been processed"));
        }

        resignation.setStatus("REJECTED");
        resignationRepository.save(resignation);

        return ResponseEntity.ok(
                Map.of("message", "Resignation rejected"));
    }
}
