package com.shopstream.userservice.controller;

import com.shopstream.userservice.docs.ConflictResponse;
import com.shopstream.userservice.docs.UnauthorizedResponse;
import com.shopstream.userservice.docs.ValidationErrorResponse;
import com.shopstream.userservice.dto.LoginRequest;
import com.shopstream.userservice.dto.RegisterRequest;
import com.shopstream.userservice.dto.TokenResponse;
import com.shopstream.userservice.dto.UserResponse;
import com.shopstream.userservice.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Auth")
@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @Operation(summary = "Register a new user",
            description = "Creates a user with the USER role. The client cannot choose the role.")
    @ApiResponse(responseCode = "201", description = "User created")
    @ValidationErrorResponse
    @ConflictResponse(description = "Email already registered (code EMAIL_ALREADY_REGISTERED)")
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @Operation(summary = "Log in",
            description = "Checks the credentials and returns a signed JWT. An unknown email and a wrong password "
                    + "return the same 401, so attackers cannot discover which emails are registered.")
    @ApiResponse(responseCode = "200", description = "Login successful")
    @ValidationErrorResponse
    @UnauthorizedResponse(description = "Invalid email or password (code INVALID_CREDENTIALS)")
    @PostMapping("/login")
    public TokenResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }
}
