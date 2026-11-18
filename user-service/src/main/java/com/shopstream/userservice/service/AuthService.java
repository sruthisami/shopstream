package com.shopstream.userservice.service;

import com.shopstream.userservice.dto.LoginRequest;
import com.shopstream.userservice.dto.RegisterRequest;
import com.shopstream.userservice.dto.TokenResponse;
import com.shopstream.userservice.dto.UserResponse;
import com.shopstream.userservice.exception.EmailAlreadyRegisteredException;
import com.shopstream.userservice.exception.InvalidCredentialsException;
import com.shopstream.userservice.model.Role;
import com.shopstream.userservice.model.User;
import com.shopstream.userservice.repository.UserRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.Optional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;
    private final String dummyHash;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, TokenService tokenService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
        this.dummyHash = passwordEncoder.encode("not-a-real-password");
    }

    @Transactional
    public UserResponse register(RegisterRequest request) {
        String email = normalize(request.email());

        if (userRepository.existsByEmail(email)) {
            throw new EmailAlreadyRegisteredException();
        }

        User user = new User(
                email,
                passwordEncoder.encode(request.password()),
                request.fullName().trim(),
                Role.USER);

        try {
            return UserResponse.from(userRepository.saveAndFlush(user));
        } catch (DataIntegrityViolationException ex) {
            throw new EmailAlreadyRegisteredException();
        }
    }

    public TokenResponse login(LoginRequest request) {
        Optional<User> found = userRepository.findByEmail(normalize(request.email()));

        String hashToCheck = found.map(User::getPasswordHash).orElse(dummyHash);
        boolean passwordMatches = passwordEncoder.matches(request.password(), hashToCheck);

        if (found.isEmpty() || !passwordMatches) {
            throw new InvalidCredentialsException();
        }
        return tokenService.createAccessToken(found.get());
    }

    private String normalize(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}