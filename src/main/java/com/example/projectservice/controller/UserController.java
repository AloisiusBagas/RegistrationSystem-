package com.example.projectservice.controller;

import com.example.projectservice.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "User", description = "User registration and login APIs")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * POST /register
     * Content-Type: application/x-www-form-urlencoded
     */
    @Operation(summary = "Register a new user",
               description = "Creates a new user account. The password is encrypted using BCrypt before storage.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User registered successfully"),
            @ApiResponse(responseCode = "200", description = "Email already registered")
    })
    @PostMapping(value = "/register", consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    public ResponseEntity<String> register(
            @Parameter(description = "User email address", required = true, example = "test@example.com")
            @RequestParam String email,
            @Parameter(description = "User password (plain text)", required = true, example = "mypassword")
            @RequestParam String password) {
        String result = userService.register(email, password);
        return ResponseEntity.ok(result);
    }

    /**
     * POST /login
     * Content-Type: application/x-www-form-urlencoded
     */
    @Operation(summary = "Login with email and password",
               description = "Validates the email and password against stored credentials.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Login successful"),
            @ApiResponse(responseCode = "200", description = "Invalid email or password")
    })
    @PostMapping(value = "/login", consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    public ResponseEntity<String> login(
            @Parameter(description = "User email address", required = true, example = "test@example.com")
            @RequestParam String email,
            @Parameter(description = "User password", required = true, example = "mypassword")
            @RequestParam String password) {
        String result = userService.login(email, password);
        return ResponseEntity.ok(result);
    }
}
