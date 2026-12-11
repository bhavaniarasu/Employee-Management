
package com.example.employee_management;

import java.util.Optional;

import org.springframework.web.bind.annotation.*;
import org.springframework.security.crypto.password.PasswordEncoder;

@RestController
@CrossOrigin
public class loginController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public loginController(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping("/login")
    public loginResponse login(
            @RequestBody(required = false) loginRequest request) {

        if (request == null ||
                request.getUsername() == null ||
                request.getUsername().isBlank() ||
                request.getPassword() == null ||
                request.getPassword().isBlank()) {

            return new loginResponse(
                    false, null, null, null,
                    "Username and password are required"
            );
        }

        Optional<User> user =
                userRepository.findByUsername(request.getUsername());

        if (user.isEmpty()) {
            return new loginResponse(
                    false, null, null, null,
                    "Invalid username or password"
            );
        }

        User loggedUser = user.get();

        String storedPassword = loggedUser.getPassword();
        String enteredPassword = request.getPassword();

        boolean isBCrypt = storedPassword != null &&
                (storedPassword.startsWith("$2a$") ||
                 storedPassword.startsWith("$2b$") ||
                 storedPassword.startsWith("$2y$"));

        boolean passwordMatches = false;

        if (isBCrypt) {
            passwordMatches =
                    passwordEncoder.matches(enteredPassword, storedPassword);

        } else if (storedPassword != null) {
            passwordMatches = storedPassword.equals(enteredPassword);
        }

        if (!passwordMatches) {
            return new loginResponse(
                    false, null, null, null,
                    "Invalid username or password"
            );
        }

        String selectedRole = request.getRole();
        String actualRole = loggedUser.getRole();

        if (selectedRole == null ||
                actualRole == null ||
                !selectedRole.equalsIgnoreCase(actualRole)) {

            return new loginResponse(
                    false, null, null, null,
                    "Invalid role or username/password"
            );
        }

        // Migrate old plain-text password to BCrypt
        if (!isBCrypt) {
            loggedUser.setPassword(
                    passwordEncoder.encode(enteredPassword)
            );

            userRepository.save(loggedUser);
        }

        return new loginResponse(
                true,
                actualRole,
                loggedUser.getEmployeeType(),
                loggedUser.getEmployeeId(),
                "Login successful"
        );
    }

    @PostMapping("/register-new-user")
    public loginResponse registerNewUser(
            @RequestBody(required = false) loginRequest request) {

        if (request == null ||
                request.getUsername() == null ||
                request.getUsername().isBlank() ||
                request.getPassword() == null ||
                request.getPassword().isBlank()) {

            return new loginResponse(
                    false, null, null, null,
                    "Username and password are required"
            );
        }

        String password = request.getPassword();

        if (!isStrongPassword(password)) {
            return new loginResponse(
                    false, null, null, null,
                    "Password must contain at least 8 characters, uppercase, lowercase, number and special character"
            );
        }

        Optional<User> existingUser =
                userRepository.findByUsername(request.getUsername());

        if (existingUser.isPresent()) {
            return new loginResponse(
                    false, null, null, null,
                    "Email already registered"
            );
        }

        User user = new User();

        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(password));
        user.setRole("EMPLOYEE");
        user.setEmployeeType("NEW");
        user.setEmployeeId(null);

        userRepository.save(user);

        return new loginResponse(
                true, "EMPLOYEE", "NEW", null,
                "Registration successful"
        );
    }

    private boolean isStrongPassword(String password) {

        return password.length() >= 8
                && password.matches(".*[A-Z].*")
                && password.matches(".*[a-z].*")
                && password.matches(".*[0-9].*")
                && password.matches(".*[^A-Za-z0-9].*");
    }
}
