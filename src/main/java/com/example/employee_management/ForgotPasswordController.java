package com.example.employee_management;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/forgot-password")
@CrossOrigin(origins = "*")
public class ForgotPasswordController {

    private static final Logger logger =
            LoggerFactory.getLogger(ForgotPasswordController.class);

    private final MongoTemplate mongoTemplate;
    private final PasswordEncoder passwordEncoder;
    private final JavaMailSender mailSender;

    private final SecureRandom secureRandom = new SecureRandom();

    @Value("${app.otp.console-mode:false}")
    private boolean otpConsoleMode;

    public ForgotPasswordController(
            MongoTemplate mongoTemplate,
            PasswordEncoder passwordEncoder,
            JavaMailSender mailSender) {

        this.mongoTemplate = mongoTemplate;
        this.passwordEncoder = passwordEncoder;
        this.mailSender = mailSender;
    }

    // -----------------------------------------
    // SEND OTP
    // -----------------------------------------

    @PostMapping("/send-otp")
    public ResponseEntity<Map<String, Object>> sendOtp(
            @RequestBody(required = false) ForgotPasswordRequest request) {

        Map<String, Object> response = new HashMap<>();

        if (request == null ||
                isBlank(request.employeeId) ||
                isBlank(request.email)) {

            return errorResponse(
                    "Employee ID and email are required.",
                    HttpStatus.BAD_REQUEST);
        }

        String employeeId = request.employeeId.trim();
        String email = request.email.trim().toLowerCase();

        Query userQuery = new Query(
                Criteria.where("employeeId").is(employeeId)
                        .and("username").is(email)
                        .and("role").is("EMPLOYEE")
        );

        User user = mongoTemplate.findOne(userQuery, User.class);

        if (user == null) {
            return errorResponse(
                    "Employee ID or registered email is incorrect.",
                    HttpStatus.BAD_REQUEST);
        }

        LocalDateTime now = LocalDateTime.now();

        Query otpQuery = new Query(
                Criteria.where("employeeId").is(employeeId)
                        .and("email").is(email)
        );

        OtpVerification otpRecord =
                mongoTemplate.findOne(otpQuery, OtpVerification.class);

        if (otpRecord == null) {
            otpRecord = new OtpVerification();
            otpRecord.setEmployeeId(employeeId);
            otpRecord.setEmail(email);
            otpRecord.setResendWindowStart(now);
            otpRecord.setResendCount(0);
        }

        // Reset the hourly resend counter after one hour.
        if (otpRecord.getResendWindowStart() == null ||
                otpRecord.getResendWindowStart().plusHours(1).isBefore(now)) {

            otpRecord.setResendWindowStart(now);
            otpRecord.setResendCount(0);
        }

        // 60-second resend cooldown.
        if (otpRecord.getLastSentAt() != null &&
                otpRecord.getLastSentAt().plusSeconds(60).isAfter(now)) {

            return errorResponse(
                    "Please wait 60 seconds before requesting another OTP.",
                    HttpStatus.TOO_MANY_REQUESTS);
        }

        // Maximum 5 OTP requests in one hour.
        if (otpRecord.getResendCount() >= 5) {
            return errorResponse(
                    "OTP request limit reached. Try again after one hour.",
                    HttpStatus.TOO_MANY_REQUESTS);
        }

        String otp = String.format(
                "%06d",
                secureRandom.nextInt(1_000_000)
        );

        otpRecord.setOtpHash(passwordEncoder.encode(otp));
        otpRecord.setExpiryTime(now.plusMinutes(5));
        otpRecord.setAttempts(0);
        otpRecord.setVerified(false);
        otpRecord.setResetTokenHash(null);
        otpRecord.setLastSentAt(now);
        otpRecord.setResendCount(otpRecord.getResendCount() + 1);

        mongoTemplate.save(otpRecord);

        // Development console mode or real email.
        try {

            if (otpConsoleMode) {

                logger.warn("DEVELOPMENT MODE ONLY - OTP for {} is: {}",
                        email, otp);

            } else {

                SimpleMailMessage message = new SimpleMailMessage();

                message.setTo(email);
                message.setSubject("Employee Management - Password Reset OTP");

                message.setText(
                        "Your password reset OTP is: " + otp +
                        "\n\nThis OTP expires in 5 minutes." +
                        "\nDo not share this OTP with anyone."
                );

                mailSender.send(message);
            }

        } catch (Exception e) {

            logger.error("Unable to send password reset email.", e);

            return errorResponse(
                    "Unable to send OTP email. Please try again later.",
                    HttpStatus.INTERNAL_SERVER_ERROR);
        }

        response.put("success", true);
        response.put("message", otpConsoleMode
                ? "OTP generated. Check the VS Code terminal."
                : "OTP sent to your registered email.");

        return ResponseEntity.ok(response);
    }

    // -----------------------------------------
    // VERIFY OTP
    // -----------------------------------------

    @PostMapping("/verify-otp")
    public ResponseEntity<Map<String, Object>> verifyOtp(
            @RequestBody(required = false) VerifyOtpRequest request) {

        if (request == null ||
                isBlank(request.employeeId) ||
                isBlank(request.email) ||
                isBlank(request.otp)) {

            return errorResponse(
                    "Employee ID, email and OTP are required.",
                    HttpStatus.BAD_REQUEST);
        }

        String employeeId = request.employeeId.trim();
        String email = request.email.trim().toLowerCase();
        String otp = request.otp.trim();

        Query query = new Query(
                Criteria.where("employeeId").is(employeeId)
                        .and("email").is(email)
        );

        OtpVerification otpRecord =
                mongoTemplate.findOne(query, OtpVerification.class);

        if (otpRecord == null) {
            return errorResponse(
                    "OTP not found. Please request a new OTP.",
                    HttpStatus.BAD_REQUEST);
        }

        LocalDateTime now = LocalDateTime.now();

        if (otpRecord.getExpiryTime() == null ||
                otpRecord.getExpiryTime().isBefore(now)) {

            mongoTemplate.remove(otpRecord);

            return errorResponse(
                    "OTP has expired. Please request a new OTP.",
                    HttpStatus.BAD_REQUEST);
        }

        if (otpRecord.isVerified()) {
            return errorResponse(
                    "OTP has already been verified.",
                    HttpStatus.BAD_REQUEST);
        }

        if (otpRecord.getAttempts() >= 5) {
            mongoTemplate.remove(otpRecord);

            return errorResponse(
                    "Maximum OTP attempts exceeded. Request a new OTP.",
                    HttpStatus.TOO_MANY_REQUESTS);
        }

        otpRecord.setAttempts(otpRecord.getAttempts() + 1);

        if (!passwordEncoder.matches(otp, otpRecord.getOtpHash())) {

            mongoTemplate.save(otpRecord);

            return errorResponse(
                    "Invalid OTP. Please try again.",
                    HttpStatus.BAD_REQUEST);
        }

        // Generate a secure one-time reset token.
        byte[] randomBytes = new byte[32];
        secureRandom.nextBytes(randomBytes);

        String resetToken = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);

        otpRecord.setVerified(true);
        otpRecord.setResetTokenHash(
                passwordEncoder.encode(resetToken)
        );

        // Reset token is valid for 5 minutes.
        otpRecord.setExpiryTime(now.plusMinutes(5));

        mongoTemplate.save(otpRecord);

        Map<String, Object> response = new HashMap<>();

        response.put("success", true);
        response.put("message", "OTP verified successfully.");
        response.put("resetToken", resetToken);

        return ResponseEntity.ok(response);
    }

    // -----------------------------------------
    // RESET PASSWORD
    // -----------------------------------------

    @PostMapping("/reset")
    public ResponseEntity<Map<String, Object>> resetPassword(
            @RequestBody(required = false) ResetPasswordRequest request) {

        if (request == null ||
                isBlank(request.employeeId) ||
                isBlank(request.email) ||
                isBlank(request.resetToken) ||
                isBlank(request.newPassword)) {

            return errorResponse(
                    "All fields are required.",
                    HttpStatus.BAD_REQUEST);
        }

        String employeeId = request.employeeId.trim();
        String email = request.email.trim().toLowerCase();
        String resetToken = request.resetToken.trim();
        String newPassword = request.newPassword;

        if (!isStrongPassword(newPassword)) {
            return errorResponse(
                    "Password must contain at least 8 characters, " +
                    "one uppercase letter, one lowercase letter, " +
                    "one number and one special character.",
                    HttpStatus.BAD_REQUEST);
        }

        Query otpQuery = new Query(
                Criteria.where("employeeId").is(employeeId)
                        .and("email").is(email)
                        .and("verified").is(true)
        );

        OtpVerification otpRecord =
                mongoTemplate.findOne(otpQuery, OtpVerification.class);

        if (otpRecord == null ||
                otpRecord.getResetTokenHash() == null) {

            return errorResponse(
                    "OTP verification required. Please verify OTP again.",
                    HttpStatus.BAD_REQUEST);
        }

        if (otpRecord.getExpiryTime() == null ||
                otpRecord.getExpiryTime().isBefore(LocalDateTime.now())) {

            mongoTemplate.remove(otpRecord);

            return errorResponse(
                    "Reset session expired. Please verify OTP again.",
                    HttpStatus.BAD_REQUEST);
        }

        if (!passwordEncoder.matches(
                resetToken,
                otpRecord.getResetTokenHash())) {

            return errorResponse(
                    "Invalid reset token.",
                    HttpStatus.BAD_REQUEST);
        }

        Query userQuery = new Query(
                Criteria.where("employeeId").is(employeeId)
                        .and("username").is(email)
                        .and("role").is("EMPLOYEE")
        );

        User user = mongoTemplate.findOne(userQuery, User.class);

        if (user == null) {
            return errorResponse(
                    "Employee account not found.",
                    HttpStatus.NOT_FOUND);
        }

        Update update = new Update()
                .set("password", passwordEncoder.encode(newPassword));

        mongoTemplate.updateFirst(userQuery, update, User.class);

        // Delete OTP record after successful password reset.
        mongoTemplate.remove(otpRecord);

        Map<String, Object> response = new HashMap<>();

        response.put("success", true);
        response.put("message", "Password reset successfully.");

        return ResponseEntity.ok(response);
    }

    // -----------------------------------------
    // PASSWORD VALIDATION
    // -----------------------------------------

    private boolean isStrongPassword(String password) {

        if (password == null || password.length() < 8) {
            return false;
        }

        boolean uppercase = password.matches(".*[A-Z].*");
        boolean lowercase = password.matches(".*[a-z].*");
        boolean number = password.matches(".*[0-9].*");
        boolean special = password.matches(".*[^a-zA-Z0-9].*");

        return uppercase && lowercase && number && special;
    }

    // -----------------------------------------
    // COMMON RESPONSE
    // -----------------------------------------

    private ResponseEntity<Map<String, Object>> errorResponse(
            String message,
            HttpStatus status) {

        Map<String, Object> response = new HashMap<>();

        response.put("success", false);
        response.put("message", message);

        return ResponseEntity.status(status).body(response);
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    // -----------------------------------------
    // REQUEST DTOs
    // -----------------------------------------

    public static class ForgotPasswordRequest {
        public String employeeId;
        public String email;
    }

    public static class VerifyOtpRequest {
        public String employeeId;
        public String email;
        public String otp;
    }

    public static class ResetPasswordRequest {
        public String employeeId;
        public String email;
        public String resetToken;
        public String newPassword;
    }
}
