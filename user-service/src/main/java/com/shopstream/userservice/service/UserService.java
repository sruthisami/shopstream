package com.shopstream.userservice.service;

import com.shopstream.userservice.dto.PageResponse;
import com.shopstream.userservice.dto.UpdateProfileRequest;
import com.shopstream.userservice.dto.UserResponse;
import com.shopstream.userservice.model.User;
import com.shopstream.userservice.repository.UserRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public UserResponse getProfile(UUID userId) {
        return UserResponse.from(findUser(userId));
    }

    @Transactional
    public UserResponse updateProfile(UUID userId, UpdateProfileRequest request) {
        User user = findUser(userId);
        user.updateFullName(request.fullName().trim());
        return UserResponse.from(user);
    }

    @Transactional(readOnly = true)
    public PageResponse<UserResponse> listUsers(Pageable requested) {
        Pageable pageable = PageRequest.of(
                requested.getPageNumber(),
                requested.getPageSize(),
                Sort.by("createdAt", "id"));
        return PageResponse.from(userRepository.findAll(pageable).map(UserResponse::from));
    }

    private User findUser(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new BadCredentialsException("User no longer exists"));
    }
}