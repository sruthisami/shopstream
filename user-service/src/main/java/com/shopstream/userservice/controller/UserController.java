package com.shopstream.userservice.controller;

import com.shopstream.userservice.config.OpenApiConfig;
import com.shopstream.userservice.docs.ForbiddenResponse;
import com.shopstream.userservice.docs.UnauthorizedResponse;
import com.shopstream.userservice.docs.ValidationErrorResponse;
import com.shopstream.userservice.dto.PageResponse;
import com.shopstream.userservice.dto.UpdateProfileRequest;
import com.shopstream.userservice.dto.UserResponse;
import com.shopstream.userservice.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@Tag(name = "Users")
@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @Operation(summary = "List users (ADMIN only)",
            security = @SecurityRequirement(name = OpenApiConfig.BEARER_AUTH))
    @Parameters({
            @Parameter(name = "page", in = ParameterIn.QUERY,
                    schema = @Schema(type = "integer", minimum = "0", defaultValue = "0")),
            @Parameter(name = "size", in = ParameterIn.QUERY,
                    schema = @Schema(type = "integer", minimum = "1", maximum = "50", defaultValue = "10"))
    })
    @ApiResponse(responseCode = "200", description = "One page of users")
    @UnauthorizedResponse
    @ForbiddenResponse
    @GetMapping
    public PageResponse<UserResponse> listUsers(@Parameter(hidden = true) Pageable pageable) {
        return userService.listUsers(pageable);
    }

    @Operation(summary = "Get the logged-in user's profile",
            security = @SecurityRequirement(name = OpenApiConfig.BEARER_AUTH))
    @ApiResponse(responseCode = "200", description = "The profile of the user identified by the token")
    @UnauthorizedResponse
    @GetMapping("/me")
    public UserResponse getMe(Authentication authentication) {
        return userService.getProfile(UUID.fromString(authentication.getName()));
    }

    @Operation(summary = "Update the logged-in user's profile",
            description = "Only the full name can change.",
            security = @SecurityRequirement(name = OpenApiConfig.BEARER_AUTH))
    @ApiResponse(responseCode = "200", description = "Profile updated")
    @ValidationErrorResponse
    @UnauthorizedResponse
    @PutMapping("/me")
    public UserResponse updateMe(Authentication authentication, @Valid @RequestBody UpdateProfileRequest request) {
        return userService.updateProfile(UUID.fromString(authentication.getName()), request);
    }
}
