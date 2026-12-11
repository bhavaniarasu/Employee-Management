package com.example.employee_management;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/pf-withdrawal")
@CrossOrigin
public class PFWithdrawalController {

    private final PFWithdrawalRequestRepository requestRepository;
    private final EmployeeRepository employeeRepository;

    public PFWithdrawalController(
            PFWithdrawalRequestRepository requestRepository,
            EmployeeRepository employeeRepository) {

        this.requestRepository = requestRepository;
        this.employeeRepository = employeeRepository;
    }

    /* =====================================================
       EMPLOYEE SUBMIT PF WITHDRAWAL REQUEST
       ===================================================== */

    @PostMapping("/request")
    public ResponseEntity<?> submitRequest(

            @RequestParam String employeeId,

            @RequestParam MultipartFile aadhaar,

            @RequestParam MultipartFile bankDetails) {

        try {

            Employee employee =
                    employeeRepository.findByEmployeeId(employeeId);

            if (employee == null) {

                return ResponseEntity
                        .badRequest()
                        .body("Employee not found");
            }


            /* =========================
               APPROVAL CHECK
               ========================= */

            if (employee.getStatus() == null ||
                    !"APPROVED".equalsIgnoreCase(
                            employee.getStatus())) {

                return ResponseEntity
                        .badRequest()
                        .body(
                            "PF withdrawal is available only "
                            + "for approved employees."
                        );
            }


            /* =========================
               ALREADY WITHDRAWN
               ========================= */

            if (employee.isPfWithdrawn()) {

                return ResponseEntity
                        .badRequest()
                        .body(
                            "PF has already been withdrawn."
                        );
            }


            /* =========================
               DOCUMENT VALIDATION
               ========================= */

            if (aadhaar == null ||
                    aadhaar.isEmpty()) {

                return ResponseEntity
                        .badRequest()
                        .body(
                            "Please upload Aadhaar document."
                        );
            }


            if (bankDetails == null ||
                    bankDetails.isEmpty()) {

                return ResponseEntity
                        .badRequest()
                        .body(
                            "Please upload bank details document."
                        );
            }


            /* =========================
               CHECK PENDING REQUEST
               ========================= */

            boolean pending =
                    requestRepository
                            .existsByEmployeeIdAndStatus(
                                    employeeId,
                                    "PENDING"
                            );

            if (pending) {

                return ResponseEntity
                        .badRequest()
                        .body(
                            "Your PF withdrawal request "
                            + "is already pending."
                        );
            }


            /* =========================
               PF AMOUNT
               ========================= */

            double pfAmount =
                    employee.getPfAmount();

            if (pfAmount <= 0) {

                return ResponseEntity
                        .badRequest()
                        .body(
                            "PF amount is not available."
                        );
            }


            /* =========================
               CREATE REQUEST
               ========================= */

            PFWithdrawalRequest request =
                    new PFWithdrawalRequest();

            request.setEmployeeId(
                    employee.getEmployeeId()
            );

            request.setEmployeeName(
                    employee.getFirstName()
                    + " "
                    + employee.getLastName()
            );

            request.setPfAmount(pfAmount);

            request.setStatus("PENDING");

            request.setManagerRemark("");

            request.setRequestDate(
                    LocalDateTime.now()
            );


            /* =========================
               AADHAAR
               ========================= */

            request.setAadhaarFileName(
                    aadhaar.getOriginalFilename()
            );

            request.setAadhaarContentType(
                    aadhaar.getContentType()
            );

            request.setAadhaarDocument(
                    aadhaar.getBytes()
            );


            /* =========================
               BANK DOCUMENT
               ========================= */

            request.setBankFileName(
                    bankDetails.getOriginalFilename()
            );

            request.setBankContentType(
                    bankDetails.getContentType()
            );

            request.setBankDocument(
                    bankDetails.getBytes()
            );


            requestRepository.save(request);


            return ResponseEntity.ok(
                    "PF withdrawal request submitted successfully."
            );

        }

        catch (IOException e) {

            e.printStackTrace();

            return ResponseEntity
                    .internalServerError()
                    .body(
                        "Unable to upload documents."
                    );
        }

        catch (Exception e) {

            e.printStackTrace();

            return ResponseEntity
                    .internalServerError()
                    .body(
                        "Error while submitting PF withdrawal request."
                    );
        }
    }


    /* =====================================================
       EMPLOYEE - GET LATEST REQUEST
       ===================================================== */

    @GetMapping("/employee/{employeeId}")
    public ResponseEntity<?> getEmployeeRequest(
            @PathVariable String employeeId) {

        return requestRepository
                .findFirstByEmployeeIdOrderByRequestDateDesc(
                        employeeId
                )
                .map(ResponseEntity::ok)
                .orElseGet(
                    () -> ResponseEntity
                            .ok()
                            .body(null)
                );
    }


    /* =====================================================
       EMPLOYEE - GET ALL REQUESTS
       ===================================================== */

    @GetMapping("/employee/{employeeId}/all")
    public List<PFWithdrawalRequest> getEmployeeRequests(
            @PathVariable String employeeId) {

        return requestRepository
                .findByEmployeeIdOrderByRequestDateDesc(
                        employeeId
                );
    }


    /* =====================================================
       MANAGER - GET ALL REQUESTS
       ===================================================== */

    @GetMapping("/manager/all")
    public List<PFWithdrawalRequest> getAllRequests() {

        return requestRepository
                .findAllByOrderByRequestDateDesc();
    }


    /* =====================================================
       MANAGER - APPROVE
       ===================================================== */

    @PutMapping("/approve/{id}")
    public ResponseEntity<?> approveRequest(
            @PathVariable String id,
            @RequestParam(required = false) String remark) {

        PFWithdrawalRequest request =
                requestRepository.findById(id)
                        .orElse(null);

        if (request == null) {

            return ResponseEntity
                    .badRequest()
                    .body("PF withdrawal request not found");
        }


        if (!"PENDING".equalsIgnoreCase(
                request.getStatus())) {

            return ResponseEntity
                    .badRequest()
                    .body(
                        "This request has already been processed."
                    );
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


        request.setStatus("APPROVED");

        request.setManagerRemark(
                remark == null ? "" : remark
        );

        request.setDecisionDate(
                LocalDateTime.now()
        );

        requestRepository.save(request);


        /*
         * Mark PF as withdrawn
         */

        employee.setPfWithdrawn(true);

        employeeRepository.save(employee);


        return ResponseEntity.ok(
                "PF withdrawal approved successfully."
        );
    }


    /* =====================================================
       MANAGER - REJECT
       ===================================================== */

    @PutMapping("/reject/{id}")
    public ResponseEntity<?> rejectRequest(
            @PathVariable String id,
            @RequestParam(required = false) String remark) {

        PFWithdrawalRequest request =
                requestRepository.findById(id)
                        .orElse(null);

        if (request == null) {

            return ResponseEntity
                    .badRequest()
                    .body(
                        "PF withdrawal request not found"
                    );
        }


        if (!"PENDING".equalsIgnoreCase(
                request.getStatus())) {

            return ResponseEntity
                    .badRequest()
                    .body(
                        "This request has already been processed."
                    );
        }


        request.setStatus("REJECTED");

        request.setManagerRemark(
                remark == null ? "" : remark
        );

        request.setDecisionDate(
                LocalDateTime.now()
        );

        requestRepository.save(request);


        return ResponseEntity.ok(
                "PF withdrawal rejected."
        );
    }


    /* =====================================================
       VIEW AADHAAR DOCUMENT
       ===================================================== */

    @GetMapping("/document/{id}/aadhaar")
    public ResponseEntity<byte[]> getAadhaar(
            @PathVariable String id) {

        PFWithdrawalRequest request =
                requestRepository.findById(id)
                        .orElse(null);

        if (request == null ||
                request.getAadhaarDocument() == null) {

            return ResponseEntity
                    .notFound()
                    .build();
        }


        MediaType type =
                MediaType.APPLICATION_OCTET_STREAM;

        if (request.getAadhaarContentType() != null) {

            try {

                type = MediaType.parseMediaType(
                        request.getAadhaarContentType()
                );

            }

            catch (Exception ignored) {
            }
        }


        return ResponseEntity.ok()
                .contentType(type)
                .header(
                    HttpHeaders.CONTENT_DISPOSITION,
                    "inline; filename=\""
                    + request.getAadhaarFileName()
                    + "\""
                )
                .body(
                    request.getAadhaarDocument()
                );
    }


    /* =====================================================
       VIEW BANK DOCUMENT
       ===================================================== */

    @GetMapping("/document/{id}/bank")
    public ResponseEntity<byte[]> getBankDocument(
            @PathVariable String id) {

        PFWithdrawalRequest request =
                requestRepository.findById(id)
                        .orElse(null);

        if (request == null ||
                request.getBankDocument() == null) {

            return ResponseEntity
                    .notFound()
                    .build();
        }


        MediaType type =
                MediaType.APPLICATION_OCTET_STREAM;

        if (request.getBankContentType() != null) {

            try {

                type = MediaType.parseMediaType(
                        request.getBankContentType()
                );

            }

            catch (Exception ignored) {
            }
        }


        return ResponseEntity.ok()
                .contentType(type)
                .header(
                    HttpHeaders.CONTENT_DISPOSITION,
                    "inline; filename=\""
                    + request.getBankFileName()
                    + "\""
                )
                .body(
                    request.getBankDocument()
                );
    }
}