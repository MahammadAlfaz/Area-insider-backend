package com.areainsider.service;

import com.areainsider.dto.request.LoginRequest;
import com.areainsider.dto.request.RegisterRequest;
import com.areainsider.dto.response.AuthResponse;
import com.areainsider.dto.response.UserResponse;
import com.areainsider.enums.UserRole;
import com.areainsider.exception.BadRequestException;
import com.areainsider.model.User;
import com.areainsider.repository.UserRepository;
import com.areainsider.security.JwtTokenProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider tokenProvider;

    @Autowired
    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager,
                       JwtTokenProvider tokenProvider) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.tokenProvider = tokenProvider;
    }

    // Register new user
    public AuthResponse register(RegisterRequest request) {
        // Check if email already exists
        if (userRepository.existsByEmail(request.getEmail().toLowerCase())) {
            throw new BadRequestException("Email is already registered");
        }

        // Check if phone already exists (if provided)
        if (request.getPhone() != null && !request.getPhone().isEmpty()) {
            if (userRepository.existsByPhone(request.getPhone())) {
                throw new BadRequestException("Phone number is already registered");
            }
        }

        // Create user location if provided
        User.Location location = null;
        if (request.getLatitude() != null && request.getLongitude() != null) {
            location = User.Location.builder()
                    .latitude(request.getLatitude())
                    .longitude(request.getLongitude())
                    .areaName(request.getAreaName())
                    .city(request.getCity())
                    .state(request.getState())
                    .pincode(request.getPincode())
                    .build();
        }

        // Create new user - DON'T set createdAt/updatedAt manually
        // Spring Data MongoDB Auditing will handle it with @CreatedDate/@LastModifiedDate
        User user = User.builder()
                .fullName(request.getFullName())
                .email(request.getEmail().toLowerCase())
                .phone(request.getPhone())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(UserRole.USER)
                .isVerified(false)
                .isActive(true)
                .currentLocation(location)
                .build();

        // Save user
        User savedUser = userRepository.save(user);

        // Generate token
        String token = tokenProvider.generateToken(savedUser.getEmail());

        // Return response
        return AuthResponse.of(
                token,
                tokenProvider.getExpirationTime(),
                UserResponse.fromUser(savedUser)
        );
    }

    // Login user
    public AuthResponse login(LoginRequest request) {
        // Authenticate user
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail().toLowerCase(),
                        request.getPassword()
                )
        );

        // Set authentication in context
        SecurityContextHolder.getContext().setAuthentication(authentication);

        // Get user
        User user = userRepository.findByEmail(request.getEmail().toLowerCase())
                .orElseThrow(() -> new BadRequestException("User not found"));

        // Check if user is active
        if (!user.isActive()) {
            throw new BadRequestException("Your account has been deactivated");
        }

        // Generate token
        String token = tokenProvider.generateToken(user.getEmail());

        // Return response
        return AuthResponse.of(
                token,
                tokenProvider.getExpirationTime(),
                UserResponse.fromUser(user)
        );
    }

    // Validate token and get user
    public UserResponse validateToken(String token) {
        if (!tokenProvider.validateToken(token)) {
            throw new BadRequestException("Invalid or expired token");
        }

        String email = tokenProvider.extractUsername(token);
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new BadRequestException("User not found"));

        return UserResponse.fromUser(user);
    }
}