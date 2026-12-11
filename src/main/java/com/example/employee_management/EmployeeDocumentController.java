package com.example.employee_management;

import java.util.Map;

import org.bson.types.ObjectId;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.gridfs.GridFsTemplate;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.mongodb.client.gridfs.model.GridFSFile;

@RestController
@RequestMapping("/employee-documents")
@CrossOrigin
public class EmployeeDocumentController {

    private final EmployeeDocumentRepository repository;
    private final GridFsTemplate gridFsTemplate;

    public EmployeeDocumentController(
            EmployeeDocumentRepository repository,
            GridFsTemplate gridFsTemplate) {

        this.repository = repository;
        this.gridFsTemplate = gridFsTemplate;
    }

    // =========================================================
    // UPLOAD ALL EMPLOYEE DOCUMENTS
    // =========================================================

    @PostMapping("/upload")
    public ResponseEntity<String> uploadDocuments(

            @RequestParam String employeeId,

            @RequestParam(required = false)
            MultipartFile photo,

            @RequestParam(required = false)
            MultipartFile signature,

            @RequestParam(required = false)
            MultipartFile aadhaarDocument,

            @RequestParam(required = false)
            MultipartFile educationDocument,

            @RequestParam(required = false)
            MultipartFile experienceDocument,

            @RequestParam(required = false)
            MultipartFile bankDocument,

            @RequestParam(required = false)
            MultipartFile resumeDocument,

            @RequestParam(required = false)
            MultipartFile otherDocument) {

        try {

            EmployeeDocument document =
                    repository.findByEmployeeId(employeeId)
                            .orElse(new EmployeeDocument());

            document.setEmployeeId(employeeId);

            // PHOTO
            if (photo != null && !photo.isEmpty()) {

                String fileId = gridFsTemplate.store(
                        photo.getInputStream(),
                        photo.getOriginalFilename(),
                        photo.getContentType()
                ).toString();

                document.setPhoto(fileId);
            }

            // SIGNATURE
            if (signature != null && !signature.isEmpty()) {

                String fileId = gridFsTemplate.store(
                        signature.getInputStream(),
                        signature.getOriginalFilename(),
                        signature.getContentType()
                ).toString();

                document.setSignature(fileId);
            }

            // AADHAAR
            if (aadhaarDocument != null && !aadhaarDocument.isEmpty()) {

                String fileId = gridFsTemplate.store(
                        aadhaarDocument.getInputStream(),
                        aadhaarDocument.getOriginalFilename(),
                        aadhaarDocument.getContentType()
                ).toString();

                document.setAadhaarDocument(fileId);
            }

            // EDUCATION
            if (educationDocument != null && !educationDocument.isEmpty()) {

                String fileId = gridFsTemplate.store(
                        educationDocument.getInputStream(),
                        educationDocument.getOriginalFilename(),
                        educationDocument.getContentType()
                ).toString();

                document.setEducationDocument(fileId);
            }

            // EXPERIENCE
            if (experienceDocument != null && !experienceDocument.isEmpty()) {

                String fileId = gridFsTemplate.store(
                        experienceDocument.getInputStream(),
                        experienceDocument.getOriginalFilename(),
                        experienceDocument.getContentType()
                ).toString();

                document.setExperienceDocument(fileId);
            }

            // BANK
            if (bankDocument != null && !bankDocument.isEmpty()) {

                String fileId = gridFsTemplate.store(
                        bankDocument.getInputStream(),
                        bankDocument.getOriginalFilename(),
                        bankDocument.getContentType()
                ).toString();

                document.setBankDocument(fileId);
            }

            // RESUME
            if (resumeDocument != null && !resumeDocument.isEmpty()) {

                String fileId = gridFsTemplate.store(
                        resumeDocument.getInputStream(),
                        resumeDocument.getOriginalFilename(),
                        resumeDocument.getContentType()
                ).toString();

                document.setResumeDocument(fileId);
            }

            // OTHER DOCUMENT
            if (otherDocument != null && !otherDocument.isEmpty()) {

                String fileId = gridFsTemplate.store(
                        otherDocument.getInputStream(),
                        otherDocument.getOriginalFilename(),
                        otherDocument.getContentType()
                ).toString();

                document.setOtherDocument(fileId);
            }

            repository.save(document);

            return ResponseEntity.ok(
                    "All documents uploaded successfully"
            );

        } catch (Exception e) {

            e.printStackTrace();

            return ResponseEntity
                    .internalServerError()
                    .body("Upload failed: " + e.getMessage());
        }
    }

    // =========================================================
    // PHOTO
    // =========================================================

    @GetMapping("/photo/{employeeId}")
    public ResponseEntity<byte[]> getPhoto(
            @PathVariable String employeeId) {

        return getDocument(employeeId, "photo");
    }

    // =========================================================
    // SIGNATURE
    // =========================================================

    @GetMapping("/signature/{employeeId}")
    public ResponseEntity<byte[]> getSignature(
            @PathVariable String employeeId) {

        return getDocument(employeeId, "signature");
    }

    // =========================================================
    // AADHAAR
    // =========================================================

    @GetMapping("/aadhaar/{employeeId}")
    public ResponseEntity<byte[]> getAadhaar(
            @PathVariable String employeeId) {

        return getDocument(employeeId, "aadhaarDocument");
    }

    // =========================================================
    // EDUCATION
    // =========================================================

    @GetMapping("/education/{employeeId}")
    public ResponseEntity<byte[]> getEducation(
            @PathVariable String employeeId) {

        return getDocument(employeeId, "educationDocument");
    }

    // =========================================================
    // EXPERIENCE
    // =========================================================

    @GetMapping("/experience/{employeeId}")
    public ResponseEntity<byte[]> getExperience(
            @PathVariable String employeeId) {

        return getDocument(employeeId, "experienceDocument");
    }

    // =========================================================
    // BANK
    // =========================================================

    @GetMapping("/bank/{employeeId}")
    public ResponseEntity<byte[]> getBank(
            @PathVariable String employeeId) {

        return getDocument(employeeId, "bankDocument");
    }

    // =========================================================
    // RESUME
    // =========================================================

    @GetMapping("/resume/{employeeId}")
    public ResponseEntity<byte[]> getResume(
            @PathVariable String employeeId) {

        return getDocument(employeeId, "resumeDocument");
    }

    // =========================================================
    // OTHER DOCUMENT
    // =========================================================

    @GetMapping("/other/{employeeId}")
    public ResponseEntity<byte[]> getOther(
            @PathVariable String employeeId) {

        return getDocument(employeeId, "otherDocument");
    }

    // =========================================================
    // COMMON DOCUMENT VIEW METHOD
    // =========================================================

    private ResponseEntity<byte[]> getDocument(
            String employeeId,
            String documentType) {

        try {

            EmployeeDocument document =
                    repository.findByEmployeeId(employeeId)
                            .orElse(null);

            if (document == null) {
                return ResponseEntity.notFound().build();
            }

            String fileId = null;

            switch (documentType) {

                case "photo":
                    fileId = document.getPhoto();
                    break;

                case "signature":
                    fileId = document.getSignature();
                    break;

                case "aadhaarDocument":
                    fileId = document.getAadhaarDocument();
                    break;

                case "educationDocument":
                    fileId = document.getEducationDocument();
                    break;

                case "experienceDocument":
                    fileId = document.getExperienceDocument();
                    break;

                case "bankDocument":
                    fileId = document.getBankDocument();
                    break;

                case "resumeDocument":
                    fileId = document.getResumeDocument();
                    break;

                case "otherDocument":
                    fileId = document.getOtherDocument();
                    break;

                default:
                    return ResponseEntity.notFound().build();
            }

            if (fileId == null || fileId.isBlank()) {
                return ResponseEntity.notFound().build();
            }

            GridFSFile file = null;

            // First try ObjectId
            try {

                if (ObjectId.isValid(fileId)) {

                    file = gridFsTemplate.findOne(
                            Query.query(
                                    Criteria.where("_id")
                                            .is(new ObjectId(fileId))
                            )
                    );
                }

            } catch (Exception ignored) {
            }

            // If ObjectId lookup fails, try filename
            if (file == null) {

                file = gridFsTemplate.findOne(
                        Query.query(
                                Criteria.where("filename")
                                        .is(fileId)
                        )
                );
            }

            if (file == null) {
                return ResponseEntity.notFound().build();
            }

            var resource =
                    gridFsTemplate.getResource(file);

            byte[] data =
                    resource.getInputStream().readAllBytes();

            String contentType = "application/octet-stream";

            if (file.getMetadata() != null) {

                Object contentTypeValue =
                        file.getMetadata().get("_contentType");

                if (contentTypeValue != null) {

                    contentType =
                            contentTypeValue.toString();
                }
            }

            return ResponseEntity.ok()
                    .header(
                            HttpHeaders.CONTENT_TYPE,
                            contentType
                    )
                    .body(data);

        } catch (Exception e) {

            e.printStackTrace();

            return ResponseEntity
                    .internalServerError()
                    .build();
        }
    }

    // =========================================================
    // CHECK WHICH DOCUMENTS ARE AVAILABLE
    // =========================================================

    @GetMapping("/status/{employeeId}")
    public ResponseEntity<?> getDocumentStatus(
            @PathVariable String employeeId) {

        EmployeeDocument document =
                repository.findByEmployeeId(employeeId)
                        .orElse(null);

        if (document == null) {

            return ResponseEntity.ok(
                    Map.of(
                            "photo", false,
                            "signature", false,
                            "aadhaarDocument", false,
                            "educationDocument", false,
                            "experienceDocument", false,
                            "bankDocument", false,
                            "resumeDocument", false,
                            "otherDocument", false
                    )
            );
        }

        return ResponseEntity.ok(
                Map.of(
                        "photo",
                        document.getPhoto() != null
                                && !document.getPhoto().isBlank(),

                        "signature",
                        document.getSignature() != null
                                && !document.getSignature().isBlank(),

                        "aadhaarDocument",
                        document.getAadhaarDocument() != null
                                && !document.getAadhaarDocument().isBlank(),

                        "educationDocument",
                        document.getEducationDocument() != null
                                && !document.getEducationDocument().isBlank(),

                        "experienceDocument",
                        document.getExperienceDocument() != null
                                && !document.getExperienceDocument().isBlank(),

                        "bankDocument",
                        document.getBankDocument() != null
                                && !document.getBankDocument().isBlank(),

                        "resumeDocument",
                        document.getResumeDocument() != null
                                && !document.getResumeDocument().isBlank(),

                        "otherDocument",
                        document.getOtherDocument() != null
                                && !document.getOtherDocument().isBlank()
                )
        );
    }
}