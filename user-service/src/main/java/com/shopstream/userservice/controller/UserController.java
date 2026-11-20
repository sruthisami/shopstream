package com.shopstream.userservice.controller;

import com.shopstream.userservice.dto.PageResponse;
import com.shopstream.userservice.dto.UpdateProfileRequest;
import com.shopstream.userservice.dto.UserResponse;
import com.shopstream.userservice.service.UserService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public PageResponse<UserResponse> listUsers(Pageable pageable) {
        return userService.listUsers(pageable);
    }

    @GetMapping("/me")
    public UserResponse getMe(Authentication authentication) {
        return userService.getProfile(UUID.fromString(authentication.getName()));
    }

    @PutMapping("/me")
    public UserResponse updateMe(Authentication authentication, @Valid @RequestBody UpdateProfileRequest request) {
        return userService.updateProfile(UUID.fromString(authentication.getName()), request);
    }
}